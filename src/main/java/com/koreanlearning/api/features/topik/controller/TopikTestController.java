package com.koreanlearning.api.features.topik.controller;

import com.koreanlearning.api.features.contentmanagement.service.LearningContentService;
import com.koreanlearning.api.features.contentmanagement.service.ModuleContentAccess;
import com.koreanlearning.api.features.contentmanagement.dto.LearningContentDto.*;
import com.koreanlearning.api.features.learningprogress.api.LearningAttemptAccess;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/v1/topik/tests")
public class TopikTestController {
    private final LearningContentService service;
    private final ModuleContentAccess access;
    private final LearningAttemptAccess attempts;
    private final ObjectMapper json;

    public TopikTestController(LearningContentService service, ModuleContentAccess access, LearningAttemptAccess attempts, ObjectMapper json) {
        this.service = service;
        this.access = access;
        this.attempts = attempts;
        this.json = json;
    }

    @GetMapping
    public List<JsonNode> list() {
        return service.published("topik");
    }

    @GetMapping("/management")
    public Snapshot management(Authentication user) {
        access.requireRead(user, "topik");
        return service.read("topik");
    }

    @GetMapping("/{code}")
    public JsonNode detail(@PathVariable String code) { return service.publishedItem("topik", code); }

    @PutMapping("/management/{id}")
    public Snapshot update(@PathVariable String id, @Valid @RequestBody Mutation request, Authentication user) {
        access.requireWrite(user, "topik");
        return service.mutate("topik", id, request);
    }

    @PostMapping("/{id}/result")
    @Transactional
    public Result grade(@PathVariable String id, @Valid @RequestBody Submission request, Authentication user) {
        Result result = service.grade(id, request);
        if (user != null && user.isAuthenticated() && user.getAuthorities().stream()
                .anyMatch(role -> role.getAuthority().equals("ROLE_LEARNER"))) {
            String owner = user.getName();
            String key = owner + ":" + id + ":" + request.revision() + ":" + request.answers();
            String attemptId = UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8)).toString();
            var snapshot = json.createObjectNode().put("id", attemptId).put("lessonCode", id)
                    .put("mode", "SELF_PRACTICE").put("status", "COMPLETED");
            snapshot.set("result", json.valueToTree(result));
            attempts.save(owner, "topik", attemptId, snapshot);
            attempts.completeLesson(owner, "topik", attemptId);
        }
        return result;
    }
}
