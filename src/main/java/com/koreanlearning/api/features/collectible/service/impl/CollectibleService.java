package com.koreanlearning.api.features.collectible.service.impl;

import com.koreanlearning.api.features.collectible.api.CollectibleAccess;
import com.koreanlearning.api.features.collectible.repository.CollectibleRepository;
import com.koreanlearning.api.features.achievement.api.AchievementSummaryAccess;
import com.koreanlearning.api.shared.api.ApiData;
import java.util.Set;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

@Service
public class CollectibleService implements CollectibleAccess {
    private static final Set<String> METRICS = Set.of("xp", "streakDays", "bestStreakDays", "learnedCharacters", "activeDays");
    private static final Set<String> TASK_METRICS = Set.of("writing", "reading", "shadowing", "topik", "grammar", "recognition", "pronunciation");
    private final CollectibleRepository repository;
    private final AchievementSummaryAccess summaries;
    private final ObjectMapper json;
    public CollectibleService(CollectibleRepository repository, ObjectMapper json, AchievementSummaryAccess summaries) {
        this.repository = repository; this.json = json; this.summaries = summaries;
    }

    // Lay bo suu tap theo tai khoan va loai truoc khi tra ket qua phan trang.
    public ObjectNode collectibles(String user, String type, int page, int size) {
        // Ghep trang thai mo khoa voi so lieu thanh tich de tinh tien do cua tung the.
        JsonNode summary = summaries.summary(user);
        var rows = repository.forUser(user, type).stream().map(original -> {
            ObjectNode item = (ObjectNode) original.deepCopy();
            JsonNode unlocked = original.path("unlocked");
            item.put("unlocked", unlocked.isBoolean() ? unlocked.asBoolean() : unlocked.isIntegralNumber() && unlocked.asInt() == 1);
            String metric = item.path("metric").asString();
            boolean available = (METRICS.contains(metric) || TASK_METRICS.contains(metric))
                    && item.path("target").isIntegralNumber() && item.path("target").asLong() > 0;
            item.put("progressAvailable", available);
            if (available) {
                // Tien do Sticker va Buu thiep: current la so luot da lam, target la so luot can dat.
                long current = TASK_METRICS.contains(metric) ? item.path("current").asLong() : summary.path(metric).asLong();
                item.put("current", current);
                // Da mo khoa va phan tram tien do la hai truong rieng. Phan tram hien thi khong vuot 100.
                item.put("progressPercent", (int) Math.min(100, 100.0 * current / item.path("target").asLong()));
            } else {
                item.putNull("current");
                item.putNull("progressPercent");
            }
            return (JsonNode) item;
        }).toList();
        return ApiData.page(json, rows, page, size);
    }
}
