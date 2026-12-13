package com.koreanlearning.api.features.reading.service.impl;

import com.koreanlearning.api.features.reading.dto.ReadingSubmissionRequest;
import com.koreanlearning.api.features.reading.repository.ReadingRepository;
import com.koreanlearning.api.features.reading.service.ReadingService;
import com.koreanlearning.api.shared.api.ApiData;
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
    public ReadingServiceImpl(ReadingRepository repository, ObjectMapper json) { this.repository = repository; this.json = json; }
    public JsonNode list(int page, int size) { return ApiData.page(json, repository.list(), page, size); }

    public JsonNode get(String code) {
        ObjectNode passage = repository.get(code);
        // Arbitrary content_json may contain authored answers; expose only the explicit reading fields.
        passage.remove("content");
        for (JsonNode question : passage.path("questions")) {
            ((ObjectNode) question).remove("explanation");
            for (JsonNode choice : question.path("choices")) ((ObjectNode) choice).remove("correct");
        }
        return passage;
    }

    public JsonNode check(String code, ReadingSubmissionRequest request) {
        JsonNode passage = repository.get(code);
        if (passage.path("revision").asInt() != request.revision()) {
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
        return result;
    }
}
