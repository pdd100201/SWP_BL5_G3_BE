package com.koreanlearning.api.features.communityshadowing.controller;

import com.koreanlearning.api.features.communityshadowing.repository.CommunityShadowingRepository;
import com.koreanlearning.api.features.learningprogress.api.LearningAttemptAccess;
import com.koreanlearning.api.shared.api.ApiData;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

@RestController
@RequestMapping("/api/v1/community/shadowing")
public class CommunityShadowingController {
    private final CommunityShadowingRepository repository;
    private final LearningAttemptAccess attempts;
    private final ObjectMapper json;

    public CommunityShadowingController(CommunityShadowingRepository repository, LearningAttemptAccess attempts, ObjectMapper json) {
        this.repository = repository; this.attempts = attempts; this.json = json;
    }

    @GetMapping
    // Shadowing cong dong > Video cong dong: Danh sach cong dong chi hien video da cong bo.
    public List<JsonNode> published() { return repository.published(); }

    @GetMapping("/mine")
    // Video shadowing cua ban: Dung danh tinh tu phien dang nhap de loc bai cua toi.
    public List<JsonNode> mine(Authentication user) { return repository.mine(user.getName()); }

    @PostMapping("/submissions")
    @ResponseStatus(HttpStatus.CREATED)
    // Gui video shadowing > Gui duyet: Gan video gui duyet voi tai khoan lay tu phien dang nhap.
    public JsonNode submit(Authentication user, @RequestBody JsonNode input) {
        if (input.path("title").asString("").isBlank() || input.path("videoUrl").asString("").isBlank()
                || !input.path("cues").isArray() || input.path("cues").isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title, videoUrl and cues are required");
        }
        return repository.create(user.getName(), input);
    }

    @PostMapping("/{id}/completion")
    // Hoc > Danh dau da luyen xong: Ghi nhan luot luyen va XP cho video cong dong da cong bo.
    public JsonNode complete(Authentication user, @PathVariable long id) {
        String owner = ApiData.owner(user);
        repository.requirePublished(id);
        String attemptId = UUID.nameUUIDFromBytes((owner + "|community-shadowing|" + id).getBytes(StandardCharsets.UTF_8)).toString();
        ObjectNode attempt = json.createObjectNode().put("status", "COMPLETED").put("mode", "SHADOWING").put("lessonCode", String.valueOf(id)).put("score", 100);
        attempts.save(owner, "shadowing", attemptId, attempt);
        attempts.activity(owner, "shadowing", attemptId, 30);
        return json.createObjectNode().put("score", 100).put("xp", 30);
    }

    @GetMapping("/management")
    // Quan ly Shadowing cong dong > Trang thai: Du ten ham la pending, man quan ly lay tat ca trang thai qua management.
    public List<JsonNode> pending(Authentication user) { requireStaff(user); return repository.management(); }

    @PutMapping("/management/{id}/unpublish")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    // Ngung cong bo: An video dang cong bo ma van giu bai gui trong he thong.
    public void unpublish(Authentication user, @PathVariable long id) {
        requireStaff(user); repository.setStatus(id, user.getName(), "PUBLISHED", "HIDDEN");
    }

    @PutMapping("/management/{id}/reopen")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    // Cong bo: Yeu cau cong bo lai video sau khi kiem tra quyen.
    public void reopen(Authentication user, @PathVariable long id) {
        requireStaff(user); repository.publish(id, user.getName());
    }

    @DeleteMapping("/management/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    // Xoa: Xoa bai gui khoi he thong thay vi chuyen sang trang thai an.
    public void delete(Authentication user, @PathVariable long id) {
        requireStaff(user); repository.delete(id);
    }

    @PutMapping("/management/{id}/approve")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    // Cong bo: Kiem tra quyen nhan su truoc khi duyet video.
    public void approve(Authentication user, @PathVariable long id) {
        requireStaff(user); repository.review(id, user.getName(), "PUBLISHED", "");
    }

    @PutMapping("/management/{id}/reject")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    // Tu choi > Ly do tu choi: Luu trang thai tu choi cung ghi chu cua nguoi duyet neu co.
    public void reject(Authentication user, @PathVariable long id, @RequestBody(required = false) JsonNode input) {
        requireStaff(user); repository.review(id, user.getName(), "REJECTED", input == null ? "" : input.path("note").asString(""));
    }

    // Chi tai khoan Manager hoac Admin moi duoc xu ly hang doi duyet.
    private void requireStaff(Authentication user) {
        if (user == null || user.getAuthorities().stream().noneMatch(a ->
                a.getAuthority().equals("ROLE_MANAGER") || a.getAuthority().equals("ROLE_ADMIN"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Staff permission required");
        }
    }
}
