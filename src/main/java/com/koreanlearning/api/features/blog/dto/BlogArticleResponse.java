package com.koreanlearning.api.features.blog.dto;

import java.time.LocalDateTime;
import java.util.List;

public record BlogArticleResponse(String slug, String title, String category, String preview,
                                 List<String> cover, String coverImage, List<Section> sections, Activity activity,
                                 LocalDateTime publishedAt) {
    public record Section(String title, String text) {}
    public record Activity(String path, String label) {}
}
