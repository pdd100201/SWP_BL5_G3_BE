package com.koreanlearning.api.features.learningprogress.service.impl;
import com.koreanlearning.api.features.learningprogress.api.LearningAttemptAccess;
import com.koreanlearning.api.features.learningprogress.repository.LearningAttemptRepository;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
@Service
public class LearningAttemptService implements LearningAttemptAccess {
    private final LearningAttemptRepository repository;
    public LearningAttemptService(LearningAttemptRepository repository) { this.repository = repository; }
    public JsonNode get(String owner, String type, String code) { return repository.get(owner, type, code); }
    public JsonNode lock(String owner, String type, String code) { return repository.lock(owner, type, code); }
    public JsonNode save(String owner, String type, String code, JsonNode data) { return repository.save(owner, type, code, data); }
    public int activity(String owner, String type, String id, int xp) { return repository.activity(owner, type, id, xp); }
    public void completeLesson(String owner, String type, String id) { repository.completeLesson(owner, type, id); }
}
