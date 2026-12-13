package com.koreanlearning.api.features.administration.repository;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;
@Repository
public class ModuleGrantRepository{
 private final JdbcTemplate jdbc;private final ObjectMapper json;
 public ModuleGrantRepository(JdbcTemplate jdbc,ObjectMapper json){this.jdbc=jdbc;this.json=json;}
 public Optional<String> find(String username){
  List<String> modules=jdbc.query("SELECT g.module_code FROM users u LEFT JOIN module_grants g ON g.user_id=u.id WHERE u.email=? AND u.role='MANAGER' ORDER BY g.module_code",(r,n)->r.getString(1),username);
  if(modules.isEmpty())return Optional.empty();
  return Optional.of(json.writeValueAsString(modules.stream().filter(Objects::nonNull).toList()));
 }
 @Transactional public void replace(String username,String modules){
  // Row locking serializes grant changes for the selected manager.
  var manager=jdbc.query("SELECT id,role FROM users WHERE email=? FOR UPDATE",(r,n)->Map.entry(r.getLong("id"),r.getString("role")),username)
   .stream().findFirst().filter(row->"MANAGER".equals(row.getValue()))
   .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"No manager account exists"));
  Long id=manager.getKey();
  jdbc.update("DELETE FROM module_grants WHERE user_id=?",id);
  for(var module:json.readTree(modules))jdbc.update("INSERT INTO module_grants(user_id,module_code) VALUES(?,?)",id,module.asString());
 }
 public Optional<String> firstManager(){
  return jdbc.query("SELECT email FROM users WHERE role='MANAGER' ORDER BY id LIMIT 1",(r,n)->r.getString(1)).stream().findFirst();
 }
}
