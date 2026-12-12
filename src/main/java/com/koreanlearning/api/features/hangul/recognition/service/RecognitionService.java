package com.koreanlearning.api.features.hangul.recognition.service;
import java.util.List;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;
public interface RecognitionService {
    JsonNode config();
    JsonNode start(String user,JsonNode input);
    JsonNode get(String user,String id);
    JsonNode result(String user,String id);
    JsonNode submit(String user,String id,JsonNode input);
}
