package com.koreanlearning.api.modules.admin.service;

import com.koreanlearning.api.modules.admin.dto.ModuleGrants;
import java.util.List;
import org.springframework.security.core.Authentication;

public interface ModuleGrantService {
    List<String> modulesFor(Authentication manager);

    ModuleGrants current();

    ModuleGrants replace(List<String> modules);
}
