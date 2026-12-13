package com.koreanlearning.api.features.shadowing.service;

import tools.jackson.databind.JsonNode;

public interface ShadowingService {
    JsonNode lesson(String id);
    String script(String id);
}
