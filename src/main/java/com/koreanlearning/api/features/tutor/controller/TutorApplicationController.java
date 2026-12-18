package com.koreanlearning.api.features.tutor.controller;

import com.koreanlearning.api.features.tutor.repository.TutorApplicationRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/v1/tutor-applications")
public class TutorApplicationController {
    private final TutorApplicationRepository repository;
    public TutorApplicationController(TutorApplicationRepository repository) { this.repository = repository; }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public JsonNode create(Authentication user, @RequestBody JsonNode input) {
        requireLearner(user);
        validatePhone(input);
        if (repository.existsFor(user.getName())) throw new ResponseStatusException(HttpStatus.CONFLICT, "Tài khoản đang có đơn chờ duyệt hoặc đã được duyệt");
        return repository.create(user.getName(), input);
    }

    @GetMapping("/mine")
    public List<JsonNode> mine(Authentication user) { requireLearner(user); return repository.mine(user.getName()); }

    @GetMapping("/management")
    public List<JsonNode> all(Authentication user) { requireStaff(user); return repository.all(); }

    @PutMapping("/management/{id}/approve")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void approve(Authentication user, @PathVariable long id) { requireStaff(user); repository.review(id, user.getName(), "APPROVED", ""); }

    @PutMapping("/management/{id}/reject")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reject(Authentication user, @PathVariable long id, @RequestBody(required = false) JsonNode input) { requireStaff(user); repository.review(id, user.getName(), "REJECTED", input == null ? "" : input.path("note").asString("")); }

    @DeleteMapping("/management/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication user, @PathVariable long id) { requireStaff(user); repository.delete(id); }

    @PutMapping("/management/{id}")
    public JsonNode update(Authentication user, @PathVariable long id, @RequestBody JsonNode input) { requireStaff(user); validatePhone(input); repository.update(id, input); return repository.all().stream().filter(item -> item.path("id").asLong() == id).findFirst().orElseThrow(); }

    private void validatePhone(JsonNode input) {
        String phone = input.path("phone").asText("").trim();
        if (!phone.isEmpty() && !phone.matches("0[0-9 ]{8,19}")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Số điện thoại không hợp lệ");
    }

    private void requireLearner(Authentication user) { if (user == null || user.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_LEARNER"))) throw new ResponseStatusException(HttpStatus.FORBIDDEN); }
    private void requireStaff(Authentication user) { if (user == null || user.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_MANAGER") || a.getAuthority().equals("ROLE_ADMIN"))) throw new ResponseStatusException(HttpStatus.FORBIDDEN); }
}
