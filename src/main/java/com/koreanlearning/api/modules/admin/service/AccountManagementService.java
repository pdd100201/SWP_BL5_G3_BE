package com.koreanlearning.api.modules.admin.service;

import com.koreanlearning.api.common.persistence.ApiData;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.*;
@Service
public class AccountManagementService {
 private final JdbcTemplate jdbc;private final ObjectMapper json;
 public AccountManagementService(JdbcTemplate jdbc,ObjectMapper json){this.jdbc=jdbc;this.json=json;}
 public JsonNode list(String q,int page,int size){
  if(q.length()>200)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
  var items=jdbc.query("SELECT id,email,display_name,role,status FROM users WHERE email LIKE ? OR display_name LIKE ? ORDER BY id",
   (r,n)->(JsonNode)json.createObjectNode().put("id",r.getLong("id")).put("email",r.getString("email"))
    .put("displayName",r.getString("display_name")).put("role",r.getString("role")).put("status",r.getString("status")),"%"+q+"%","%"+q+"%");
  return ApiData.page(json,items,page,size);
 }
 @Transactional public void update(String actor,long id,JsonNode input){
  String role=ApiData.text(input,"role",16),status=ApiData.text(input,"status",16);
  if(!Set.of("LEARNER","MANAGER","ADMIN").contains(role)||!Set.of("ACTIVE","LOCKED").contains(status))throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
  var target=jdbc.query("SELECT email,role FROM users WHERE id=? FOR UPDATE",(r,n)->Map.of("email",r.getString("email"),"role",r.getString("role")),id)
   .stream().findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
  if(actor.equalsIgnoreCase(target.get("email"))&&(!role.equals("ADMIN")||!status.equals("ACTIVE")))
   throw new ResponseStatusException(HttpStatus.CONFLICT,"Cannot revoke your own administration access");
  jdbc.update("UPDATE users SET role=?,status=? WHERE id=?",role,status,id);
 }
}
