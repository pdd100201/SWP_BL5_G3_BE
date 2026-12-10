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
        String email = configuredManager();
        if (email.isBlank()) return new ModuleGrants("", List.of());
        List<String> modules = repository.find(email)
                .map(value -> json.readValue(value, new TypeReference<List<String>>() {})).orElse(defaults);
        return new ModuleGrants(email, modules);
    }

    @Override
    public ModuleGrants replace(List<String> modules) {
        String email = configuredManager();
        if (email.isBlank()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No manager account exists");
        if (!LearningContentService.KINDS.containsAll(modules)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown catalog module");
        }
        List<String> distinct = modules.stream().distinct().sorted().toList();
        repository.replace(email, json.writeValueAsString(distinct));
        return new ModuleGrants(email, distinct);
    }

    private String configuredManager() {
        return managerEmail.isBlank() ? repository.firstManager().orElse("") : managerEmail;
    }
}
