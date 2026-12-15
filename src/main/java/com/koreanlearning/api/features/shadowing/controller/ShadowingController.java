package com.koreanlearning.api.features.shadowing.controller;

import com.koreanlearning.api.features.contentmanagement.service.LearningContentService;
import com.koreanlearning.api.features.contentmanagement.service.ModuleContentAccess;
import com.koreanlearning.api.features.contentmanagement.dto.LearningContentDto.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
import com.koreanlearning.api.features.shadowing.service.ShadowingService;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;

@RestController
@RequestMapping("/api/v1/video/lessons")
public class ShadowingController {
    private final LearningContentService service;
    private final ModuleContentAccess access;
    private final ShadowingService shadowing;

    public ShadowingController(LearningContentService service, ModuleContentAccess access, ShadowingService shadowing) {
        this.service = service;
        this.access = access;
        this.shadowing = shadowing;
    }

    @GetMapping
    public List<JsonNode> list() {
        return service.published("shadowing");
    }

    @GetMapping("/{code}")
    public JsonNode detail(@PathVariable String code) { return shadowing.lesson(code); }

    @GetMapping(value = "/{code}/script", produces = "text/plain;charset=UTF-8")
    public ResponseEntity<String> script(@PathVariable String code) {
        return ResponseEntity.ok().contentType(MediaType.parseMediaType("text/plain;charset=UTF-8"))
                .header("Content-Disposition", "attachment; filename=\"shadowing-script.txt\"")
                .body(shadowing.script(code));
    }

    @PostMapping("/{code}/completion")
    public JsonNode complete(Authentication user, @PathVariable String code, @RequestBody JsonNode body) {
        return shadowing.complete(com.koreanlearning.api.shared.api.ApiData.owner(user), code, body);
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
