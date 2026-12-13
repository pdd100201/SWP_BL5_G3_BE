package com.koreanlearning.api.features.learningprogress.api;
import tools.jackson.databind.JsonNode;
public interface LearningAttemptAccess {
    JsonNode get(String owner, String type, String code);
    JsonNode lock(String owner, String type, String code);
    JsonNode save(String owner, String type, String code, JsonNode data);
    void activity(String owner, String type, String id, int xp);
    void completeLesson(String owner, String type, String id);
}
