package com.koreanlearning.api.features.resources.service.impl;

import com.koreanlearning.api.features.resources.dto.*;
import com.koreanlearning.api.features.resources.repository.ResourceRepository;
import com.koreanlearning.api.features.resources.service.ResourceService;
import com.koreanlearning.api.shared.api.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ResourceServiceImpl implements ResourceService {
    private final ResourceRepository repository;
    public ResourceServiceImpl(ResourceRepository repository) { this.repository = repository; }

    @Override
    // Chuan hoa tham so tim kiem truoc khi truy van tai lieu.
    public CatalogPage<LibraryResourceResponse> library(String keyword, int page, int size) {
        CatalogQuery query = new CatalogQuery(keyword, page, size);
        return CatalogPage.from(repository.library(query), query);
    }

    @Override
    public CatalogPage<BookResponse> books(String keyword, int page, int size) {
        CatalogQuery query = new CatalogQuery(keyword, page, size);
        return CatalogPage.from(repository.books(query), query);
    }

    @Override
    public CatalogPage<PodcastEpisodeResponse> podcasts(String keyword, String order, int page, int size) {
        CatalogQuery query = new CatalogQuery(keyword, page, size);
        if (!"newest".equals(order) && !"channel".equals(order)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid podcast order");
        }
        return CatalogPage.from(repository.podcasts(query, order), query);
    }
}
