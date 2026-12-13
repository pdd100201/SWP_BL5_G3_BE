package com.koreanlearning.api.features.blog.service.impl;

import com.koreanlearning.api.features.blog.dto.*;
import com.koreanlearning.api.features.blog.repository.BlogRepository;
import com.koreanlearning.api.features.blog.service.BlogService;
import com.koreanlearning.api.shared.api.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BlogServiceImpl implements BlogService {
    private final BlogRepository repository;
    public BlogServiceImpl(BlogRepository repository) { this.repository = repository; }

    @Override
    public CatalogPage<BlogSummaryResponse> articles(String keyword, String category, int page, int size) {
        CatalogQuery query = new CatalogQuery(keyword, page, size);
        return CatalogPage.from(repository.articles(query, CatalogQuery.text(category, 80)), query);
    }

    @Override
    public BlogArticleResponse article(String slug) {
        return repository.article(CatalogQuery.code(slug))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Article not found"));
    }
}
