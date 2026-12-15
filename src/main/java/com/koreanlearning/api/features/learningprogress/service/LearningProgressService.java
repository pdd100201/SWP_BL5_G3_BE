package com.koreanlearning.api.features.learningprogress.service;

import tools.jackson.databind.JsonNode;

public interface LearningProgressService {
    JsonNode summary(String user);
    JsonNode lessons(String user, String collection, String status, int page, int size);
    JsonNode completeWriting(String user, JsonNode input);
}
