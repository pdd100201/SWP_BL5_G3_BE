package com.koreanlearning.api.features.account.service;
import tools.jackson.databind.JsonNode;
import com.koreanlearning.api.features.account.dto.ChangePasswordRequest;
public interface AccountService {
    JsonNode profile(String email);
    void register(JsonNode input);
    org.springframework.security.core.userdetails.UserDetails googleUser(String subject, String email, String displayName, String currentPassword);
    JsonNode update(String email, JsonNode input);
    void changePassword(String email, ChangePasswordRequest input);
    JsonNode preferences(String email, JsonNode input);
}
