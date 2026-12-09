package com.koreanlearning.api.modules.admin.service.impl;

import com.koreanlearning.api.modules.admin.dto.ModuleGrants;
import com.koreanlearning.api.modules.admin.repository.ModuleGrantRepository;
import com.koreanlearning.api.modules.admin.service.ModuleGrantService;
import com.koreanlearning.api.modules.learningcontent.service.LearningContentService;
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
public class ModuleGrantServiceImpl implements ModuleGrantService {
    private final ModuleGrantRepository repository;
    private final ObjectMapper json;
    private final String managerEmail;
    private final List<String> defaults;

    public ModuleGrantServiceImpl(ModuleGrantRepository repository, ObjectMapper json,
            @Value("${dami.catalog.manager-email:}") String managerEmail,
            @Value("${dami.catalog.manager-modules:}") String modules) {
        this.repository = repository;
        this.json = json;
        this.managerEmail = managerEmail;
        this.defaults = Arrays.stream(modules.split(",")).map(String::strip).filter(LearningContentService.KINDS::contains)
                .distinct().sorted().toList();
    }

    @Override
    public List<String> modulesFor(Authentication manager) {
        if (manager == null) return List.of();
        return repository.find(manager.getName()).map(value -> json.readValue(value, new TypeReference<List<String>>() {})).orElse(List.of());
    }

    @Override
    public ModuleGrants current() {
        requireConfiguredManager();
        List<String> modules = repository.find(managerEmail)
                .map(value -> json.readValue(value, new TypeReference<List<String>>() {})).orElse(defaults);
        return new ModuleGrants(managerEmail, modules);
    }

    @Override
    public ModuleGrants replace(List<String> modules) {
        requireConfiguredManager();
        if (!LearningContentService.KINDS.containsAll(modules)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown catalog module");
        }
        List<String> distinct = modules.stream().distinct().sorted().toList();
        repository.replace(managerEmail, json.writeValueAsString(distinct));
        return new ModuleGrants(managerEmail, distinct);
    }

    private void requireConfiguredManager() {
        if (managerEmail.isBlank()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Catalog manager not configured");
    }
}
