package com.koreanlearning.api.modules.catalog.controller;

import static org.springframework.http.HttpStatus.FORBIDDEN;

import com.koreanlearning.api.modules.catalog.dto.LearningCatalogDto.Mutation;
import com.koreanlearning.api.modules.catalog.dto.LearningCatalogDto.Result;
import com.koreanlearning.api.modules.catalog.dto.LearningCatalogDto.Session;
import com.koreanlearning.api.modules.catalog.dto.LearningCatalogDto.Snapshot;
import com.koreanlearning.api.modules.catalog.dto.LearningCatalogDto.Submission;
import com.koreanlearning.api.modules.catalog.service.LearningCatalogService;
import com.koreanlearning.api.modules.admin.service.CatalogGrantService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/v1/learning-catalog")
public class LearningCatalogController {
    private final LearningCatalogService catalog;
    private final CatalogGrantService grants;

    public LearningCatalogController(LearningCatalogService catalog, CatalogGrantService grants) {
        this.catalog = catalog;
        this.grants = grants;
    }

    @GetMapping("/session")
    public Session session(Authentication user, CsrfToken csrf) {
        List<String> modules = has(user, "ROLE_MANAGER") ? grants.modulesFor(user) : List.of();
        String role = has(user, "ROLE_ADMIN") ? "admin" : has(user, "ROLE_MANAGER") ? "manager" : "learner";
        return new Session(role, user != null && user.isAuthenticated(), modules, csrf.getHeaderName(), csrf.getToken());
    }

    @GetMapping("/published/{kind}")
    public List<JsonNode> published(@PathVariable String kind) {
        return catalog.published(kind);
    }

    @GetMapping("/staff/{kind}")
    public Snapshot read(@PathVariable String kind, Authentication user) {
        if (!has(user, "ROLE_ADMIN") && !canManage(user, kind)) throw denied();
        return catalog.read(kind);
    }

    @PutMapping("/staff/{kind}/{id}")
    public Snapshot mutate(@PathVariable String kind, @PathVariable String id, @Valid @RequestBody Mutation request,
            Authentication user) {
        if (!canManage(user, kind)) throw denied();
        return catalog.mutate(kind, id, request);
    }

    @PostMapping("/published/topik/{id}/result")
    public Result grade(@PathVariable String id, @Valid @RequestBody Submission submission) {
        return catalog.grade(id, submission);
    }

    private boolean canManage(Authentication user, String kind) {
        return LearningCatalogService.KINDS.contains(kind)
                && has(user, "ROLE_MANAGER") && grants.modulesFor(user).contains(kind);
    }

    private boolean has(Authentication user, String authority) {
        return user != null && user.getAuthorities().stream().anyMatch(grant -> grant.getAuthority().equals(authority));
    }

    private ResponseStatusException denied() {
        return new ResponseStatusException(FORBIDDEN, "Catalog permission required");
    }
}
