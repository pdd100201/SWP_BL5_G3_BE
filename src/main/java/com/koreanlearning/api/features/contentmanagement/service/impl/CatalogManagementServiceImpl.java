package com.koreanlearning.api.features.contentmanagement.service.impl;

import com.koreanlearning.api.features.contentmanagement.dto.CatalogManagementDto.*;
import com.koreanlearning.api.features.contentmanagement.dto.LearningContentDto.*;
import com.koreanlearning.api.features.contentmanagement.service.CatalogManagementService;
import com.koreanlearning.api.features.contentmanagement.service.LearningContentService;
import com.koreanlearning.api.features.contentmanagement.repository.ExtendedContentManagementRepository;
import jakarta.transaction.Transactional;
import tools.jackson.databind.JsonNode;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CatalogManagementServiceImpl implements CatalogManagementService {
    private final LearningContentService catalog;
    private final ExtendedContentManagementRepository extended;
    private static final Set<String> EXTENDED = Set.of("grammar", "sounds", "pronunciation", "reading", "library", "books", "podcasts", "blog", "tutors");

    public CatalogManagementServiceImpl(LearningContentService catalog, ExtendedContentManagementRepository extended) {
        this.catalog = catalog;
        this.extended = extended;
    }

    public List<Summary> overview() {
        List<Summary> base = List.of("hangul", "recognition", "shadowing", "topik").stream().map(kind -> {
            Snapshot snapshot = catalog.read(kind);
            return new Summary(kind, snapshot.version(), snapshot.records().size(),
                    snapshot.records().stream().filter(entry -> entry.draft() != null).count(),
                    snapshot.records().stream().filter(entry -> entry.published() != null).count());
        }).toList();
        return java.util.stream.Stream.concat(base.stream(), EXTENDED.stream().sorted().map(kind -> {
            var state = extended.load(kind);
            return new Summary(kind, state.version(), state.items().size(), state.items().stream().filter(item -> item.draft() != null).count(), state.items().stream().filter(item -> item.published() != null).count());
        })).toList();
    }

    public Page list(String kind, String status, String query, int page, int size) {
        if (page < 0 || size < 1 || size > 100 || query.length() > 200
                || !Set.of("ALL", "DRAFT", "PUBLISHED", "PUBLISHED_WITH_DRAFT").contains(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid catalog filter or pagination");
        }
        if (EXTENDED.contains(kind)) return extendedList(kind, status, query, page, size);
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

    public Detail detail(String kind, String id) {
        if (EXTENDED.contains(kind)) return extendedDetail(kind, id);
        return detail(kind, id, catalog.read(kind));
    }

    @Transactional
    public Detail create(String kind, CreateDraft request) {
        if (EXTENDED.contains(kind)) {
            ExtendedContentValidation.validate(kind, request.id(), request.data());
            extended.lock(kind);
            var state = extended.load(kind);
            //kiem tra version va ma trung
            if (state.version() != request.version()) conflict();
            if (extended.reserved(kind, request.id()) || state.items().stream().anyMatch(item -> item.id().equals(request.id()))) throw new ResponseStatusException(HttpStatus.CONFLICT, "Content ID already exists");
            //goi repository de luu ban nhap
            extended.stage(kind, request.id(), request.data());
            //goi repository de cap nhat version
            extended.advance(kind);
            return extendedDetail(kind, request.id());
        }
        Snapshot snapshot = checked(kind, request.version());
        if (snapshot.records().stream().anyMatch(entry -> entry.id().equals(request.id()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Content ID already exists");
        }
        return detail(kind, request.id(), catalog.mutate(kind, request.id(), new Mutation(request.version(), "draft", request.data())));
    }

    @Transactional
    public Detail revise(String kind, String id, SaveDraft request) {
        if (EXTENDED.contains(kind)) {
            ExtendedContentValidation.validate(kind, id, request.data());
            extended.lock(kind);
            var state = extended.load(kind);
            if (state.version() != request.version() || state.items().stream().noneMatch(item -> item.id().equals(id))) conflict();
            extended.stage(kind, id, request.data());
            extended.advance(kind);
            return extendedDetail(kind, id);
        }
        detail(kind, id, checked(kind, request.version()));
        return detail(kind, id, catalog.mutate(kind, id, new Mutation(request.version(), "draft", request.data())));
    }

    @Transactional
    public Detail publish(String kind, String id, Version request) {
        if (EXTENDED.contains(kind)) return extendedTransition(kind, id, request, true);
        return transition(kind, id, request, "publish");
    }
    @Transactional
    public Detail unpublish(String kind, String id, Version request) {
        if (EXTENDED.contains(kind)) return extendedTransition(kind, id, request, false);
        return transition(kind, id, request, "archive");
    }

    @Transactional
    public Detail delete(String kind, String id, Version request) {
        if (!EXTENDED.contains(kind)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Delete is not supported for this catalog");
        extended.lock(kind);
        var state = extended.load(kind);
        // Delete targets an explicit immutable catalog ID. The catalog is
        // locked above, so a stale list version must not block deleting that
        // existing ID (it previously left the UI stuck in a conflict state).
        if (state.items().stream().noneMatch(item -> item.id().equals(id))) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Managed content not found");
        extended.delete(kind, id);
        extended.advance(kind);
        return new Detail(kind, state.version() + 1, null);
    }

    private Page extendedList(String kind, String status, String query, int page, int size) {
        var state = extended.load(kind);
        String term = query.strip().toLowerCase(Locale.ROOT);
        List<Item> items = state.items().stream().filter(item -> status.equals("ALL") || status.equals(item.status()) || status.equals("DRAFT") && item.draft() != null || status.equals("PUBLISHED") && item.published() != null)
                .filter(item -> term.isEmpty() || item.id().toLowerCase(Locale.ROOT).contains(term) || String.valueOf(item.draft()).toLowerCase(Locale.ROOT).contains(term) || String.valueOf(item.published()).toLowerCase(Locale.ROOT).contains(term)).toList();
        return new Page(kind, state.version(), page, size, items.size(), items.stream().skip((long) page * size).limit(size).toList());
    }

    private Detail extendedDetail(String kind, String id) {
        var state = extended.load(kind);
        return state.items().stream().filter(item -> item.id().equals(id)).findFirst().map(item -> new Detail(kind, state.version(), item))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Managed content not found"));
    }

    @Transactional
    private Detail extendedTransition(String kind, String id, Version request, boolean publish) {
        extended.lock(kind);
        var state = extended.load(kind);
        if (state.version() != request.version()) conflict();
        Item item = state.items().stream().filter(value -> value.id().equals(id)).findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Managed content not found"));
        if (publish && item.draft() == null) throw new ResponseStatusException(HttpStatus.CONFLICT, "Draft is required before publication");
        if (!publish && item.published() == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Published content not found");
        if (publish) {
            extended.publish(kind, id, item.draft());
            extended.clearDraft(kind, id);
        } else {
            // Keep the unpublished content as a draft so it remains manageable and can be republished.
            extended.stage(kind, id, item.published());
            extended.hide(kind, id);
        }
        extended.advance(kind);
        return extendedDetail(kind, id);
    }

    private static void conflict() { throw new ResponseStatusException(HttpStatus.CONFLICT, "Catalog changed. Reload before retrying."); }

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
