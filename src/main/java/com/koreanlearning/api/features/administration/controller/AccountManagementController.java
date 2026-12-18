package com.koreanlearning.api.features.administration.controller;
import com.koreanlearning.api.features.administration.service.AccountManagementService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
@RestController @RequestMapping("/api/v1/admin/accounts")
public class AccountManagementController{
 private final AccountManagementService service;
 public AccountManagementController(AccountManagementService service){this.service=service;}
 private void requireAdmin(Authentication user){if(user==null||user.getAuthorities().stream().noneMatch(a->a.getAuthority().equals("ROLE_ADMIN")))throw new ResponseStatusException(HttpStatus.FORBIDDEN);}
 @GetMapping public JsonNode list(Authentication user,@RequestParam(defaultValue="")String q,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){requireAdmin(user);return service.list(q,page,size);}
 @PostMapping public JsonNode create(Authentication user,@RequestBody JsonNode input){requireAdmin(user);return service.create(input);}
 @PutMapping("/{userId}") @ResponseStatus(HttpStatus.NO_CONTENT)
 public void update(Authentication user,@PathVariable long userId,@RequestBody JsonNode input){requireAdmin(user);service.update(user.getName(),userId,input);}
}
