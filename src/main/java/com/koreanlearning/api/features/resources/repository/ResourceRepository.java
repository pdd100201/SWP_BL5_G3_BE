package com.koreanlearning.api.features.resources.repository;

import com.koreanlearning.api.features.resources.dto.*;
import com.koreanlearning.api.shared.api.CatalogQuery;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ResourceRepository {
    private final JdbcTemplate jdbc;
    public ResourceRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    // Thu vien > Tim theo ten, mo ta hoac chu de: Tim tu khoa tren tieu de, mo ta va nhom tai lieu da cong bo.
    public List<LibraryResourceResponse> library(CatalogQuery query) {
        // Chi tim tren tai lieu LIBRARY da cong bo. Sap xep them theo ma de thu tu phan trang on dinh.
        return jdbc.query("""
            SELECT code,title,description,category,
              COALESCE(details_json->>'$.path','') path,COALESCE(source_url,'') url
            FROM resource_links
            WHERE resource_type='LIBRARY' AND status='PUBLISHED'
              AND CONCAT_WS(' ',title,description,category) LIKE ? ESCAPE '!'
            ORDER BY display_order,code LIMIT ? OFFSET ?
            """, (row, index) -> new LibraryResourceResponse(row.getString("code"), row.getString("title"),
                row.getString("description"), row.getString("category"),
                CatalogQuery.internalPath(row.getString("path")), CatalogQuery.webUrl(row.getString("url"))),
                query.pattern(), query.limit(), query.offset());
    }

    public List<BookResponse> books(CatalogQuery query) {
        return jdbc.query("""
            SELECT code,title,description,source_url,
              COALESCE(details_json->>'$.publisher','') publisher,
              COALESCE(details_json->>'$.seller','') seller
            FROM resource_links
            WHERE resource_type='BOOK' AND status='PUBLISHED'
              AND CONCAT_WS(' ',title,details_json->>'$.publisher',details_json->>'$.seller') LIKE ? ESCAPE '!'
            ORDER BY display_order,code LIMIT ? OFFSET ?
            """, (row, index) -> new BookResponse(row.getString("code"), row.getString("title"),
                row.getString("description"), row.getString("publisher"), row.getString("seller"),
                CatalogQuery.webUrl(row.getString("source_url"))), query.pattern(), query.limit(), query.offset());
    }

    public List<PodcastEpisodeResponse> podcasts(CatalogQuery query, String order) {
        // Chon cau sap xep tu danh sach cho phep, khong ghep truc tiep gia tri order bat ky.
        String sort = "channel".equals(order) ? "channel,title,code" : "published_at DESC,display_order,code";
        // Chi tim Podcast da cong bo tren tieu de, mo ta, ten kenh va nen tang.
        return jdbc.query("""
            SELECT code,title,description,source_url,published_at,
              COALESCE(details_json->>'$.channel','') channel,
              COALESCE(details_json->>'$.platform','') platform,
              COALESCE(details_json->>'$.videoId','') video_id
            FROM resource_links
            WHERE resource_type='PODCAST' AND status='PUBLISHED'
              AND CONCAT_WS(' ',title,description,details_json->>'$.channel',details_json->>'$.platform') LIKE ? ESCAPE '!'
            ORDER BY
            """ + sort + " LIMIT ? OFFSET ?", (row, index) -> {
                String videoId = row.getString("video_id");
                return new PodcastEpisodeResponse(row.getString("code"), row.getString("title"),
                    row.getString("description"), row.getString("channel"), row.getString("platform"),
                    CatalogQuery.webUrl(row.getString("source_url")),
                    videoId.matches("[A-Za-z0-9_-]{11}") ? videoId : "",
                    row.getObject("published_at", java.time.LocalDateTime.class));
            }, query.pattern(), query.limit(), query.offset());
    }
}
