package com.koreanlearning.api.features.resources.service;

import com.koreanlearning.api.features.resources.dto.*;
import com.koreanlearning.api.shared.api.CatalogPage;

public interface ResourceService {
    CatalogPage<LibraryResourceResponse> library(String keyword, int page, int size);
    CatalogPage<BookResponse> books(String keyword, int page, int size);
    CatalogPage<PodcastEpisodeResponse> podcasts(String keyword, String order, int page, int size);
}
