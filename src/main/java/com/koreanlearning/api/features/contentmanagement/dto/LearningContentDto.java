package com.koreanlearning.api.features.contentmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;
import tools.jackson.databind.JsonNode;

public final class LearningContentDto {
    private LearningContentDto() {}

    public record Snapshot(long version, List<Entry> records) {}

    public record Entry(String id, JsonNode draft, JsonNode published) {}

    public record Mutation(@PositiveOrZero @NotNull Long version,
            @NotBlank @Pattern(regexp = "draft|publish|archive|delete") String action, JsonNode data) {}

    public record Session(String role, boolean authenticated, List<String> managerModules, String csrfHeader, String csrfToken) {}

    public record Submission(@NotNull @Pattern(regexp = "[0-9a-f]{64}") String revision,
            @NotNull @Size(max = 200) Map<Integer, Integer> answers) {}

    public record SectionScore(int correct, int total) {}

    public record Result(Map<String, SectionScore> scores, List<Integer> correctAnswers) {}
}
