package com.koreanlearning.api.modules.admin.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CatalogGrants(String username, List<String> modules) {
    public record Update(@NotNull @Size(max = 3) List<@NotNull String> modules) {}
}
