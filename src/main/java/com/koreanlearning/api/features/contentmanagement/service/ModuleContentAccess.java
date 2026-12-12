package com.koreanlearning.api.features.contentmanagement.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class ModuleContentAccess {
    public void requireRead(Authentication user, String module) {
        if (!has(user, "ROLE_ADMIN")) requireWrite(user, module);
    }
    public void requireWrite(Authentication user, String module) {
        if (!has(user, "ROLE_MANAGER") && !has(user, "ROLE_ADMIN")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Module permission required");
        }
    }
    private boolean has(Authentication user, String authority) {
        return user != null && user.isAuthenticated()
            && user.getAuthorities().stream().anyMatch(role -> role.getAuthority().equals(authority));
    }
}
