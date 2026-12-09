package com.koreanlearning.api.modules.admin.controller;

import com.koreanlearning.api.modules.admin.dto.CatalogGrants;
import com.koreanlearning.api.modules.admin.service.CatalogGrantService;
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
public class CatalogGrantController {
    private final CatalogGrantService grants;

    public CatalogGrantController(CatalogGrantService grants) {
        this.grants = grants;
    }

    @GetMapping
    public CatalogGrants get(Authentication user) {
        requireAdmin(user);
        return grants.current();
    }

    @PutMapping
    public CatalogGrants put(Authentication user, @Valid @RequestBody CatalogGrants.Update update) {
        requireAdmin(user);
        return grants.replace(update.modules());
    }

    private void requireAdmin(Authentication user) {
        if (user == null || user.getAuthorities().stream().noneMatch(role -> role.getAuthority().equals("ROLE_ADMIN"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin permission required");
        }
    }
}
