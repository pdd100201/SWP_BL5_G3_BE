package com.koreanlearning.api.features.tutor.dto;

import java.util.List;

public record TutorFiltersResponse(List<String> locations, List<String> subjects) {}
