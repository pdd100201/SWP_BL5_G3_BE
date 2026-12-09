package com.koreanlearning.api.modules.account.controller;
import com.koreanlearning.api.modules.account.service.AccountService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
@RestController @RequestMapping("/api/v1/me")
public class AccountController{
 private final AccountService service;public AccountController(AccountService service){this.service=service;}
 @GetMapping public JsonNode get(Authentication a){return service.profile(a.getName());}
 @PatchMapping public JsonNode update(Authentication a,@RequestBody JsonNode body){return service.update(a.getName(),body);}
 @GetMapping("/preferences") public JsonNode preferences(Authentication a){return service.profile(a.getName());}
 @PutMapping("/preferences") public JsonNode preferences(Authentication a,@RequestBody JsonNode body){return service.preferences(a.getName(),body);}
}
