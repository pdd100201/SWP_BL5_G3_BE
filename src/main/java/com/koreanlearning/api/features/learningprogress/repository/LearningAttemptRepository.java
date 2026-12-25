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
import com.koreanlearning.api.features.learningprogress.service.XpPolicy;

@Repository
public class LearningAttemptRepository {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    private final AccountAccess accounts;
    private final JsonJdbc queries;
    public LearningAttemptRepository(JdbcTemplate jdbc, ObjectMapper json, AccountAccess accounts, JsonJdbc queries) {
        this.jdbc = jdbc; this.json = json; this.accounts = accounts; this.queries = queries;
    }
    // Anh xa ten hoat dong sang loai luot lam bai trong database. Game Box luu duoi loai REVIEW.
    private String attemptType(String type) {
        return switch (type) {
            case "recognition" -> "RECOGNITION";
            case "pronunciation-session" -> "PRONUNCIATION";
            case "topik" -> "TOPIK";
            case "reading" -> "READING";
            case "writing" -> "WRITING";
            case "grammar" -> "GRAMMAR";
            case "shadowing" -> "SHADOWING";
            case "daily-quest" -> "DAILY_QUEST";
            case "game-box" -> "REVIEW";
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported attempt");
        };
    }

    // Chi doc noi dung da luu khi chu so huu, ma va loai luot lam bai deu khop.
    public JsonNode get(String owner, String type, String code) {
        return queries.query("SELECT content_snapshot_json FROM learning_attempts WHERE user_id=? AND id=? AND attempt_type=?",
            accounts.userId(owner), code, attemptType(type)).stream().findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    // Khoa dong trong giao dich de hai yeu cau nop bai khong cung xu ly mot luot.
    public JsonNode lock(String owner, String type, String code) {
        return queries.query("SELECT content_snapshot_json FROM learning_attempts WHERE user_id=? AND id=? AND attempt_type=? FOR UPDATE",
            accounts.userId(owner), code, attemptType(type)).stream().findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    @Transactional
    // Luu anh chup du lieu cua luot hoc va ket qua neu da cham bai.
    public JsonNode save(String owner, String type, String code, JsonNode data) {
        long uid = accounts.userId(owner);
        switch (type) {
            case "recognition", "pronunciation-session", "topik", "reading", "writing", "grammar", "shadowing", "daily-quest", "game-box" -> {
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
    // Nhat ky ngay > Hoat dong trong ngay / XP hom nay: Chot XP theo ngay cua tai khoan truoc khi luu su kien cho Nhat ky.
    public int activity(String owner, String type, String id, int xp) {
        String zone = accounts.timeZone(owner);
        long userId = accounts.userId(owner);
        LocalDate activityDate = LocalDate.now(ZoneId.of(zone));
        // Game Box chi tinh diem cho ba luot co XP dau tien trong ngay.
        if ("game-box".equals(type) && xp > 0) {
            // Serialize a learner's daily cap even when different sessions finish concurrently.
            jdbc.queryForObject("SELECT id FROM users WHERE id=? FOR UPDATE", Long.class, userId);
            Integer awardedToday = jdbc.queryForObject("""
                SELECT COUNT(*) FROM learning_events
                WHERE user_id=? AND event_type='game-box' AND activity_date=? AND xp>0
                """, Integer.class, userId, activityDate);
            if (awardedToday != null && awardedToday >= 3) xp = 0;
        }
        // TOPIK chi tinh diem cho hai luot co XP dau tien trong ngay.
        if ("topik".equals(type) && xp > 0) {
            Integer awardedToday = jdbc.queryForObject("""
                SELECT COUNT(*) FROM learning_events
                WHERE user_id=? AND event_type='topik' AND activity_date=? AND xp>0
                """, Integer.class, userId, activityDate);
            if (awardedToday != null && awardedToday >= 2) xp = 0;
        }
        // Sau luot nhan dien co diem dau tien, cac luot sau chi con 30% XP truoc thuong chuoi.
        if ("recognition".equals(type) && xp > 0) {
            Integer repeatedToday = jdbc.queryForObject("""
                SELECT COUNT(*) FROM learning_events
                WHERE user_id=? AND event_type='recognition' AND activity_date=? AND xp>0
                """, Integer.class, userId, activityDate);
            if (repeatedToday != null && repeatedToday > 0) xp = (int) Math.round(xp * .3);
        }
        if (xp > 0) {
            // Dem lui tu hom qua. Chuoi dung khi gap ngay co tong duoi 20 XP hoac khong co hoat dong.
            var qualifiedDays = new java.util.HashSet<>(jdbc.query("""
                SELECT activity_date FROM learning_events
                WHERE user_id=? AND activity_date<? GROUP BY activity_date HAVING SUM(xp)>=20
                """, (row, index) -> row.getDate(1).toLocalDate(), userId, activityDate));
            int streak = 0;
            for (LocalDate cursor = activityDate.minusDays(1); qualifiedDays.contains(cursor); cursor = cursor.minusDays(1)) streak++;
            // Nhan he so chuoi roi gioi han Game Box o 150 XP moi luot.
            xp = (int) Math.round(xp * XpPolicy.streakMultiplier(streak));
            if ("game-box".equals(type)) xp = Math.min(xp, 150);
        }
        // Nhat ky cong cot xp theo user_id va activity_date. Neu khong chen duoc dong moi thi tra 0.
        int inserted = jdbc.update("""
            INSERT IGNORE INTO learning_events(user_id,attempt_id,event_type,xp,activity_date,timezone_snapshot)
            VALUES(?,?,?,?,?,?)
            """, userId, id, type, xp, activityDate.toString(), zone);
        return inserted == 0 ? 0 : xp;
    }

    // Cap nhat tien do bai hoc tu luot lam bai cua chinh hoc vien.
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
