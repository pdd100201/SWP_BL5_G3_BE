package com.koreanlearning.api.modules.account.service;
import tools.jackson.databind.JsonNode;
public interface AccountService {
    JsonNode profile(String email);
    void register(JsonNode input);
    JsonNode update(String email, JsonNode input);
    JsonNode preferences(String email, JsonNode input);
}
