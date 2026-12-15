package com.koreanlearning.api.features.reading.service;

import com.koreanlearning.api.features.reading.dto.ReadingSubmissionRequest;
import tools.jackson.databind.JsonNode;

public interface ReadingService {
    JsonNode list(int page, int size);
    JsonNode get(String code);
    JsonNode check(String user, String code, ReadingSubmissionRequest request);
}
