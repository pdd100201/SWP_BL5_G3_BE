package com.koreanlearning.api.features.reading.service.impl;

import com.koreanlearning.api.features.reading.dto.ReadingSubmissionRequest;
import com.koreanlearning.api.features.reading.repository.ReadingRepository;
import com.koreanlearning.api.features.learningprogress.api.LearningAttemptAccess;
import com.koreanlearning.api.features.reading.service.ReadingService;
import com.koreanlearning.api.shared.api.ApiData;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.TreeMap;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

@Service
@Transactional(readOnly = true)
public class ReadingServiceImpl implements ReadingService {
    private final ReadingRepository repository;
    private final ObjectMapper json;
    private final LearningAttemptAccess attempts;
    public ReadingServiceImpl(ReadingRepository repository, ObjectMapper json, LearningAttemptAccess attempts) {
        this.repository = repository; this.json = json; this.attempts = attempts;
    }
    public JsonNode list(int page, int size, Integer level) {
        var passages = repository.list();
        if (level != null) passages = passages.stream().filter(item -> item.path("level").asInt() == level).toList();
        return ApiData.page(json, passages, page, size);
    }

    public JsonNode get(String code) {
        ObjectNode passage = repository.get(code);
        String contentVersion = contentVersion(passage);
        // Arbitrary content_json may contain authored answers; expose only the explicit reading fields.
        passage.remove("content");
        for (JsonNode question : passage.path("questions")) {
            ((ObjectNode) question).remove("explanation");
            for (JsonNode choice : question.path("choices")) ((ObjectNode) choice).remove("correct");
        }
        passage.put("contentVersion", contentVersion);
        return passage;
    }

    @Transactional
    public JsonNode check(String user, String code, ReadingSubmissionRequest request) {
        JsonNode passage = repository.get(code);
        if (passage.path("revision").asInt() != request.revision()
                || !contentVersion(passage).equals(request.contentVersion())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Reading changed. Reload before answering.");
        }
        JsonNode questions = passage.path("questions");
        if (questions.isEmpty()) throw new ResponseStatusException(HttpStatus.CONFLICT, "No published reading questions");
        if (request.answers().size() != questions.size()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Answer every question");
        int correct = 0;
        var feedback = json.createArrayNode();
        for (JsonNode question : questions) {
            String chosen = request.answers().get(question.path("id").asString());
            boolean found = false;
            String expected = null;
            int correctChoices = 0;
            for (JsonNode choice : question.path("choices")) {
                if (choice.path("id").asString().equals(chosen)) found = true;
                if (choice.path("correct").asInt() == 1) { expected = choice.path("id").asString(); correctChoices++; }
            }
            if (correctChoices != 1) throw new ResponseStatusException(HttpStatus.CONFLICT, "Reading question needs one correct choice");
            if (!found) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid choice");
            if (expected.equals(chosen)) correct++;
            feedback.addObject().put("questionId", question.path("id").asString()).put("correctChoiceId", expected)
                    .put("explanation", question.path("explanation").asString());
        }
        ObjectNode result = json.createObjectNode().put("code", code).put("correct", correct).put("total", questions.size());
        result.set("feedback", feedback);
        result.put("xp", 25);
        String attemptId = UUID.nameUUIDFromBytes((user + "|reading|" + code + "|" + request.contentVersion())
                .getBytes(StandardCharsets.UTF_8)).toString();
        ObjectNode attempt = json.createObjectNode().put("status", "COMPLETED").put("mode", "SELF_PRACTICE")
                .put("lessonCode", code).put("contentCode", code).put("contentVersion", request.contentVersion());
        attempt.set("result", result);
        attempts.save(user, "reading", attemptId, attempt);
        attempts.activity(user, "reading", attemptId, 25);
        attempts.completeLesson(user, "reading", attemptId);
        return result;
    }

    private String contentVersion(JsonNode passage) {
        ObjectNode snapshot = (ObjectNode) passage.deepCopy();
        snapshot.remove("content");
        try {
            byte[] bytes = json.writeValueAsString(canonical(snapshot)).getBytes(StandardCharsets.UTF_8);
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException(unavailable);
        }
    }

    private JsonNode canonical(JsonNode value) {
        if (value.isObject()) {
            var fields = new TreeMap<String, JsonNode>();
            value.properties().forEach(entry -> fields.put(entry.getKey(), canonical(entry.getValue())));
            ObjectNode object = json.createObjectNode();
            fields.forEach(object::set);
            return object;
        }
        if (value.isArray()) {
            var array = json.createArrayNode();
            value.forEach(element -> array.add(canonical(element)));
            return array;
        }
        return value;
    }
}
