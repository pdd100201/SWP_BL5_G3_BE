package com.koreanlearning.api.modules.admin.service;

import com.koreanlearning.api.modules.admin.dto.CatalogGrants;
import java.util.List;
import org.springframework.security.core.Authentication;

public interface CatalogGrantService {
    List<String> modulesFor(Authentication manager);

    CatalogGrants current();

    CatalogGrants replace(List<String> modules);
}
