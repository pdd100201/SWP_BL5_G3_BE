package com.koreanlearning.api.features.authentication.dto;

import java.util.List;

public record AuthSessionResponse(String role, boolean authenticated, List<String> managerModules,
        String csrfHeader, String csrfToken) {}
