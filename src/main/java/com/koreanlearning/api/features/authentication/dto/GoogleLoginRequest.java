package com.koreanlearning.api.features.authentication.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GoogleLoginRequest(@NotBlank @Size(max = 10000) String credential,
                                 @Size(max = 72) String currentPassword) {}
