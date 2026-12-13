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
    private String attemptType(String type) {
        return switch (type) {
            case "recognition" -> "RECOGNITION";
            case "pronunciation-session" -> "PRONUNCIATION";
            case "topik" -> "TOPIK";
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported attempt");
        };
    }

    public JsonNode get(String owner, String type, String code) {
        return queries.query("SELECT content_snapshot_json FROM learning_attempts WHERE user_id=? AND id=? AND attempt_type=?",
            accounts.userId(owner), code, attemptType(type)).stream().findFirst()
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
            case "recognition", "pronunciation-session", "topik" -> {
                String snapshot = json.writeValueAsString(data);
                String result = data.has("result") ? json.writeValueAsString(data.path("result")) : null;
                String status = data.path("status").asString();
                int updated = jdbc.update("""
                    UPDATE learning_attempts SET status=?,content_snapshot_json=?,result_json=?,
                      completed_at=COALESCE(completed_at,IF(?='COMPLETED',UTC_TIMESTAMP(6),NULL))
                    WHERE id=? AND user_id=? AND attempt_type=?
                    """, status, snapshot, result, status, code, uid, attemptType(type));
                if (updated > 0) return data;
                Long lessonId = data.has("lessonCode") ? jdbc.query("SELECT id FROM lessons WHERE code=? AND status='PUBLISHED' ORDER BY revision DESC LIMIT 1",
                    (r,n) -> r.getLong(1), data.path("lessonCode").asString()).stream().findFirst().orElse(null) : null;
                jdbc.update("""
                    INSERT INTO learning_attempts(id,user_id,lesson_id,attempt_type,mode,status,content_snapshot_json,result_json,completed_at,deadline_at,started_at)
                    VALUES(?,?,?,?,?,?,?, ?,IF(?='COMPLETED',UTC_TIMESTAMP(6),NULL),?,COALESCE(?,UTC_TIMESTAMP(6)))
                    """, code, uid, lessonId, attemptType(type), data.path("mode").asString("SELF_PRACTICE"),
                    data.path("status").asString(), json.writeValueAsString(data),
                    data.has("result") ? json.writeValueAsString(data.path("result")) : null, data.path("status").asString(),
                    data.hasNonNull("deadlineAt") ? LocalDateTime.ofInstant(Instant.parse(data.path("deadlineAt").asString()), ZoneOffset.UTC) : null,
                    data.hasNonNull("startedAt") ? LocalDateTime.ofInstant(Instant.parse(data.path("startedAt").asString()), ZoneOffset.UTC) : null);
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

    public void completeLesson(String owner, String type, String id) {
        jdbc.update("""
            INSERT INTO lesson_progress(user_id,lesson_id,status,last_attempt_id,completed_at)
            SELECT user_id,lesson_id,'COMPLETED',id,UTC_TIMESTAMP(6) FROM learning_attempts
            WHERE id=? AND user_id=? AND attempt_type=? AND status='COMPLETED' AND lesson_id IS NOT NULL
            ON DUPLICATE KEY UPDATE status='COMPLETED',last_attempt_id=VALUES(last_attempt_id),
              completed_at=COALESCE(lesson_progress.completed_at,VALUES(completed_at))
            """, id, accounts.userId(owner), attemptType(type));
    }

}
