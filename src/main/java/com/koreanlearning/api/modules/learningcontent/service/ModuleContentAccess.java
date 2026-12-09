package com.koreanlearning.api.modules.learningcontent.service;

import com.koreanlearning.api.modules.admin.service.ModuleGrantService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class ModuleContentAccess {
    private final ModuleGrantService grants;
    public ModuleContentAccess(ModuleGrantService grants) {
        this.grants = grants;
    }
    public void requireRead(Authentication user, String module) {
        if (!has(user, "ROLE_ADMIN")) requireWrite(user, module);
    }
    public void requireWrite(Authentication user, String module) {
        if (!has(user, "ROLE_MANAGER") || !grants.modulesFor(user).contains(module)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Module permission required");
        }
    }
    private boolean has(Authentication user, String authority) {
        return user != null && user.isAuthenticated()
            && user.getAuthorities().stream().anyMatch(role -> role.getAuthority().equals(authority));
    }
}
