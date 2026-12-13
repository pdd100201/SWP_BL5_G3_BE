package com.koreanlearning.api.features.authentication.controller;

import com.koreanlearning.api.features.account.service.AccountService;
import com.koreanlearning.api.features.authentication.dto.LoginRequest;
import com.koreanlearning.api.features.authentication.dto.AuthSessionResponse;
import com.koreanlearning.api.features.authentication.dto.GoogleLoginRequest;
import com.koreanlearning.api.features.authentication.dto.GoogleChallengeResponse;
import com.koreanlearning.api.features.authentication.service.GoogleSignInService;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import com.koreanlearning.api.features.authentication.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AccountService accounts;
    private final AuthService auth;
    private final GoogleSignInService google;

    public AuthController(AccountService accounts, AuthService auth, GoogleSignInService google) {
        this.accounts = accounts;
        this.auth = auth;
        this.google = google;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void register(@RequestBody JsonNode input) {
        accounts.register(input);
    }

    @GetMapping("/providers")
    public java.util.Map<String, Boolean> providers(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        return java.util.Map.of("googleEnabled", google.enabled());
    }

    @GetMapping("/google/challenge")
    public GoogleChallengeResponse googleChallenge(HttpServletRequest request, HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        return google.challenge(request);
    }

    @PostMapping("/google")
    public JsonNode googleLogin(@Valid @RequestBody GoogleLoginRequest input,
            HttpServletRequest request, HttpServletResponse response) {
        return auth.googleLogin(input, request, response);
    }

    @GetMapping("/session")
    public AuthSessionResponse session(Authentication user, CsrfToken token, HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        return auth.session(user, token);
    }

    @PostMapping("/login")
    public JsonNode login(@Valid @RequestBody LoginRequest input,
            HttpServletRequest request, HttpServletResponse response) {
        return auth.login(input, request, response);
    }

    @DeleteMapping("/session")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        auth.logout(request, response);
    }
}
