package com.koreanlearning.api.features.learningprogress.controller;

import static com.koreanlearning.api.shared.api.ApiData.owner;
import com.koreanlearning.api.features.learningprogress.service.GameBoxService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/v1/game-box/sessions")
public class GameBoxController {
    private final GameBoxService games;

    public GameBoxController(GameBoxService games) { this.games = games; }

    @PostMapping
    // Game Box > Bat dau: Tao phien cho tai khoan dang nhap.
    public JsonNode start(Authentication user, @RequestBody JsonNode input) {
        return games.start(owner(user), input);
    }

    @GetMapping("/{id}")
    // Khoi phuc phien theo ma va tai khoan hien tai.
    public JsonNode get(Authentication user, @PathVariable String id) {
        return games.get(owner(user), id);
    }

    @PostMapping("/{id}/complete")
    // Hoan thanh van choi: Chuyen dap an cho dich vu cham diem, khong nhan so XP tu trinh duyet.
    public JsonNode complete(Authentication user, @PathVariable String id, @RequestBody JsonNode input) {
        return games.complete(owner(user), id, input);
    }
}
