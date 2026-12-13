package com.koreanlearning.api.features.topik.controller;

import com.koreanlearning.api.features.contentmanagement.service.LearningContentService;
import com.koreanlearning.api.features.contentmanagement.service.ModuleContentAccess;
import com.koreanlearning.api.features.contentmanagement.dto.LearningContentDto.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/v1/topik/tests")
public class TopikTestController {
    private final LearningContentService service;
    private final ModuleContentAccess access;

    public TopikTestController(LearningContentService service, ModuleContentAccess access) {
        this.service = service;
        this.access = access;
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
    public Result grade(@PathVariable String id, @Valid @RequestBody Submission request) {
        return service.grade(id, request);
    }
}
