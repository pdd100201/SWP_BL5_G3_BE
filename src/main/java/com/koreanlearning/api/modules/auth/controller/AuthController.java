package com.koreanlearning.api.modules.auth.controller;
import com.koreanlearning.api.modules.account.service.AccountService;
import com.koreanlearning.api.modules.auth.service.DatabaseUserDetails;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.context.*;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
@RestController @RequestMapping("/api/v1/auth")
public class AuthController{
 private final AccountService accounts;private final DatabaseUserDetails users;
 public AuthController(AccountService accounts,DatabaseUserDetails users){this.accounts=accounts;this.users=users;}
 @PostMapping("/register") @ResponseStatus(HttpStatus.ACCEPTED) public void register(@RequestBody JsonNode input){accounts.register(input);}
 @PostMapping("/login") public JsonNode login(@RequestBody JsonNode input,HttpServletRequest request,HttpServletResponse response){
  String email=input.path("email").asString(""),password=input.path("password").asString("");
  org.springframework.security.core.userdetails.UserDetails user;
  try{user=users.loadUserByUsername(email);}catch(Exception e){throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials");}
  if(!user.isEnabled()||!PasswordEncoderFactories.createDelegatingPasswordEncoder().matches(password,user.getPassword()))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials");
  if(request.getSession(false)!=null)request.changeSessionId();
  var context=SecurityContextHolder.createEmptyContext();
  context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(user,null,user.getAuthorities()));
  SecurityContextHolder.setContext(context);
  new HttpSessionSecurityContextRepository().saveContext(context,request,response);
  return accounts.profile(user.getUsername());
 }
 @DeleteMapping("/session") @ResponseStatus(HttpStatus.NO_CONTENT) public void logout(HttpServletRequest request){var s=request.getSession(false);if(s!=null)s.invalidate();SecurityContextHolder.clearContext();}
}
