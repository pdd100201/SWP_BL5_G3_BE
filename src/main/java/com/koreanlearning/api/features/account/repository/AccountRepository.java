package com.koreanlearning.api.features.account.repository;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.*;
@Repository
public class AccountRepository {
 private final JdbcTemplate jdbc;
 private final ObjectMapper json;
 public AccountRepository(JdbcTemplate jdbc, ObjectMapper json) { this.jdbc=jdbc; this.json=json; }
 public JsonNode profile(String email){
  return jdbc.query("SELECT * FROM users WHERE email=?",(r,n)->json.createObjectNode().put("userId",r.getLong("id"))
   .put("email",r.getString("email")).put("displayName",r.getString("display_name")).put("role",r.getString("role"))
   .put("timeZone",r.getString("timezone_name")).put("language",r.getString("language_code")).put("dailyGoal",r.getInt("daily_goal")),email)
   .stream().findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
 }
    public long userId(String email) {
        return jdbc.query("SELECT id FROM users WHERE email=?", (r, n) -> r.getLong(1), email)
            .stream().findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

 public String timeZone(String email) {
  return jdbc.queryForObject("SELECT timezone_name FROM users WHERE id=?", String.class, userId(email));
 }
 public org.springframework.security.core.userdetails.UserDetails credentials(String email) {
  return jdbc.query("SELECT email,password_hash,role,status FROM users WHERE email=?", (r,n) ->
   org.springframework.security.core.userdetails.User.withUsername(r.getString("email"))
    .password(r.getString("password_hash")).roles("EXPERT".equals(r.getString("role")) ? "LEARNER" : r.getString("role"))
    .disabled(!"ACTIVE".equals(r.getString("status"))).build(), email)
   .stream().findFirst().orElseThrow(() -> new org.springframework.security.core.userdetails.UsernameNotFoundException("Invalid credentials"));
 }
 public void insert(String email, String hash, String name) {
  jdbc.update("INSERT INTO users(email,password_hash,display_name,role,status) VALUES(?,?,?,'LEARNER','ACTIVE')",email,hash,name);
 }
 public void insert(String email, String hash, String name, String role) {
  jdbc.update("INSERT INTO users(email,password_hash,display_name,role,status) VALUES(?,?,?,?,'ACTIVE')",email,hash,name,role);
 }
 public JsonNode account(String email) {
  return jdbc.query("SELECT id,email,display_name,role,status FROM users WHERE email=?",
   (r,n)->(JsonNode)json.createObjectNode().put("id",r.getLong("id")).put("email",r.getString("email"))
    .put("displayName",r.getString("display_name")).put("role",r.getString("role")).put("status",r.getString("status")),email)
   .stream().findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
 }
 public Optional<String> googleEmail(String subject) {
  return jdbc.query("SELECT u.email FROM account_identities i JOIN users u ON u.id=i.user_id WHERE i.provider='GOOGLE' AND i.subject=?",
    (row,index)->row.getString("email"),subject).stream().findFirst();
 }
 public Optional<String> existingEmail(String email) {
  return jdbc.query("SELECT email FROM users WHERE email=? FOR UPDATE",(row,index)->row.getString("email"),email).stream().findFirst();
 }
 public void linkGoogle(String subject,String email) {
  jdbc.update("INSERT INTO account_identities(provider,subject,user_id) VALUES('GOOGLE',?,?)",subject,userId(email));
  jdbc.update("UPDATE users SET email_verified_at=COALESCE(email_verified_at,UTC_TIMESTAMP(6)) WHERE email=?",email);
 }
 public void updateName(String email, String name) { jdbc.update("UPDATE users SET display_name=? WHERE email=?",name,email); }
 public void updatePreferences(String email, String zone, String language, int goal) {
  jdbc.update("UPDATE users SET timezone_name=?,language_code=?,daily_goal=? WHERE email=?",zone,language,goal,email);
 }
 public String passwordHashForUpdate(String email) {
  return jdbc.query("SELECT password_hash FROM users WHERE email=? FOR UPDATE", (row,index)->row.getString("password_hash"),email)
   .stream().findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
 }
 public void updatePassword(String email,String hash) { jdbc.update("UPDATE users SET password_hash=? WHERE email=?",hash,email); }
 public List<JsonNode> listAccounts(String query,int limit,long offset) {
  String pattern=com.koreanlearning.api.shared.api.CatalogQuery.pattern(query);
  return jdbc.query("SELECT id,email,display_name,role,status FROM users WHERE email LIKE ? ESCAPE '!' OR display_name LIKE ? ESCAPE '!' ORDER BY id LIMIT ? OFFSET ?",
   (r,n)->(JsonNode)json.createObjectNode().put("id",r.getLong("id")).put("email",r.getString("email"))
    .put("displayName",r.getString("display_name")).put("role",r.getString("role")).put("status",r.getString("status")),pattern,pattern,limit,offset);
 }
 public Map<String,String> lockAccount(long id) {
  return jdbc.query("SELECT email,role FROM users WHERE id=? FOR UPDATE",(r,n)->Map.of("email",r.getString("email"),"role",r.getString("role")),id)
   .stream().findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
 }
 public void updateAccess(long id,String role,String status) { jdbc.update("UPDATE users SET role=?,status=? WHERE id=?",role,status,id); }
}
