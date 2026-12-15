package com.koreanlearning.api.features.topik.service.impl;

import com.koreanlearning.api.features.contentmanagement.service.LearningContentService;
import com.koreanlearning.api.features.learningprogress.api.LearningAttemptAccess;
import com.koreanlearning.api.features.learningprogress.service.XpPolicy;
import com.koreanlearning.api.features.topik.dto.TopikAttemptRequest.*;
import com.koreanlearning.api.features.topik.service.TopikAttemptService;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

@Service
public class TopikAttemptServiceImpl implements TopikAttemptService {
    private final LearningContentService content;
    private final LearningAttemptAccess attempts;
    private final ObjectMapper json;

    public TopikAttemptServiceImpl(LearningContentService content, LearningAttemptAccess attempts, ObjectMapper json) {
        this.content = content;
        this.attempts = attempts;
        this.json = json;
    }

    @Override
    @Transactional
    public JsonNode start(String owner, Start request) {
        JsonNode test = content.read("topik").records().stream()
                .filter(entry -> entry.id().equals(request.testId()) && entry.published() != null)
                .findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Published test not found"))
                .published();
        if (!test.path("questions").isArray() || test.path("questions").isEmpty()
                || test.path("questions").size() > 200 || test.path("duration").asInt() < 1
                || test.path("duration").asInt() > 300) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Published test is incomplete");
        }
        for (JsonNode question : test.path("questions")) {
            JsonNode options = question.path("options"), correct = question.path("correct");
            if (!options.isArray() || options.size() < 2 || options.size() > 4
                    || !correct.isIntegralNumber() || correct.asInt() < 0 || correct.asInt() >= options.size()
                    || !("Nghe".equals(question.path("section").asString()) || "Đọc".equals(question.path("section").asString()))) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Published question is incomplete");
            }
        }
        Instant now = Instant.now();
        ObjectNode session = json.createObjectNode()
                .put("id", UUID.randomUUID().toString()).put("lessonCode", request.testId())
                .put("mode", request.mode()).put("status", "IN_PROGRESS").put("startedAt", now.toString());
        if (request.mode().equals("TIMED")) session.put("deadlineAt", now.plusSeconds(test.path("duration").asInt() * 60L).toString());
        session.set("test", test.deepCopy());
        session.set("answers", json.createObjectNode());
        attempts.save(owner, "topik", session.path("id").asString(), session);
        return view(session);
    }

    @Override
    @Transactional
    public JsonNode get(String owner, String id) {
        ObjectNode session = lock(owner, id);
        if (!completed(session) && expired(session)) finish(owner, session, true);
        return view(session);
    }

    @Override
    @Transactional
    public JsonNode saveAnswers(String owner, String id, Answers request) {
        ObjectNode session = lock(owner, id);
        if (completed(session)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Attempt already completed");
        if (expired(session)) {
            finish(owner, session, true);
            return view(session);
        }
        validateAnswers(session, request.answers());
        session.set("answers", json.valueToTree(request.answers()));
        attempts.save(owner, "topik", id, session);
        return view(session);
    }

    @Override
    @Transactional
    public JsonNode submit(String owner, String id, Answers request) {
        ObjectNode session = lock(owner, id);
        JsonNode submission = json.valueToTree(request.answers());
        if (completed(session)) {
            if (!session.path("timedOut").asBoolean() && !submission.equals(session.path("answers"))) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Attempt already submitted with different answers");
            }
            return session.path("result");
        }
        boolean timedOut = expired(session);
        if (!timedOut) {
            validateAnswers(session, request.answers());
            session.set("answers", submission);
        }
        return finish(owner, session, timedOut);
    }

    @Override
    @Transactional
    public JsonNode result(String owner, String id) {
        ObjectNode session = lock(owner, id);
        if (!completed(session) && expired(session)) finish(owner, session, true);
        if (!completed(session)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Submit the attempt first");
        return session.path("result");
    }

    private ObjectNode lock(String owner, String id) { return (ObjectNode) attempts.lock(owner, "topik", id); }

    private void validateAnswers(JsonNode session, Map<Integer, Integer> answers) {
        JsonNode questions = session.path("test").path("questions");
        for (var answer : answers.entrySet()) {
            if (answer.getKey() < 0 || answer.getKey() >= questions.size() || answer.getValue() == null
                    || answer.getValue() < 0 || answer.getValue() >= questions.get(answer.getKey()).path("options").size()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid answer index");
            }
        }
    }

    private JsonNode finish(String owner, ObjectNode session, boolean timedOut) {
        ObjectNode scores = json.createObjectNode();
        var correctAnswers = json.createArrayNode();
        var feedback = json.createArrayNode();
        int index = 0, correctCount = 0;
        for (JsonNode question : session.path("test").path("questions")) {
            int correct = question.path("correct").asInt();
            JsonNode answer = session.path("answers").path(String.valueOf(index));
            boolean matches = answer.isIntegralNumber() && answer.asInt() == correct;
            String name = question.path("section").asString();
            ObjectNode section = scores.has(name) ? (ObjectNode) scores.get(name) : scores.putObject(name);
            section.put("total", section.path("total").asInt() + 1);
            section.put("correct", section.path("correct").asInt() + (matches ? 1 : 0));
            if (matches) correctCount++;
            correctAnswers.add(correct);
            feedback.addObject().put("questionIndex", index++).put("correctChoiceIndex", correct)
                    .put("explanation", question.path("explanation").asString(""));
        }
        ObjectNode result = json.createObjectNode().put("sessionId", session.path("id").asString())
                .put("correct", correctCount).put("total", index).put("timedOut", timedOut);
        result.set("scores", scores);
        result.set("correctAnswers", correctAnswers);
        result.set("feedback", feedback);
        session.put("status", "COMPLETED").put("timedOut", timedOut).put("completedAt", Instant.now().toString());
        session.set("result", result);
        attempts.save(owner, "topik", session.path("id").asString(), session);
        int accuracy = index == 0 ? 0 : Math.round(correctCount * 100f / index);
        int xp = accuracy >= 80 ? XpPolicy.calculate(100, accuracy, 0, 1) : 0;
        attempts.activity(owner, "topik", session.path("id").asString(), xp);
        result.put("xp", xp);
        return result;
    }

    private boolean completed(JsonNode session) { return "COMPLETED".equals(session.path("status").asString()); }
    private boolean expired(JsonNode session) {
        return session.hasNonNull("deadlineAt") && !Instant.now().isBefore(Instant.parse(session.path("deadlineAt").asString()));
    }

    private JsonNode view(ObjectNode session) {
        ObjectNode out = session.deepCopy();
        for (JsonNode question : out.path("test").path("questions")) {
            ((ObjectNode) question).remove("correct");
            ((ObjectNode) question).remove("explanation");
        }
        out.put("serverTime", Instant.now().toString());
        return out;
    }
}
