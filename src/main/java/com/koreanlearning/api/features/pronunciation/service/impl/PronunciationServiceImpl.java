package com.koreanlearning.api.features.pronunciation.service.impl;

import com.koreanlearning.api.features.pronunciation.service.PronunciationService;
import com.koreanlearning.api.features.pronunciation.repository.PronunciationRepository;
import com.koreanlearning.api.features.learningprogress.api.LearningAttemptAccess;
import com.koreanlearning.api.shared.api.ApiData;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

@Service
public class PronunciationServiceImpl implements PronunciationService {
    private final PronunciationRepository repository;
    private final LearningAttemptAccess attempts;
    private final ObjectMapper json;

    public PronunciationServiceImpl(PronunciationRepository repository, ObjectMapper json, LearningAttemptAccess attempts) {
        this.repository = repository;
        this.json = json;
        this.attempts = attempts;
    }

    //12. o day service goi repository.resources("pronunciation-stage") de lay danh sach chang
    // page va size cho biet can tra trang nao va toi da bao nhieu chang
    //17 sau khi nhan duoc du lieu, dua data vao ApiData.page de dong goi
    //18 tiep theo return dua ket qua ve controller
    public JsonNode stages(String user, int page, int size) {
        return ApiData.page(json, repository.resources("pronunciation-stage"), page, size);
    }

    public List<JsonNode> sounds(String group) {
        return repository.resources("pronunciation-sound").stream()
                .filter(sound -> group.isEmpty() || group.equals(sound.path("group").asString())).toList();
    }

    public JsonNode lessons(String code, int page, int size) {
        repository.resource("pronunciation-stage", code);
        return ApiData.page(json, repository.resources("pronunciation-lesson").stream()
                .filter(lesson -> code.equals(lesson.path("stageCode").asString())).toList(), page, size);
    }

    public JsonNode lesson(String code) {
        ObjectNode lesson = (ObjectNode) repository.resource("pronunciation-lesson", code).deepCopy();
        lesson.remove("stageCode");
        lesson.remove("prerequisiteLessonCode");
        return lesson;
    }

    @Transactional
    public JsonNode start(String user, JsonNode input) {
        String code = ApiData.text(input, "lessonCode", 80);
        JsonNode lesson = repository.resource("pronunciation-lesson", code);
        if (!lesson.path("sounds").isArray() || lesson.path("sounds").isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No published sounds in this lesson");
        }
        var completed = repository.completedSession(user, code);
        if (completed.isPresent()) return completed.get();
        String prerequisite = lesson.path("prerequisiteLessonCode").asString("");
        if (!prerequisite.isEmpty() && repository.find(user, "pronunciation-complete", prerequisite).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Complete prerequisite lesson");
        }
        ObjectNode session = json.createObjectNode().put("id", UUID.randomUUID().toString())
                .put("lessonCode", code).put("status", "IN_PROGRESS");
        session.set("sounds", lesson.path("sounds"));
        attempts.save(user, "pronunciation-session", session.path("id").asString(), session);
        return session;
    }

    public JsonNode get(String user, String id) {
        return attempts.get(user, "pronunciation-session", id);
    }

    @Transactional
    public JsonNode submit(String user, String id, JsonNode input) {
        ObjectNode session = (ObjectNode) attempts.lock(user, "pronunciation-session", id);
        JsonNode submitted = input.path("completedSoundCodes");
        if (!submitted.isArray()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        Set<String> expected = new HashSet<>(), actual = new HashSet<>();
        for (JsonNode sound : session.path("sounds")) expected.add(sound.path("code").asString());
        for (JsonNode code : submitted) {
            if (!code.isString() || !actual.add(code.asString())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        if (expected.isEmpty() || !expected.equals(actual)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Complete required sounds");
        }
        if ("COMPLETED".equals(session.path("status").asString())) return session;
        session.put("status", "COMPLETED");
        attempts.save(user, "pronunciation-session", id, session);
        attempts.completeLesson(user, "pronunciation-session", id);
        attempts.activity(user, "pronunciation", id, 20);
        session.put("xp", 20);
        return session;
    }
}
