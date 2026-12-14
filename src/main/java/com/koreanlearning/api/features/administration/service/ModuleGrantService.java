package com.koreanlearning.api.features.administration.service;

import com.koreanlearning.api.features.administration.dto.ModuleGrants;
import java.util.List;
import org.springframework.security.core.Authentication;

public interface ModuleGrantService {
    java.util.Set<String> CATALOG_MODULES = java.util.Set.of("hangul", "recognition", "shadowing", "topik");
    List<String> modulesFor(Authentication manager);

    ModuleGrants current();

    ModuleGrants replace(List<String> modules);
}
