package com.koreanlearning.api.features.contentmanagement.service.impl;

import com.koreanlearning.api.features.contentmanagement.dto.CatalogManagementDto.*;
import com.koreanlearning.api.features.contentmanagement.dto.LearningContentDto.*;
import com.koreanlearning.api.features.contentmanagement.service.CatalogManagementService;
import com.koreanlearning.api.features.contentmanagement.service.LearningContentService;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CatalogManagementServiceImpl implements CatalogManagementService {
    private final LearningContentService catalog;
    public CatalogManagementServiceImpl(LearningContentService catalog) { this.catalog = catalog; }

    public List<Summary> overview() {
        return List.of("hangul", "shadowing", "topik").stream().map(kind -> {
            Snapshot snapshot = catalog.read(kind);
            return new Summary(kind, snapshot.version(), snapshot.records().size(),
                    snapshot.records().stream().filter(entry -> entry.draft() != null).count(),
                    snapshot.records().stream().filter(entry -> entry.published() != null).count());
        }).toList();
    }

    public Page list(String kind, String status, String query, int page, int size) {
        if (page < 0 || size < 1 || size > 100 || query.length() > 200
                || !Set.of("ALL", "DRAFT", "PUBLISHED", "PUBLISHED_WITH_DRAFT").contains(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid catalog filter or pagination");
        }
        Snapshot snapshot = catalog.read(kind);
        String term = query.strip().toLowerCase(Locale.ROOT);
        List<Item> matches = snapshot.records().stream().map(this::item)
                .filter(item -> status.equals("ALL") || status.equals(item.status())
                        || status.equals("DRAFT") && item.draft() != null
                        || status.equals("PUBLISHED") && item.published() != null)
                .filter(item -> term.isEmpty() || item.id().toLowerCase(Locale.ROOT).contains(term)
                        || item.draft() != null && item.draft().toString().toLowerCase(Locale.ROOT).contains(term)
                        || item.published() != null && item.published().toString().toLowerCase(Locale.ROOT).contains(term))
                .toList();
        return new Page(kind, snapshot.version(), page, size, matches.size(),
                matches.stream().skip((long) page * size).limit(size).toList());
    }

    public Detail detail(String kind, String id) { return detail(kind, id, catalog.read(kind)); }

    public Detail create(String kind, CreateDraft request) {
        Snapshot snapshot = checked(kind, request.version());
        if (snapshot.records().stream().anyMatch(entry -> entry.id().equals(request.id()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Content ID already exists");
        }
        return detail(kind, request.id(), catalog.mutate(kind, request.id(), new Mutation(request.version(), "draft", request.data())));
    }

    public Detail revise(String kind, String id, SaveDraft request) {
        detail(kind, id, checked(kind, request.version()));
        return detail(kind, id, catalog.mutate(kind, id, new Mutation(request.version(), "draft", request.data())));
    }

    public Detail publish(String kind, String id, Version request) { return transition(kind, id, request, "publish"); }
    public Detail unpublish(String kind, String id, Version request) { return transition(kind, id, request, "archive"); }

    private Detail transition(String kind, String id, Version request, String action) {
        detail(kind, id, checked(kind, request.version()));
        return detail(kind, id, catalog.mutate(kind, id, new Mutation(request.version(), action, null)));
    }

    private Snapshot checked(String kind, long version) {
        Snapshot snapshot = catalog.read(kind);
        if (snapshot.version() != version) throw new ResponseStatusException(HttpStatus.CONFLICT, "Catalog changed. Reload before retrying.");
        return snapshot;
    }

    private Detail detail(String kind, String id, Snapshot snapshot) {
        Entry entry = snapshot.records().stream().filter(row -> row.id().equals(id)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Managed content not found"));
        return new Detail(kind, snapshot.version(), item(entry));
    }

    private Item item(Entry entry) {
        String status = entry.published() == null ? "DRAFT" : entry.draft() == null ? "PUBLISHED" : "PUBLISHED_WITH_DRAFT";
        return new Item(entry.id(), status, entry.draft(), entry.published());
    }
}
