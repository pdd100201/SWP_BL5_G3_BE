package com.koreanlearning.api.features.administration.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record ModuleGrants(String username, List<String> modules) {
    public record Update(@NotNull @Size(max = 3) List<@NotNull String> modules) {}
}
