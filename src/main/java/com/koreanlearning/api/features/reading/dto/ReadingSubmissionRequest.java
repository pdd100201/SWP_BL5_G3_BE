package com.koreanlearning.api.features.reading.dto;

import jakarta.validation.constraints.*;
import java.util.Map;

public record ReadingSubmissionRequest(@Positive int revision,
        @NotNull @Size(max = 200) Map<@NotBlank @Pattern(regexp = "[0-9]{1,20}") String,
        @NotBlank @Pattern(regexp = "[0-9]{1,20}") String> answers,
        @Pattern(regexp = "[0-9a-f]{64}") String contentVersion) {
    public ReadingSubmissionRequest(int revision, Map<String, String> answers) {
        this(revision, answers, null);
    }
}
