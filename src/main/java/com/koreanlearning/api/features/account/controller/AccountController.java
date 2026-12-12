package com.koreanlearning.api.features.account.controller;
import com.koreanlearning.api.features.account.service.AccountService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
import com.koreanlearning.api.features.account.dto.ChangePasswordRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
@RestController @RequestMapping("/api/v1/me")
public class AccountController{
 private final AccountService service;public AccountController(AccountService service){this.service=service;}
 @GetMapping public JsonNode get(Authentication a){return service.profile(a.getName());}
 @PatchMapping public JsonNode update(Authentication a,@RequestBody JsonNode body){return service.update(a.getName(),body);}
 @PutMapping("/password") @ResponseStatus(HttpStatus.NO_CONTENT)
 public void changePassword(Authentication a, @Valid @RequestBody ChangePasswordRequest body){service.changePassword(a.getName(),body);}
 @GetMapping("/preferences") public JsonNode preferences(Authentication a){return service.profile(a.getName());}
 @PutMapping("/preferences") public JsonNode preferences(Authentication a,@RequestBody JsonNode body){return service.preferences(a.getName(),body);}
}
