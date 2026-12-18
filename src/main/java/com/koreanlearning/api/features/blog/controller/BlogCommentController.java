package com.koreanlearning.api.features.blog.controller;

import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/v1/blog/articles/{slug}/comments")
public class BlogCommentController {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;

    public BlogCommentController(JdbcTemplate jdbc, ObjectMapper json) { this.jdbc = jdbc; this.json = json; }

    @GetMapping
    public List<JsonNode> list(@PathVariable String slug, Authentication user) {
        boolean learner = hasRole(user, "ROLE_LEARNER");
        return jdbc.query("""
            SELECT c.id,c.content,c.author_email,c.created_at,COALESCE(a.display_name,c.author_email) AS author_name,
              COUNT(l.comment_id) AS like_count,
              SUM(CASE WHEN l.learner_email=? THEN 1 ELSE 0 END) AS liked
            FROM blog_comments c LEFT JOIN learner_account a ON a.email=c.author_email
              LEFT JOIN blog_comment_likes l ON l.comment_id=c.id
            WHERE c.slug=? GROUP BY c.id,c.content,c.author_email,c.created_at,a.display_name ORDER BY c.created_at DESC,c.id DESC
            """, (row, i) -> json.createObjectNode().put("id", row.getLong("id"))
                .put("content", row.getString("content")).put("authorName", row.getString("author_name"))
                .put("createdAt", row.getTimestamp("created_at").toInstant().toString())
                .put("likeCount", row.getLong("like_count")).put("liked", learner && row.getLong("liked") > 0),
            learner ? user.getName() : "", slug);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JsonNode create(@PathVariable String slug, Authentication user, @RequestBody JsonNode input) {
        require(user, "ROLE_LEARNER");
        String content = input.path("content").asString("").trim();
        if (content.isEmpty() || content.length() > 1000) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nội dung bình luận từ 1 đến 1000 ký tự");
        if (jdbc.queryForObject("SELECT COUNT(*) FROM blog_articles WHERE slug=? AND status='PUBLISHED'", Integer.class, slug) == 0)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy bài viết");
        jdbc.update("INSERT INTO blog_comments(slug,author_email,content) VALUES(?,?,?)", slug, user.getName(), content);
        return list(slug, user).stream().findFirst().orElseThrow();
    }

    @PostMapping("/{commentId}/like")
    public List<JsonNode> like(@PathVariable String slug, @PathVariable long commentId, Authentication user) {
        require(user, "ROLE_LEARNER");
        ensureComment(slug, commentId);
        jdbc.update("INSERT IGNORE INTO blog_comment_likes(comment_id,learner_email) VALUES(?,?)", commentId, user.getName());
        return list(slug, user);
    }

    @DeleteMapping("/{commentId}/like")
    public List<JsonNode> unlike(@PathVariable String slug, @PathVariable long commentId, Authentication user) {
        require(user, "ROLE_LEARNER");
        jdbc.update("DELETE FROM blog_comment_likes WHERE comment_id=? AND learner_email=?", commentId, user.getName());
        return list(slug, user);
    }

    @DeleteMapping("/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String slug, @PathVariable long commentId, Authentication user) {
        requireManager(user);
        ensureComment(slug, commentId);
        jdbc.update("DELETE FROM blog_comments WHERE id=? AND slug=?", commentId, slug);
    }

    private void ensureComment(String slug, long id) {
        if (jdbc.queryForObject("SELECT COUNT(*) FROM blog_comments WHERE id=? AND slug=?", Integer.class, id, slug) == 0)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy bình luận");
    }
    private static boolean hasRole(Authentication user, String role) { return user != null && user.isAuthenticated() && user.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals(role)); }
    private static void require(Authentication user, String role) { if (!hasRole(user, role)) throw new ResponseStatusException(HttpStatus.FORBIDDEN); }
    private static void requireManager(Authentication user) { if (!hasRole(user, "ROLE_MANAGER") && !hasRole(user, "ROLE_ADMIN")) throw new ResponseStatusException(HttpStatus.FORBIDDEN); }
}
