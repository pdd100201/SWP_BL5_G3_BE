package com.koreanlearning.api.features.pronunciation.service;
import java.util.List;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;
public interface PronunciationService {
    JsonNode stages(String user,int page,int size);
    List<JsonNode> sounds(String group);
    JsonNode lessons(String code,int page,int size);
    JsonNode lesson(String code);
    JsonNode start(String user,JsonNode input);
    JsonNode get(String user,String id);
    JsonNode submit(String user,String id,JsonNode input);
}
