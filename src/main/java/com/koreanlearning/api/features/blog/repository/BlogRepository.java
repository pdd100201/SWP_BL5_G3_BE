package com.koreanlearning.api.features.blog.repository;

import com.koreanlearning.api.features.blog.dto.*;
import com.koreanlearning.api.shared.api.CatalogQuery;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.JsonNode;

@Repository
public class BlogRepository {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    public BlogRepository(JdbcTemplate jdbc, ObjectMapper json) { this.jdbc = jdbc; this.json = json; }

    public List<BlogSummaryResponse> articles(CatalogQuery query, String category) {
        return jdbc.query("""
            SELECT slug,title,category,preview,cover_json,cover_image_url,published_at
            FROM blog_articles WHERE status='PUBLISHED'
              AND CONCAT_WS(' ',title,category,preview) LIKE ? ESCAPE '!'
              AND (?='' OR category=?)
            ORDER BY published_at DESC,slug LIMIT ? OFFSET ?
            """, (row, index) -> new BlogSummaryResponse(row.getString("slug"), row.getString("title"),
                row.getString("category"), row.getString("preview"),
                cover(row.getString("cover_json")), image(row.getString("cover_image_url"), row.getString("cover_json")),
                row.getObject("published_at", LocalDateTime.class)),
                query.pattern(), category, category, query.limit(), query.offset());
    }

    public Optional<BlogArticleResponse> article(String slug) {
        return jdbc.query("""
            SELECT slug,title,category,preview,cover_json,cover_image_url,sections_json,activity_path,activity_label,published_at
            FROM blog_articles WHERE slug=? AND status='PUBLISHED'
            """, (row, index) -> {
                String path = CatalogQuery.internalPath(row.getString("activity_path"));
                BlogArticleResponse.Activity activity = path.isEmpty() ? null
                    : new BlogArticleResponse.Activity(path, row.getString("activity_label"));
                return new BlogArticleResponse(row.getString("slug"), row.getString("title"),
                    row.getString("category"), row.getString("preview"),
                    cover(row.getString("cover_json")), image(row.getString("cover_image_url"), row.getString("cover_json")),
                    List.of(json.readValue(row.getString("sections_json"), BlogArticleResponse.Section[].class)),
                    activity, row.getObject("published_at", LocalDateTime.class));
            }, slug).stream().findFirst();
    }

    private List<String> cover(String value) {
        JsonNode node = json.readTree(value);
        JsonNode decorations = node.isObject() ? node.path("decorations") : node;
        return decorations.isArray() ? Arrays.asList(json.convertValue(decorations, String[].class)) : List.of();
    }

    private String image(String imageUrl, String value) {
        if (imageUrl != null && !imageUrl.isBlank()) return imageUrl;
        JsonNode node = json.readTree(value);
        return node.isObject() ? node.path("imageUrl").asString("") : "";
    }
}
