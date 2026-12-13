package com.koreanlearning.api.features.authentication.service;

import com.koreanlearning.api.features.authentication.dto.LoginRequest;
import com.koreanlearning.api.features.authentication.dto.AuthSessionResponse;
import com.koreanlearning.api.features.authentication.dto.GoogleLoginRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.JsonNode;

public interface AuthService {
    AuthSessionResponse session(Authentication user, CsrfToken csrf);
    JsonNode login(LoginRequest input, HttpServletRequest request, HttpServletResponse response);
    JsonNode googleLogin(GoogleLoginRequest input, HttpServletRequest request, HttpServletResponse response);
    void logout(HttpServletRequest request, HttpServletResponse response);
}
