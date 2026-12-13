package com.koreanlearning.api.features.authentication.dto;

public record GoogleChallengeResponse(String clientId, String nonce, int expiresInSeconds) {}
