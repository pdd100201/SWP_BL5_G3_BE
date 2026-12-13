package com.koreanlearning.api.features.resources.dto;

public record LibraryResourceResponse(String code, String title, String description,
                                      String category, String path, String url) {}
