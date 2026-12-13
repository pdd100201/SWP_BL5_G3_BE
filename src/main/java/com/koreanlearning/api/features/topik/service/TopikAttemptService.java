package com.koreanlearning.api.features.topik.service;

import com.koreanlearning.api.features.topik.dto.TopikAttemptRequest.*;
import tools.jackson.databind.JsonNode;

public interface TopikAttemptService {
    JsonNode start(String owner, Start request);
    JsonNode get(String owner, String id);
    JsonNode saveAnswers(String owner, String id, Answers request);
    JsonNode submit(String owner, String id, Answers request);
    JsonNode result(String owner, String id);
}
