package com.koreanlearning.api.features.learningprogress.controller;

import static com.koreanlearning.api.shared.api.ApiData.owner;
import com.koreanlearning.api.features.learningprogress.service.LearningProgressService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/v1/progress/me")
public class LearningProgressController {
    private final LearningProgressService service;
    public LearningProgressController(LearningProgressService service) { this.service = service; }
    @GetMapping("/summary")
    public JsonNode summary(Authentication user) { return service.summary(owner(user)); }
    @GetMapping("/lessons")
    public JsonNode lessons(Authentication user, @RequestParam(defaultValue = "") String collection,
                            @RequestParam(defaultValue = "") String status,
                            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return service.lessons(owner(user), collection, status, page, size);
    }
    @PostMapping("/writing")
    public JsonNode completeWriting(Authentication user, @RequestBody JsonNode body) {
        return service.completeWriting(owner(user), body);
    }
}
