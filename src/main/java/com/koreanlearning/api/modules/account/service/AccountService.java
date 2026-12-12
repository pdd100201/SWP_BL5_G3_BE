package com.koreanlearning.api.modules.account.service;
import tools.jackson.databind.JsonNode;
import com.koreanlearning.api.modules.account.dto.ChangePasswordRequest;
public interface AccountService {
    JsonNode profile(String email);
    void register(JsonNode input);
    JsonNode update(String email, JsonNode input);
    void changePassword(String email, ChangePasswordRequest input);
    JsonNode preferences(String email, JsonNode input);
}
