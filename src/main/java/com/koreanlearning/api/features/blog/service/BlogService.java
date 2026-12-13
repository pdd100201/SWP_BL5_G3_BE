package com.koreanlearning.api.features.blog.service;

import com.koreanlearning.api.features.blog.dto.*;
import com.koreanlearning.api.shared.api.CatalogPage;

public interface BlogService {
    CatalogPage<BlogSummaryResponse> articles(String keyword, String category, int page, int size);
    BlogArticleResponse article(String slug);
}
