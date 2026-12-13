package com.koreanlearning.api.features.hangul.controller;

import com.koreanlearning.api.features.contentmanagement.service.LearningContentService;
import com.koreanlearning.api.features.contentmanagement.service.ModuleContentAccess;
import com.koreanlearning.api.features.contentmanagement.dto.LearningContentDto.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/v1/hangul")
public class HangulController {
    private final LearningContentService service;
    private final ModuleContentAccess access;

    public HangulController(LearningContentService service, ModuleContentAccess access) {
        this.service = service;
        this.access = access;
    }

    @GetMapping
    public List<JsonNode> list() {
        return service.published("hangul");
    }

    @GetMapping("/management")
    public Snapshot management(Authentication user) {
        access.requireRead(user, "hangul");
        return service.read("hangul");
    }

    @GetMapping("/characters")
    public JsonNode characters(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return service.publishedPage("hangul", page, size);
    }

    @GetMapping("/characters/{id}")
    public JsonNode character(@PathVariable String id) { return service.publishedItem("hangul", id); }

    @PutMapping("/management/{id}")
    public Snapshot update(@PathVariable String id, @Valid @RequestBody Mutation request, Authentication user) {
        access.requireWrite(user, "hangul");
        return service.mutate("hangul", id, request);
    }
}
