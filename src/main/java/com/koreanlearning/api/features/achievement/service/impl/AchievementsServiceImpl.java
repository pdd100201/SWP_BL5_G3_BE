package com.koreanlearning.api.features.achievement.service.impl;

import com.koreanlearning.api.features.achievement.service.AchievementsService;
import com.koreanlearning.api.features.achievement.api.AchievementSummaryAccess;
import com.koreanlearning.api.features.collectible.api.CollectibleAccess;
import com.koreanlearning.api.features.studycollection.api.StudyCollectionAccess;
import com.koreanlearning.api.shared.api.ApiData;
import java.util.ArrayList;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

@Service
public class AchievementsServiceImpl implements AchievementsService {
    private final AchievementSummaryAccess summary;
    private final CollectibleAccess collectibles;
    private final StudyCollectionAccess collections;
    private final ObjectMapper json;

    public AchievementsServiceImpl(AchievementSummaryAccess summary, CollectibleAccess collectibles,
                                   StudyCollectionAccess collections, ObjectMapper json) {
        this.summary = summary; this.collectibles = collectibles; this.collections = collections; this.json = json;
    }

    public JsonNode summary(String user) { return summary.summary(user); }

    public JsonNode journey(String user, Integer level, int page, int size) {
        if (level != null && (level < 1 || level > 6)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        var stages = new ArrayList<JsonNode>();
        boolean foundCurrent = false;
        for (JsonNode original : collections.progress(user)) {
            if (original.path("lessonCount").asInt() == 0 || level != null && original.path("level").asInt() != level) continue;
            ObjectNode stage = (ObjectNode) original.deepCopy();
            boolean completed = stage.path("completedLessons").asInt() == stage.path("lessonCount").asInt();
            stage.put("status", completed ? "COMPLETED" : foundCurrent ? "UPCOMING" : "CURRENT");
            if (!completed) foundCurrent = true;
            stages.add(stage);
        }
        return ApiData.page(json, stages, page, size);
    }

    public JsonNode badges(String user, int page, int size) {
        return collectibles.collectibles(user, "achievement-badge", page, size);
    }
}