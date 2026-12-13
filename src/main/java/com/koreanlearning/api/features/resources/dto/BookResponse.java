package com.koreanlearning.api.features.resources.dto;

public record BookResponse(String code, String title, String description,
                           String publisher, String seller, String url) {}
