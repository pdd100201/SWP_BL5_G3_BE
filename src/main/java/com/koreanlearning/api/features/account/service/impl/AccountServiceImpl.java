package com.koreanlearning.api.features.account.service.impl;
import com.koreanlearning.api.features.account.service.AccountService;
import com.koreanlearning.api.features.account.dto.ChangePasswordRequest;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.util.*;
import com.koreanlearning.api.features.account.repository.AccountRepository;
import com.koreanlearning.api.features.account.api.AccountAccess;
import org.springframework.security.crypto.password.*;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.koreanlearning.api.shared.api.ApiData;
import tools.jackson.databind.*;
@Service
public class AccountServiceImpl implements AccountService, AccountAccess{
 private final AccountRepository repository;
 private final PasswordEncoder encoder=PasswordEncoderFactories.createDelegatingPasswordEncoder();
 public AccountServiceImpl(AccountRepository repository){this.repository=repository;}
 public JsonNode profile(String email){return repository.profile(email);}
 public void register(JsonNode input){
  String email=ApiData.text(input,"email",254).trim().toLowerCase(Locale.ROOT),password=ApiData.text(input,"password",72),
    name=ApiData.text(input,"displayName",100).trim();
  if(name.isBlank()||!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")||password.length()<12||password.getBytes(StandardCharsets.UTF_8).length>72)
   throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid email or password");
  try{repository.insert(email,encoder.encode(password),name);}
  catch(DuplicateKeyException ignored){throw new ResponseStatusException(HttpStatus.CONFLICT,"Account unavailable");}
 }
 @Override @Transactional
 public JsonNode createAccount(String email,String password,String name,String role){
  email=email.trim().toLowerCase(Locale.ROOT); name=name.trim();
  if(!Set.of("LEARNER","MANAGER","ADMIN").contains(role)||name.isBlank()||!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")||password.length()<12||password.getBytes(StandardCharsets.UTF_8).length>72)
   throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid account data");
  try{repository.insert(email,encoder.encode(password),name,role);return repository.account(email);}
  catch(DuplicateKeyException ignored){throw new ResponseStatusException(HttpStatus.CONFLICT,"Account unavailable");}
 }
 @Override
 @Transactional
 public org.springframework.security.core.userdetails.UserDetails googleUser(String subject,String email,String displayName,String currentPassword) {
  var linkedEmail=repository.googleEmail(subject);
  if(linkedEmail.isPresent())return activeCredentials(linkedEmail.get());
  try {
   var existingEmail=repository.existingEmail(email);
   if(existingEmail.isPresent()) {
    var user=activeCredentials(existingEmail.get());
    if(currentPassword==null||currentPassword.isBlank())
     throw new ResponseStatusException(HttpStatus.CONFLICT,"Sign in with your current password to link this Google account");
    if(currentPassword.getBytes(StandardCharsets.UTF_8).length>72||!encoder.matches(currentPassword,user.getPassword()))
     throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials");
   } else {
    repository.insert(email,encoder.encode(UUID.randomUUID().toString()+UUID.randomUUID()),displayName);
   }
   repository.linkGoogle(subject,email);
   return activeCredentials(email);
  } catch(DuplicateKeyException | ConcurrencyFailureException error) {
   throw new ResponseStatusException(HttpStatus.CONFLICT,"Account changed; request a new Google challenge and retry");
  }
 }
 private org.springframework.security.core.userdetails.UserDetails activeCredentials(String email) {
  var user=repository.credentials(email);
  if(!user.isEnabled())throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials");
  return user;
 }
 @Transactional public JsonNode update(String email,JsonNode input){
  String name=ApiData.text(input,"displayName",100).trim();
  if(name.isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid displayName");
  repository.updateName(email,name);return profile(email);
 }
 @Transactional public JsonNode preferences(String email,JsonNode input){
  String zone=ApiData.text(input,"timeZone",64),language=ApiData.text(input,"language",2);
  JsonNode value=input.path("dailyGoal");
  if(!value.isIntegralNumber()||!value.canConvertToInt())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid dailyGoal");
  int goal=value.asInt();
  try{ZoneId.of(zone);}catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid time zone");}
  if(!Set.of("VI","EN").contains(language)||goal<1||goal>1000)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
  repository.updatePreferences(email,zone,language,goal);return profile(email);
 }
 public long userId(String email) { return repository.userId(email); }
 public String timeZone(String email) { return repository.timeZone(email); }
 public org.springframework.security.core.userdetails.UserDetails credentials(String email) { return repository.credentials(email); }
 @Transactional
 public void changePassword(String email, ChangePasswordRequest input) {
  if (!input.newPassword().equals(input.confirmPassword())
    || input.newPassword().getBytes(StandardCharsets.UTF_8).length > 72
    || input.currentPassword().getBytes(StandardCharsets.UTF_8).length > 72
    || input.newPassword().equals(input.currentPassword())) {
   throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid new password");
  }
  String currentHash = repository.passwordHashForUpdate(email);
  if (!encoder.matches(input.currentPassword(), currentHash)) {
   throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
  }
  repository.updatePassword(email, encoder.encode(input.newPassword()));
 }
 public List<JsonNode> listAccounts(String query,int limit,long offset) { return repository.listAccounts(query,limit,offset); }
 public Map<String,String> lockAccount(long id) { return repository.lockAccount(id); }
 public void updateAccess(long id,String role,String status) { repository.updateAccess(id,role,status); }
}
