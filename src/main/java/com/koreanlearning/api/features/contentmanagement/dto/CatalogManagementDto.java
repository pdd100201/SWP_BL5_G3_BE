package com.koreanlearning.api.features.contentmanagement.dto;

import jakarta.validation.constraints.*;
import java.util.List;
import tools.jackson.databind.JsonNode;

public final class CatalogManagementDto {
    private CatalogManagementDto() {}

    public record Summary(String kind, long version, int total, long drafts, long published) {}
    public record Item(String id, String status, JsonNode draft, JsonNode published) {}
    public record Page(String kind, long version, int page, int size, int total, List<Item> items) {}
    public record Detail(String kind, long version, Item item) {}
    public record CreateDraft(@NotNull @PositiveOrZero Long version,
            @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{1,80}") String id, @NotNull JsonNode data) {}
    public record SaveDraft(@NotNull @PositiveOrZero Long version, @NotNull JsonNode data) {}
    public record Version(@NotNull @PositiveOrZero Long version) {}
}
