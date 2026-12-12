package com.koreanlearning.api.features.grammar.service;
import java.util.List;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;
public interface GrammarService {
    List<JsonNode> filter(String user,Integer level,String category,String q,String status);
    JsonNode list(String user,Integer level,String category,String q,String status,int page,int size);
    JsonNode get(String code);
    JsonNode state(String user,String code,JsonNode input);
    JsonNode summary(String user,Integer level);
}
