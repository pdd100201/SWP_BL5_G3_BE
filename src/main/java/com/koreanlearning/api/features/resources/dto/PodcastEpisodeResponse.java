package com.koreanlearning.api.features.resources.dto;

import java.time.LocalDateTime;

public record PodcastEpisodeResponse(String code, String title, String description,
                                    String channel, String platform, String url,
                                    String videoId, LocalDateTime publishedAt) {}
