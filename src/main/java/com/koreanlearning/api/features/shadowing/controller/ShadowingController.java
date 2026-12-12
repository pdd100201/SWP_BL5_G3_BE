package com.koreanlearning.api.features.shadowing.controller;

import com.koreanlearning.api.features.contentmanagement.service.LearningContentService;
import com.koreanlearning.api.features.contentmanagement.service.ModuleContentAccess;
import com.koreanlearning.api.features.contentmanagement.dto.LearningContentDto.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/v1/video/lessons")
public class ShadowingController {
    private final LearningContentService service;
    private final ModuleContentAccess access;

    public ShadowingController(LearningContentService service, ModuleContentAccess access) {
        this.service = service;
        this.access = access;
    }

    @GetMapping
    public List<JsonNode> list() {
        return service.published("shadowing");
    }

    @GetMapping("/management")
    public Snapshot management(Authentication user) {
        access.requireRead(user, "shadowing");
        return service.read("shadowing");
    }

    @PutMapping("/management/{id}")
    public Snapshot update(@PathVariable String id, @Valid @RequestBody Mutation request, Authentication user) {
        access.requireWrite(user, "shadowing");
        return service.mutate("shadowing", id, request);
    }
}
