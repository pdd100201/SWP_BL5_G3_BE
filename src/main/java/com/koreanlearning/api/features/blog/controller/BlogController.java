package com.koreanlearning.api.features.blog.controller;

import com.koreanlearning.api.features.blog.dto.*;
import com.koreanlearning.api.features.blog.service.BlogService;
import com.koreanlearning.api.shared.api.CatalogPage;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/blog/articles")
public class BlogController {
    private final BlogService service;
    public BlogController(BlogService service) { this.service = service; }

    @GetMapping
    public CatalogPage<BlogSummaryResponse> articles(@RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "") String category,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return service.articles(q, category, page, size);
    }

    @GetMapping("/{slug}")
    public BlogArticleResponse article(@PathVariable String slug) { return service.article(slug); }
}
