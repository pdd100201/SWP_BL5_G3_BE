package com.koreanlearning.api.features.blog.dto;

import java.time.LocalDateTime;
import java.util.List;

public record BlogSummaryResponse(String slug, String title, String category, String preview,
                                  List<String> cover, String coverImage, LocalDateTime publishedAt) {}
