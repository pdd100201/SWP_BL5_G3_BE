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
    // Chi tra video bai hoc da cong bo cho man luyen noi.
    public List<JsonNode> list() {
        return service.published("shadowing");
    }

    @GetMapping("/{code}")
    // Tra du lieu bai hoc theo ma video tren duong dan.
    public JsonNode detail(@PathVariable String code) { return shadowing.lesson(code); }

    @GetMapping(value = "/{code}/script", produces = "text/plain;charset=UTF-8")
    // Tai loi luyen: Gui phu de duoi dang tep van ban UTF-8 de giu nguyen chu Han.
    public ResponseEntity<String> script(@PathVariable String code) {
        return ResponseEntity.ok().contentType(MediaType.parseMediaType("text/plain;charset=UTF-8"))
                .header("Content-Disposition", "attachment; filename=\"shadowing-script.txt\"")
                .body(shadowing.script(code));
    }

    @PostMapping("/{code}/completion")
    // Danh dau da luyen xong: Lay nguoi hoc tu phien dang nhap va chuyen diem sang dich vu kiem tra.
    public JsonNode complete(Authentication user, @PathVariable String code, @RequestBody JsonNode body) {
        return shadowing.complete(com.koreanlearning.api.shared.api.ApiData.owner(user), code, body);
    }

    @GetMapping("/management")
    // Kiem tra quyen doc truoc khi tra phien ban danh muc quan ly.
    public Snapshot management(Authentication user) {
        access.requireRead(user, "shadowing");
        return service.read("shadowing");
    }

    @PutMapping("/management/{id}")
    // Kiem tra quyen ghi truoc khi thay doi video trong danh muc.
    public Snapshot update(@PathVariable String id, @Valid @RequestBody Mutation request, Authentication user) {
        access.requireWrite(user, "shadowing");
        return service.mutate("shadowing", id, request);
    }
}
