package com.koreanlearning.api.features.grammar.service.impl;

import com.koreanlearning.api.features.grammar.repository.GrammarRepository;
import com.koreanlearning.api.features.grammar.service.GrammarService;
import com.koreanlearning.api.shared.api.*;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class GrammarServiceImpl implements GrammarService {
    private static final Set<String> STATUSES = Set.of("LEARNING", "MASTERED", "REVIEW");
    private final GrammarRepository repository;
    private final ObjectMapper json;

    public GrammarServiceImpl(GrammarRepository repository, ObjectMapper json) {
        this.repository = repository;
        this.json = json;
    }

    public JsonNode list(String user, Integer level, String category, String keyword, String status, int page, int size) {
        CatalogQuery query = new CatalogQuery(keyword, page, size);
        String selectedCategory = CatalogQuery.text(category, 80);
        String selectedStatus = CatalogQuery.text(status, 20);
        if (!selectedStatus.isEmpty() && !STATUSES.contains(selectedStatus)) throw invalidStatus();
        return json.valueToTree(CatalogPage.from(repository.list(user, level(level), selectedCategory, selectedStatus, query), query));
    }

    public JsonNode get(String user, String code) { return repository.get(user, CatalogQuery.code(code)); }

    @Transactional
    public JsonNode state(String user, String code, JsonNode input) {
        String status = ApiData.text(input, "status", 20);
        if (!STATUSES.contains(status)) throw invalidStatus();
        repository.saveState(user, CatalogQuery.code(code), status);
        return json.createObjectNode().put("status", status);
    }

    public JsonNode summary(String user, Integer level) { return repository.summary(user, level(level)); }

    private int level(Integer level) {
        if (level != null && (level < 1 || level > 6)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid TOPIK study level");
        }
        return level == null ? 0 : level;
    }

    private ResponseStatusException invalidStatus() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid grammar learning status");
    }
}

