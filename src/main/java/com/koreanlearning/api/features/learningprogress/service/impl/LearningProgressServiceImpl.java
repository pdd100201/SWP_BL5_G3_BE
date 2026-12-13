package com.koreanlearning.api.features.learningprogress.service.impl;

import com.koreanlearning.api.features.learningprogress.service.LearningProgressService;
import com.koreanlearning.api.features.learningprogress.repository.LearningProgressRepository;
import com.koreanlearning.api.features.studycollection.api.StudyCollectionAccess;
import com.koreanlearning.api.shared.api.ApiData;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

@Service
@Transactional(readOnly = true)
public class LearningProgressServiceImpl implements LearningProgressService {
    private final StudyCollectionAccess collections;
    private final LearningProgressRepository repository;
    private final ObjectMapper json;
    public LearningProgressServiceImpl(StudyCollectionAccess collections, LearningProgressRepository repository, ObjectMapper json) {
        this.collections = collections; this.repository = repository; this.json = json;
    }

    public JsonNode summary(String user) {
        var lessons = collections.lessonsForUser(user, "");
        long completed = lessons.stream().filter(row -> "COMPLETED".equals(row.path("status").asString())).count();
        long started = lessons.stream().filter(row -> "IN_PROGRESS".equals(row.path("status").asString())).count();
        var attempts = repository.attempts(user);
        ObjectNode result = json.createObjectNode().put("totalLessons", lessons.size()).put("completedLessons", completed)
                .put("inProgressLessons", started).put("notStartedLessons", lessons.size() - completed - started)
                .put("totalAttempts", attempts.stream().mapToLong(row -> row.path("total").asLong()).sum())
                .put("completedAttempts", attempts.stream().mapToLong(row -> row.path("completed").asLong()).sum())
                .put("inProgressAttempts", attempts.stream().mapToLong(row -> row.path("inProgress").asLong()).sum());
        result.set("attemptsByType", json.valueToTree(attempts));
        return result;
    }

    public JsonNode lessons(String user, String collection, String status, int page, int size) {
        if (collection.length() > 80 || !Set.of("", "NOT_STARTED", "IN_PROGRESS", "COMPLETED").contains(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid progress filter");
        }
        if (!collection.isEmpty()) collections.resource("study-collection", collection);
        return ApiData.page(json, collections.lessonsForUser(user, collection).stream()
                .filter(row -> status.isEmpty() || status.equals(row.path("status").asString())).toList(), page, size);
    }
}
