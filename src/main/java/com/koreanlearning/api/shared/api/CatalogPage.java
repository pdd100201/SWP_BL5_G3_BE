package com.koreanlearning.api.shared.api;

import java.util.List;

public record CatalogPage<T>(List<T> items, int page, int size, boolean hasNext) {
    public static <T> CatalogPage<T> from(List<T> rows, CatalogQuery query) {
        // Cat dong du va dua ra co hasNext de FE bat nut sang trang tiep theo.
        return new CatalogPage<>(List.copyOf(rows.subList(0, Math.min(rows.size(), query.size()))),
                query.page(), query.size(), rows.size() > query.size());
    }
}
