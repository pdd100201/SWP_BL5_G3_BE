package com.koreanlearning.api.features.tutor.dto;

import java.util.List;

public record TutorResponse(String id, String name, String initials, String credential,
                            String phone,
                            List<String> locations, List<String> subjects,
                            String lesson, String description, String format) {}
