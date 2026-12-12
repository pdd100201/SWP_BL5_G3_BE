package com.koreanlearning.api.features.administration.repository;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;
@Repository
public class ModuleGrantRepository{
 private final JdbcTemplate jdbc;private final ObjectMapper json;
 public ModuleGrantRepository(JdbcTemplate jdbc,ObjectMapper json){this.jdbc=jdbc;this.json=json;}
 public Optional<String> find(String username){
  List<String> modules=jdbc.query("SELECT g.module_code FROM module_grants g JOIN users u ON u.id=g.user_id WHERE u.email=? ORDER BY g.module_code",(r,n)->r.getString(1),username);
  return Optional.of(json.writeValueAsString(modules));
 }
 @Transactional public void replace(String username,String modules){
  // Row locking serializes grant changes for the selected manager.
  Long id=jdbc.queryForObject("SELECT id FROM users WHERE email=? AND role='MANAGER' FOR UPDATE",Long.class,username);
  jdbc.update("DELETE FROM module_grants WHERE user_id=?",id);
  for(var module:json.readTree(modules))jdbc.update("INSERT INTO module_grants(user_id,module_code) VALUES(?,?)",id,module.asString());
 }
 public Optional<String> firstManager(){
  return jdbc.query("SELECT email FROM users WHERE role='MANAGER' ORDER BY id LIMIT 1",(r,n)->r.getString(1)).stream().findFirst();
 }
}
