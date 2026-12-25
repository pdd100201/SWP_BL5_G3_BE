package com.koreanlearning.api.features.communityshadowing.repository;

import com.koreanlearning.api.features.account.api.AccountAccess;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

@Repository
public class CommunityShadowingRepository {
    private final JdbcTemplate jdbc;
    private final AccountAccess accounts;
    private final ObjectMapper json;

    public CommunityShadowingRepository(JdbcTemplate jdbc, AccountAccess accounts, ObjectMapper json) {
        this.jdbc = jdbc;
        this.accounts = accounts;
        this.json = json;
    }

    public List<JsonNode> published() { return rows("s.status=?", "PUBLISHED"); }
    // Loc theo nguoi gui cho tab video cua ban.
    public List<JsonNode> mine(String email) { return rows("s.owner_id=?", accounts.userId(email)); }
    public List<JsonNode> pending() { return rows("s.status=?", "PENDING_REVIEW"); }
    public List<JsonNode> management() { return rows("1=?", 1); }

    public JsonNode create(String email, JsonNode input) {
        jdbc.update("INSERT INTO community_shadowing_submissions(owner_id,title,video_url,cues_json) VALUES(?,?,?,?)",
            accounts.userId(email), input.path("title").asString().trim(), input.path("videoUrl").asString().trim(),
            json.writeValueAsString(input.path("cues")));
        return mine(email).getFirst();
    }

    // Cap nhat ket qua duyet cua video duoc chon.
    public void review(long id, String email, String status, String note) {
        int changed = jdbc.update("UPDATE community_shadowing_submissions SET status=?,review_note=?,reviewed_by=?,reviewed_at=UTC_TIMESTAMP(6) WHERE id=? AND status='PENDING_REVIEW'",
            status, note == null ? "" : note.trim(), accounts.userId(email), id);
        if (changed == 0) throw new ResponseStatusException(HttpStatus.CONFLICT, "Submission is no longer pending");
    }

    public void setStatus(long id, String email, String from, String to) {
        int changed = jdbc.update("UPDATE community_shadowing_submissions SET status=?,review_note='',reviewed_by=?,reviewed_at=UTC_TIMESTAMP(6) WHERE id=? AND status=?",
            to, accounts.userId(email), id, from);
        if (changed == 0) throw new ResponseStatusException(HttpStatus.CONFLICT, "Submission status changed or not found");
    }

    public void publish(long id, String email) {
        int changed = jdbc.update("UPDATE community_shadowing_submissions SET status='PUBLISHED',review_note='',reviewed_by=?,reviewed_at=UTC_TIMESTAMP(6) WHERE id=? AND status IN ('HIDDEN','REJECTED')",
            accounts.userId(email), id);
        if (changed == 0) throw new ResponseStatusException(HttpStatus.CONFLICT, "Submission status changed or not found");
    }

    public void delete(long id) {
        jdbc.update("DELETE FROM community_shadowing_submissions WHERE id=?", id);
    }

    public void requirePublished(long id) {
        Integer found = jdbc.queryForObject("SELECT COUNT(*) FROM community_shadowing_submissions WHERE id=? AND status='PUBLISHED'", Integer.class, id);
        if (found == null || found == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Published community video not found");
    }

    private List<JsonNode> rows(String condition, Object parameter) {
        return jdbc.query("""
            SELECT s.id,s.title,s.video_url,s.cues_json,s.status,s.review_note,
                   COALESCE(u.display_name,u.email) author
            FROM community_shadowing_submissions s JOIN users u ON u.id=s.owner_id
            WHERE
            """ + condition + " ORDER BY s.created_at DESC,s.id DESC", (row, index) -> {
                ObjectNode result = json.createObjectNode()
                    .put("id", row.getLong("id"))
                    .put("title", row.getString("title"))
                    .put("videoUrl", row.getString("video_url"))
                    .put("status", row.getString("status"))
                    .put("reviewNote", row.getString("review_note"))
                    .put("author", row.getString("author"));
                result.set("cues", json.readTree(row.getString("cues_json")));
                return result;
            }, parameter);
    }
}
