package com.koreanlearning.api.features.administration.controller;

import com.koreanlearning.api.features.administration.dto.ModuleGrants;
import com.koreanlearning.api.features.administration.service.ModuleGrantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/learning-catalog/admin/manager-grants")
public class ModuleGrantController {
    private final ModuleGrantService grants;

    public ModuleGrantController(ModuleGrantService grants) {
        this.grants = grants;
    }

    @GetMapping
    public ModuleGrants get(Authentication user) {
        requireAdmin(user);
        return grants.current();
    }

    @PutMapping
    public ModuleGrants put(Authentication user, @Valid @RequestBody ModuleGrants.Update update) {
        requireAdmin(user);
        return grants.replace(update.modules());
    }

    private void requireAdmin(Authentication user) {
        if (user == null || user.getAuthorities().stream().noneMatch(role -> role.getAuthority().equals("ROLE_ADMIN"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin permission required");
        }
    }
}
