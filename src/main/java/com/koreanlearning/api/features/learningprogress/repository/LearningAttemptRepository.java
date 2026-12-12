package com.koreanlearning.api.features.learningprogress.repository;
import java.time.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.*;
import tools.jackson.databind.node.ObjectNode;
import com.koreanlearning.api.features.account.api.AccountAccess;
import com.koreanlearning.api.platform.persistence.JsonJdbc;

@Repository
public class LearningAttemptRepository {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    private final AccountAccess accounts;
    private final JsonJdbc queries;
    public LearningAttemptRepository(JdbcTemplate jdbc, ObjectMapper json, AccountAccess accounts, JsonJdbc queries) {
        this.jdbc = jdbc; this.json = json; this.accounts = accounts; this.queries = queries;
    }
    private List<JsonNode> documents(String owner, String type) {
        long uid = accounts.userId(owner);
        if (type.equals("recognition") || type.equals("pronunciation-session"))
            return queries.query("SELECT content_snapshot_json FROM learning_attempts WHERE user_id=? AND attempt_type=? ORDER BY started_at DESC", uid, attemptType(type));
        return List.of();
    }
    private String attemptType(String type) {
        return type.equals("recognition") ? "RECOGNITION" : "PRONUNCIATION";
    }

    public JsonNode get(String owner, String type, String code) {
        return documents(owner, type).stream().filter(n -> code.equals(n.path("id").asString())).findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    public JsonNode lock(String owner, String type, String code) {
        return queries.query("SELECT content_snapshot_json FROM learning_attempts WHERE user_id=? AND id=? AND attempt_type=? FOR UPDATE",
            accounts.userId(owner), code, attemptType(type)).stream().findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    @Transactional
    public JsonNode save(String owner, String type, String code, JsonNode data) {
        long uid = accounts.userId(owner);
        switch (type) {
            case "recognition", "pronunciation-session" -> {
                Long lessonId = data.has("lessonCode") ? jdbc.query("SELECT id FROM lessons WHERE code=? AND status='PUBLISHED' ORDER BY revision DESC LIMIT 1",
                    (r,n) -> r.getLong(1), data.path("lessonCode").asString()).stream().findFirst().orElse(null) : null;
                jdbc.update("""
                    INSERT INTO learning_attempts(id,user_id,lesson_id,attempt_type,mode,status,content_snapshot_json,result_json,completed_at)
                    VALUES(?,?,?,?,?,?,?, ?,IF(?='COMPLETED',UTC_TIMESTAMP(6),NULL))
                    ON DUPLICATE KEY UPDATE status=VALUES(status),content_snapshot_json=VALUES(content_snapshot_json),
                      result_json=VALUES(result_json),completed_at=COALESCE(completed_at,VALUES(completed_at))
                    """, code, uid, lessonId, attemptType(type), data.path("mode").asString("SELF_PRACTICE"),
                    data.path("status").asString(), json.writeValueAsString(data),
                    data.has("result") ? json.writeValueAsString(data.path("result")) : null, data.path("status").asString());
            }
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported attempt");
        }
        return data;
    }
    public void activity(String owner, String type, String id, int xp) {
        String zone = accounts.timeZone(owner);
        jdbc.update("""
            INSERT IGNORE INTO learning_events(user_id,attempt_id,event_type,xp,activity_date,timezone_snapshot)
            VALUES(?,?,?,?,?,?)
            """, accounts.userId(owner), id, type, xp, LocalDate.now(ZoneId.of(zone)).toString(), zone);
    }

}
