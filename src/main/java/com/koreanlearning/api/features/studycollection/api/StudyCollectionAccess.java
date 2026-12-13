package com.koreanlearning.api.features.studycollection.api;
import java.util.List;
import tools.jackson.databind.JsonNode;
public interface StudyCollectionAccess {
    List<JsonNode> resources(String type);
    JsonNode resource(String type, String code);
    List<JsonNode> progress(String user);
    List<JsonNode> lessonsForUser(String user, String collectionCode);
}
