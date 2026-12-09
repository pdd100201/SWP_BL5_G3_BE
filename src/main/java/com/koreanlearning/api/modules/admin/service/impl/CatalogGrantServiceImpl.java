package com.koreanlearning.api.modules.admin.service.impl;

import com.koreanlearning.api.modules.admin.dto.CatalogGrants;
import com.koreanlearning.api.modules.admin.repository.CatalogGrantRepository;
import com.koreanlearning.api.modules.admin.service.CatalogGrantService;
import com.koreanlearning.api.modules.catalog.service.LearningCatalogService;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Service
public class CatalogGrantServiceImpl implements CatalogGrantService {
    private final CatalogGrantRepository repository;
    private final ObjectMapper json;
    private final String managerEmail;
    private final List<String> defaults;

    public CatalogGrantServiceImpl(CatalogGrantRepository repository, ObjectMapper json,
            @Value("${dami.catalog.manager-email:}") String managerEmail,
            @Value("${dami.catalog.manager-modules:}") String modules) {
        this.repository = repository;
        this.json = json;
        this.managerEmail = managerEmail;
        this.defaults = Arrays.stream(modules.split(",")).map(String::strip).filter(LearningCatalogService.KINDS::contains)
                .distinct().sorted().toList();
    }

    @Override
    public List<String> modulesFor(Authentication manager) {
        if (manager == null || managerEmail.isBlank() || !managerEmail.equalsIgnoreCase(manager.getName())) return List.of();
        return current().modules();
    }

    @Override
    public CatalogGrants current() {
        requireConfiguredManager();
        List<String> modules = repository.find(managerEmail)
                .map(value -> json.readValue(value, new TypeReference<List<String>>() {})).orElse(defaults);
        return new CatalogGrants(managerEmail, modules);
    }

    @Override
    public CatalogGrants replace(List<String> modules) {
        requireConfiguredManager();
        if (!LearningCatalogService.KINDS.containsAll(modules)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown catalog module");
        }
        List<String> distinct = modules.stream().distinct().sorted().toList();
        repository.replace(managerEmail, json.writeValueAsString(distinct));
        return new CatalogGrants(managerEmail, distinct);
    }

    private void requireConfiguredManager() {
        if (managerEmail.isBlank()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Catalog manager not configured");
    }
}
