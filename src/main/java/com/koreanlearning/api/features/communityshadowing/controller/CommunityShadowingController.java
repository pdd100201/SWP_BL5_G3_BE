package com.koreanlearning.api.features.communityshadowing.controller;

import com.koreanlearning.api.features.communityshadowing.repository.CommunityShadowingRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/v1/community/shadowing")
public class CommunityShadowingController {
    private final CommunityShadowingRepository repository;

    public CommunityShadowingController(CommunityShadowingRepository repository) { this.repository = repository; }

    @GetMapping
    public List<JsonNode> published() { return repository.published(); }

    @GetMapping("/mine")
    public List<JsonNode> mine(Authentication user) { return repository.mine(user.getName()); }

    @PostMapping("/submissions")
    @ResponseStatus(HttpStatus.CREATED)
    public JsonNode submit(Authentication user, @RequestBody JsonNode input) {
        if (input.path("title").asString("").isBlank() || input.path("videoUrl").asString("").isBlank()
                || !input.path("cues").isArray() || input.path("cues").isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title, videoUrl and cues are required");
        }
        return repository.create(user.getName(), input);
    }

    @GetMapping("/management")
    public List<JsonNode> pending(Authentication user) { requireStaff(user); return repository.pending(); }

    @PutMapping("/management/{id}/approve")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void approve(Authentication user, @PathVariable long id) {
        requireStaff(user); repository.review(id, user.getName(), "PUBLISHED", "");
    }

    @PutMapping("/management/{id}/reject")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reject(Authentication user, @PathVariable long id, @RequestBody(required = false) JsonNode input) {
        requireStaff(user); repository.review(id, user.getName(), "REJECTED", input == null ? "" : input.path("note").asString(""));
    }

    private void requireStaff(Authentication user) {
        if (user == null || user.getAuthorities().stream().noneMatch(a ->
                a.getAuthority().equals("ROLE_MANAGER") || a.getAuthority().equals("ROLE_ADMIN"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Staff permission required");
        }
    }
}
