package com.koreanlearning.api.features.hangul.recognition.service.impl;

import com.koreanlearning.api.features.hangul.recognition.service.RecognitionService;
import com.koreanlearning.api.features.hangul.recognition.repository.RecognitionRepository;
import com.koreanlearning.api.features.learningprogress.api.LearningAttemptAccess;
import com.koreanlearning.api.shared.api.ApiData;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

@Service
public class RecognitionServiceImpl implements RecognitionService {
    private final LearningAttemptAccess attempts;
    private final RecognitionRepository repository;
    private final ObjectMapper json;

    public RecognitionServiceImpl(LearningAttemptAccess attempts, ObjectMapper json, RecognitionRepository repository) {
        this.attempts = attempts;
        this.json = json;
        this.repository = repository;
    }

    public JsonNode config() {
        ObjectNode config = json.createObjectNode();
        config.set("modes", json.valueToTree(List.of("MEANING", "LISTENING")));
        config.set("questionCounts", json.valueToTree(List.of(5, 10, 20)));
        return config;
    }

    @Transactional
    public JsonNode start(String user, JsonNode input) {
        String mode = ApiData.text(input, "mode", 20);
        int count = input.path("questionCount").asInt();
        if (!input.path("questionCount").isIntegralNumber() || !Set.of("MEANING", "LISTENING").contains(mode)
                || !Set.of(5, 10, 20).contains(count)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        List<JsonNode> questions = new ArrayList<>(repository.questions().stream()
                .filter(question -> mode.equals(question.path("mode").asString())).toList());
        Collections.shuffle(questions);
        if (questions.size() < count) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient published questions");
        }
        ObjectNode session = json.createObjectNode().put("id", UUID.randomUUID().toString())
                .put("mode", mode).put("status", "IN_PROGRESS");
        session.set("questions", json.valueToTree(questions.subList(0, count)));
        attempts.save(user, "recognition", session.path("id").asString(), session);
        return publicSession(session);
    }

    public JsonNode get(String user, String id) { return publicSession(attempts.get(user, "recognition", id)); }

    private JsonNode publicSession(JsonNode original) {
        ObjectNode session = (ObjectNode) original.deepCopy();
        session.remove("result");
        session.remove("submission");
        for (JsonNode question : session.path("questions")) {
            ObjectNode data = (ObjectNode) question;
            data.remove("correctChoiceId");
            data.remove("explanation");
            data.remove("mode");
            data.remove("code");
        }
        return session;
    }

    public JsonNode result(String user, String id) {
        JsonNode session = attempts.get(user, "recognition", id);
        if (!"COMPLETED".equals(session.path("status").asString())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        return session.path("result");
    }

    @Transactional
    public JsonNode submit(String user, String id, JsonNode input) {
        ObjectNode session = (ObjectNode) attempts.lock(user, "recognition", id);
        if ("COMPLETED".equals(session.path("status").asString())) {
            if (!input.equals(session.path("submission"))) throw new ResponseStatusException(HttpStatus.CONFLICT);
            return session.path("result");
        }
        JsonNode answers = input.path("answers");
        if (!answers.isArray()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        Map<String, String> choices = new HashMap<>();
        for (JsonNode answer : answers) {
            String questionId = ApiData.text(answer, "questionId", 80);
            String choiceId = ApiData.text(answer, "choiceId", 80);
            if (choices.put(questionId, choiceId) != null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Repeated question");
            }
        }
        if (choices.size() != session.path("questions").size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Answer every question");
        }
        int correct = 0;
        var feedback = json.createArrayNode();
        for (JsonNode question : session.path("questions")) {
            String chosen = choices.remove(question.path("id").asString());
            boolean valid = false;
            for (JsonNode choice : question.path("choices")) {
                if (choice.path("id").asString().equals(chosen)) valid = true;
            }
            if (!valid) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid choice");
            if (question.path("correctChoiceId").asString().equals(chosen)) correct++;
            feedback.addObject().put("questionId", question.path("id").asString())
                    .put("correctChoiceId", question.path("correctChoiceId").asString())
                    .put("explanation", question.path("explanation").asString());
        }
        ObjectNode result = json.createObjectNode().put("sessionId", id).put("correct", correct)
                .put("total", session.path("questions").size());
        result.set("feedback", feedback);
        session.put("status", "COMPLETED");
        session.set("result", result);
        session.set("submission", input);
        attempts.save(user, "recognition", id, session);
        attempts.activity(user, "recognition", id, correct);
        return result;
    }
}