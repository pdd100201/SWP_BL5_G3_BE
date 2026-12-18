package com.koreanlearning.api.features.administration.service;
import tools.jackson.databind.JsonNode;
public interface AccountManagementService {
 JsonNode list(String query,int page,int size);
 void update(String actor,long id,JsonNode input);
 JsonNode create(JsonNode input);
}
