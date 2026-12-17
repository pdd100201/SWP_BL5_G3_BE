package com.koreanlearning.api.features.learningprogress.service;

import static org.junit.jupiter.api.Assertions.*;
import com.koreanlearning.api.features.learningprogress.api.LearningAttemptAccess;
import com.koreanlearning.api.features.contentmanagement.api.GameBoxVocabulary;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class GameBoxServiceTest {
    @Test
    void gradesOnServerAndRewardsOnlyOncePerSession() {
        var json = new JsonMapper();
        var memory = new MemoryAttempts();
        var game = new GameBoxService(memory, words(), json);
        var start = game.start("learner", json.readTree("{\"gameId\":\"word_catch\",\"difficulty\":\"hard\"}"));
        var id = start.path("id").asString();
        assertEquals(3, start.path("items").size());
        var answers = json.createObjectNode();
        var values = answers.putArray("answers");
        for (JsonNode item : start.path("items")) values.add(meaning(item.path("prompt").asString()));
        assertEquals(150, game.complete("learner", id, answers).path("xpEarned").asInt());
        assertEquals(150, game.complete("learner", id, answers).path("xpEarned").asInt());
        assertEquals(1, memory.awards);
    }

    @Test
    void gradesJamoCompositionAndPartialAnswers() {
        var json = new JsonMapper();
        var game = new GameBoxService(new MemoryAttempts(), words(), json);
        var start = game.start("learner", json.readTree("{\"gameId\":\"syllable_builder\",\"difficulty\":\"easy\"}"));
        var result = game.complete("learner", start.path("id").asString(),
                json.readTree("{\"answers\":[\"ㅎ + ㅏ + ㄴ\",\"wrong\",\"ㄱ + ㅏ\"]}"));
        assertEquals(2, result.path("correct").asInt());
        assertEquals(50, result.path("xpEarned").asInt());
    }

    @Test
    void doesNotRewardACompletedGameBelowSixtyPercentAccuracy() {
        var json = new JsonMapper();
        var game = new GameBoxService(new MemoryAttempts(), words(), json);
        var start = game.start("learner", json.readTree("{\"gameId\":\"word_catch\",\"difficulty\":\"hard\"}"));
        var answers = json.createObjectNode();
        var values = answers.putArray("answers");
        int index = 0;
        for (JsonNode item : start.path("items")) values.add(index++ == 2 ? meaning(item.path("prompt").asString()) : "wrong");
        var result = game.complete("learner", start.path("id").asString(), answers);
        assertEquals(1, result.path("correct").asInt());
        assertEquals(0, result.path("xpEarned").asInt());
    }

    @Test
    void keepsPublishedVocabularySnapshotAfterCatalogChanges() {
        var json = new JsonMapper();
        var currentWords = new java.util.concurrent.atomic.AtomicReference<>(words().publishedWords());
        var game = new GameBoxService(new MemoryAttempts(), currentWords::get, json);
        var start = game.start("learner", json.readTree("{\"gameId\":\"word_catch\",\"difficulty\":\"easy\"}"));
        var answers = json.createObjectNode();
        var values = answers.putArray("answers");
        for (JsonNode item : start.path("items")) {
            assertFalse(item.has("answer"));
            values.add(meaning(item.path("prompt").asString()));
        }
        currentWords.set(java.util.List.of());
        assertEquals(3, game.complete("learner", start.path("id").asString(), answers).path("correct").asInt());
    }

    private static class MemoryAttempts implements LearningAttemptAccess {
        final Map<String, JsonNode> sessions = new HashMap<>();
        int awards;
        public JsonNode get(String owner, String type, String code) { return sessions.get(code); }
        public JsonNode lock(String owner, String type, String code) { return get(owner, type, code); }
        public JsonNode save(String owner, String type, String code, JsonNode data) { sessions.put(code, data); return data; }
        public int activity(String owner, String type, String id, int xp) { awards++; return xp; }
        public void completeLesson(String owner, String type, String id) {}
    }

    private static GameBoxVocabulary words() {
        return () -> java.util.List.of(
                new GameBoxVocabulary.Word("학교", "trường học"),
                new GameBoxVocabulary.Word("물", "nước"),
                new GameBoxVocabulary.Word("사람", "người"));
    }

    private static String meaning(String korean) {
        return switch (korean) {
            case "학교" -> "trường học";
            case "물" -> "nước";
            case "사람" -> "người";
            default -> throw new IllegalArgumentException(korean);
        };
    }
}
