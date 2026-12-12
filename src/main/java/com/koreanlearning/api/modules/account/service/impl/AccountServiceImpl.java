package com.koreanlearning.api.modules.account.service.impl;
import com.koreanlearning.api.modules.account.service.AccountService;
import com.koreanlearning.api.modules.account.dto.ChangePasswordRequest;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.*;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.koreanlearning.api.common.persistence.ApiData;
import tools.jackson.databind.*;
@Service
public class AccountServiceImpl implements AccountService{
 private final JdbcTemplate jdbc;private final ObjectMapper json;
 private final PasswordEncoder encoder=PasswordEncoderFactories.createDelegatingPasswordEncoder();
 public AccountServiceImpl(JdbcTemplate jdbc,ObjectMapper json){this.jdbc=jdbc;this.json=json;}
 public JsonNode profile(String email){
  return jdbc.query("SELECT * FROM users WHERE email=?",(r,n)->json.createObjectNode().put("userId",r.getLong("id"))
   .put("email",r.getString("email")).put("displayName",r.getString("display_name")).put("role",r.getString("role"))
   .put("timeZone",r.getString("timezone_name")).put("language",r.getString("language_code")).put("dailyGoal",r.getInt("daily_goal")),email)
   .stream().findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
 }
 public void register(JsonNode input){
  String email=ApiData.text(input,"email",254).trim().toLowerCase(Locale.ROOT),password=ApiData.text(input,"password",72),
    name=ApiData.text(input,"displayName",100).trim();
  if(!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")||password.length()<12||password.getBytes(StandardCharsets.UTF_8).length>72)
   throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid email or password");
  try{jdbc.update("INSERT INTO users(email,password_hash,display_name,status) VALUES(?,?,?,'ACTIVE')",email,encoder.encode(password),name);}
  catch(DuplicateKeyException ignored){throw new ResponseStatusException(HttpStatus.CONFLICT,"Account unavailable");}
 }
 @Transactional public JsonNode update(String email,JsonNode input){
  String name=ApiData.text(input,"displayName",100).trim();jdbc.update("UPDATE users SET display_name=? WHERE email=?",name,email);return profile(email);
 }
 @Transactional public JsonNode preferences(String email,JsonNode input){
  String zone=ApiData.text(input,"timeZone",64),language=ApiData.text(input,"language",2);int goal=input.path("dailyGoal").asInt();
  try{ZoneId.of(zone);}catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid time zone");}
  if(!Set.of("VI","EN").contains(language)||goal<1||goal>1000)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
  jdbc.update("UPDATE users SET timezone_name=?,language_code=?,daily_goal=? WHERE email=?",zone,language,goal,email);return profile(email);
 }
 @Transactional
 public void changePassword(String email, ChangePasswordRequest input) {
  if (!input.newPassword().equals(input.confirmPassword())
    || input.newPassword().getBytes(StandardCharsets.UTF_8).length > 72
    || input.currentPassword().getBytes(StandardCharsets.UTF_8).length > 72
    || input.newPassword().equals(input.currentPassword())) {
   throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid new password");
  }
  String currentHash = jdbc.query("SELECT password_hash FROM users WHERE email=? FOR UPDATE",
    (row, index) -> row.getString("password_hash"), email).stream().findFirst()
    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
  if (!encoder.matches(input.currentPassword(), currentHash)) {
   throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
  }
  jdbc.update("UPDATE users SET password_hash=? WHERE email=?", encoder.encode(input.newPassword()), email);
 }
}
