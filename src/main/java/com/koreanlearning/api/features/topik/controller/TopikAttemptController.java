package com.koreanlearning.api.features.topik.controller;

import static com.koreanlearning.api.shared.api.ApiData.owner;
import com.koreanlearning.api.features.topik.dto.TopikAttemptRequest.*;
import com.koreanlearning.api.features.topik.service.TopikAttemptService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/v1/topik/sessions")
public class TopikAttemptController {
    private final TopikAttemptService service;
    public TopikAttemptController(TopikAttemptService service) { this.service = service; }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public JsonNode start(Authentication user, @Valid @RequestBody Start request) { return service.start(owner(user), request); }
    @GetMapping("/{id}")
    public JsonNode get(Authentication user, @PathVariable String id) { return service.get(owner(user), id); }
    @PutMapping("/{id}/answers")
    public JsonNode answers(Authentication user, @PathVariable String id, @Valid @RequestBody Answers request) { return service.saveAnswers(owner(user), id, request); }
    @PutMapping("/{id}/submission")
    public JsonNode submit(Authentication user, @PathVariable String id, @Valid @RequestBody Answers request) { return service.submit(owner(user), id, request); }
    @GetMapping("/{id}/result")
    public JsonNode result(Authentication user, @PathVariable String id) { return service.result(owner(user), id); }
}
