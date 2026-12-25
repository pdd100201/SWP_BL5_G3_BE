package com.koreanlearning.api.features.resources.controller;

import com.koreanlearning.api.features.resources.dto.*;
import com.koreanlearning.api.features.resources.service.ResourceService;
import com.koreanlearning.api.shared.api.CatalogPage;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/resources")
public class ResourceController {
    private final ResourceService service;
    public ResourceController(ResourceService service) { this.service = service; }

    // Nhan tu khoa va trang can xem cua Thu vien.
    @GetMapping("/library")
    // Thu vien > Tim theo ten, mo ta hoac chu de: nhan q, page va size tu trang hoc vien.
    public CatalogPage<LibraryResourceResponse> library(@RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        // Chuyen tu khoa va chi so trang tu thanh tim kiem Thu vien xuong dich vu.
        return service.library(q, page, size);
    }

    @GetMapping("/books")
    public CatalogPage<BookResponse> books(@RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return service.books(q, page, size);
    }

    // Nhan tu khoa, thu tu va thong so trang tu FE de tra danh sach Podcast cong khai.
    @GetMapping("/podcasts")
    public CatalogPage<PodcastEpisodeResponse> podcasts(@RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "newest") String order,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return service.podcasts(q, order, page, size);
    }
}
