package com.koreanlearning.api.features.reading.controller;

import static com.koreanlearning.api.shared.api.ApiData.owner;
import com.koreanlearning.api.features.reading.dto.ReadingSubmissionRequest;
import com.koreanlearning.api.features.reading.service.ReadingService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/v1/reading/passages")
public class ReadingController {
    private final ReadingService service;
    public ReadingController(ReadingService service) { this.service = service; }
    @GetMapping
    public JsonNode list(Authentication user, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size, @RequestParam(required = false) Integer level) {
        owner(user); return service.list(page, size, level);
    }
    @GetMapping("/{code}")
    public JsonNode get(Authentication user, @PathVariable String code) { owner(user); return service.get(code); }
    @PostMapping("/{code}/submission")
    public JsonNode check(Authentication user, @PathVariable String code, @Valid @RequestBody ReadingSubmissionRequest request) {
        return service.check(owner(user), code, request);
    }
}
