package com.koreanlearning.api.features.topik.dto;

import jakarta.validation.constraints.*;
import java.util.Map;

public final class TopikAttemptRequest {
    private TopikAttemptRequest() {}
    public record Start(@NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{1,80}") String testId,
                        @NotNull @Pattern(regexp = "PRACTICE|TIMED") String mode) {}
    public record Answers(@NotNull @Size(max = 200)
                          Map<@NotNull @Min(0) @Max(199) Integer, @NotNull @Min(0) @Max(3) Integer> answers) {}
}
