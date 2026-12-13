package com.koreanlearning.api.features.achievement.api;

import tools.jackson.databind.JsonNode;

public interface AchievementSummaryAccess {
    JsonNode summary(String user);
}
