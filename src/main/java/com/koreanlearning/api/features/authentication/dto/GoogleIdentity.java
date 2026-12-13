package com.koreanlearning.api.features.authentication.dto;

/** Identity obtained only after server-side signature and claim verification. */
public record GoogleIdentity(String subject, String email, String displayName) {}
