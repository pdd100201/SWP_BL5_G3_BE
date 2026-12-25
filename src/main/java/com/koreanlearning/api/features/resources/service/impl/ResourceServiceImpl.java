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
    // Thu vien > Tim tai lieu: Chuan hoa tham so tim kiem truoc khi truy van tai lieu.
    public CatalogPage<LibraryResourceResponse> library(String keyword, int page, int size) {
        CatalogQuery query = new CatalogQuery(keyword, page, size);
        // Chuyen ket qua truy van thanh trang du lieu kem hasNext cho nut Trang sau.
        return CatalogPage.from(repository.library(query), query);
    }

    @Override
    public CatalogPage<BookResponse> books(String keyword, int page, int size) {
        CatalogQuery query = new CatalogQuery(keyword, page, size);
        return CatalogPage.from(repository.books(query), query);
    }

    @Override
    public CatalogPage<PodcastEpisodeResponse> podcasts(String keyword, String order, int page, int size) {
        // Chuan hoa va kiem tra tu khoa cung thong so phan trang truoc khi truy van.
        CatalogQuery query = new CatalogQuery(keyword, page, size);
        // Chi chap nhan hai cach sap xep duoc FE ho tro.
        if (!"newest".equals(order) && !"channel".equals(order)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid podcast order");
        }
        // Lay Podcast phu hop va dong goi thanh phan hoi co thong tin phan trang.
        return CatalogPage.from(repository.podcasts(query, order), query);
    }
}
