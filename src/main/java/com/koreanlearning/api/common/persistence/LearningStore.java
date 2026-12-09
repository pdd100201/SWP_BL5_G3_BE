package com.koreanlearning.api.common.persistence;

import java.time.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.*;
import tools.jackson.databind.node.ObjectNode;

/** Adapts learner features to the relational korean_learning_v2 schema. */
@Repository
public class LearningStore {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    public LearningStore(JdbcTemplate jdbc, ObjectMapper json) { this.jdbc = jdbc; this.json = json; }

    public long userId(String email) {
        return jdbc.query("SELECT id FROM users WHERE email=?", (r, n) -> r.getLong(1), email)
            .stream().findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
    private JsonNode node(String raw) { return raw == null ? json.createObjectNode() : json.readTree(raw); }
    private List<JsonNode> query(String sql, Object... args) {
        return jdbc.query(sql, (r, n) -> node(r.getString(1)), args);
    }
    public List<JsonNode> resources(String type) {
        return switch (type) {
            case "grammar", "pronunciation-sound" -> query("""
                SELECT JSON_OBJECT('code',i.code,'level',i.topik_band,'category',COALESCE(i.category,''),
                  'group',COALESCE(i.category,''),'title',i.korean_text,'hangul',i.korean_text,
                  'pattern',COALESCE(i.pattern_text,''),'explanation',COALESCE(i.explanation,''),
                  'guidance',COALESCE(i.explanation,''),'romanization',COALESCE(i.romanization,''),
                  'audioUrl',i.audio_url,'examples',COALESCE(i.examples_json,JSON_ARRAY()))
                FROM learning_items i WHERE i.item_type=? AND i.status='PUBLISHED'
                  AND i.revision=(SELECT MAX(x.revision) FROM learning_items x
                    WHERE x.code=i.code AND x.status='PUBLISHED') ORDER BY i.code
                """, type.equals("grammar") ? "GRAMMAR" : "SOUND");
            case "recognition-question" -> recognitionQuestions();
            case "pronunciation-stage", "study-collection", "journey-stage" -> query("""
                SELECT JSON_OBJECT('code',code,'title',title,'description',COALESCE(description,''),
                  'section',CASE module_code WHEN 'pronunciation' THEN 'PRONUNCIATION'
                    WHEN 'topik' THEN 'TOPIK' WHEN 'reading' THEN 'READING' ELSE 'TEXTBOOK' END,
                  'level',topik_band,'order',display_order)
                FROM learning_collections WHERE status='PUBLISHED'
                """ + (type.equals("pronunciation-stage") ? " AND module_code='pronunciation'" : "")
                  + " ORDER BY display_order,id");
            case "pronunciation-lesson", "study-lesson" -> lessons(type);
            case "postcard", "sticker", "achievement-badge" -> query("""
                SELECT JSON_OBJECT('code',code,'title',title,'description',COALESCE(description,''),
                  'requirement',COALESCE(description,''),'imageUrl',COALESCE(image_url,''),
                  'iconUrl',COALESCE(image_url,''),'target',COALESCE(JSON_EXTRACT(condition_json,'$.target'),1),
                  'metric',COALESCE(JSON_UNQUOTE(JSON_EXTRACT(condition_json,'$.metric')),'xp'))
                FROM rewards WHERE enabled=TRUE AND reward_type=? ORDER BY display_order,id
                """, type.equals("postcard") ? "POSTCARD" : type.equals("sticker") ? "STICKER" : "BADGE");
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown resource type");
        };
    }
    private List<JsonNode> lessons(String type) {
        List<JsonNode> result = query("""
            SELECT JSON_OBJECT('code',l.code,'title',l.title,'collectionCode',c.code,'stageCode',c.code,
              'sourceModule',c.module_code,'sourceCode',l.code,
              'prerequisiteLessonCode',COALESCE(p.code,''),
              'wordCount',(SELECT COUNT(*) FROM lesson_items li WHERE li.lesson_id=l.id),
              'learnedCount',0)
            FROM lessons l JOIN learning_collections c ON c.id=l.collection_id
            LEFT JOIN lessons p ON p.id=l.prerequisite_lesson_id
            WHERE l.status='PUBLISHED' AND c.status='PUBLISHED'
              AND l.revision=(SELECT MAX(x.revision) FROM lessons x WHERE x.code=l.code AND x.status='PUBLISHED')
            """ + (type.equals("pronunciation-lesson") ? " AND l.lesson_type='PRONUNCIATION'" : "")
              + " ORDER BY l.display_order,l.id");
        if (type.equals("pronunciation-lesson")) for (JsonNode lesson : result) {
            var sounds = query("""
                SELECT JSON_OBJECT('code',i.code,'group',COALESCE(i.category,''),'hangul',i.korean_text,
                  'romanization',COALESCE(i.romanization,''),'audioUrl',COALESCE(i.audio_url,''),
                  'guidance',COALESCE(i.explanation,''))
                FROM lesson_items li JOIN learning_items i ON i.id=li.item_id
                JOIN lessons l ON l.id=li.lesson_id
                WHERE l.code=? AND l.status='PUBLISHED' AND i.status='PUBLISHED'
                ORDER BY li.display_order
                """, lesson.path("code").asString());
            ((ObjectNode) lesson).set("sounds", json.valueToTree(sounds));
        }
        return result;
    }
    private List<JsonNode> recognitionQuestions() {
        var questions = query("""
            SELECT JSON_OBJECT('code',q.code,'id',CAST(q.id AS CHAR),'prompt',q.prompt,
              'audioUrl',q.audio_url,'mode',IF(q.question_type='LISTENING_CHOICE','LISTENING','MEANING'),
              'explanation',COALESCE(q.explanation,''))
            FROM questions q WHERE q.status='PUBLISHED'
              AND q.question_type IN ('MEANING_CHOICE','LISTENING_CHOICE')
              AND q.revision=(SELECT MAX(x.revision) FROM questions x WHERE x.code=q.code AND x.status='PUBLISHED')
            ORDER BY q.id
            """);
        var valid = new ArrayList<JsonNode>();
        for (JsonNode q : questions) {
            var options = query("SELECT JSON_OBJECT('id',CAST(id AS CHAR),'text',option_text,'correct',is_correct) FROM question_options WHERE question_id=? ORDER BY display_order", q.path("id").asString());
            if (options.size() < 2 || options.stream().filter(o -> o.path("correct").asInt() == 1).count() != 1) continue;
            var choices = json.createArrayNode();
            for (JsonNode o : options) {
                if (o.path("correct").asInt() == 1) ((ObjectNode) q).put("correctChoiceId", o.path("id").asString());
                ((ObjectNode) o).remove("correct"); choices.add(o);
            }
            ((ObjectNode) q).set("choices", choices); valid.add(q);
        }
        return valid;
    }
    public JsonNode resource(String type, String code) {
        return resources(type).stream().filter(n -> code.equals(n.path("code").asString())).findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    public List<JsonNode> documents(String owner, String type) {
        long uid = userId(owner);
        if (type.equals("journal")) return query("""
            SELECT JSON_OBJECT('id',id,'title',title,'content',content,'date',CAST(entry_date AS CHAR),
              'updatedAt',DATE_FORMAT(updated_at,'%Y-%m-%dT%H:%i:%s.%fZ'))
            FROM journal_entries WHERE user_id=? ORDER BY updated_at DESC,id
            """, uid);
        if (type.equals("recognition") || type.equals("pronunciation-session"))
            return query("SELECT content_snapshot_json FROM learning_attempts WHERE user_id=? AND attempt_type=? ORDER BY started_at DESC", uid, attemptType(type));
        return List.of();
    }
    private String attemptType(String type) {
        return type.equals("recognition") ? "RECOGNITION" : "PRONUNCIATION";
    }
    public Optional<JsonNode> find(String owner, String type, String code) {
        long uid = userId(owner);
        if (type.equals("preferences")) return query("SELECT JSON_OBJECT('timeZone',timezone_name) FROM users WHERE id=?", uid).stream().findFirst();
        if (type.equals("grammar-state")) return query("""
            SELECT JSON_OBJECT('status',p.learning_status) FROM item_progress p
            JOIN learning_items i ON i.id=p.item_id WHERE p.user_id=? AND i.code=? ORDER BY i.revision DESC LIMIT 1
            """, uid, code).stream().findFirst();
        if (type.equals("pronunciation-complete")) return query("""
            SELECT JSON_OBJECT('completed',TRUE) FROM lesson_progress p JOIN lessons l ON l.id=p.lesson_id
            WHERE p.user_id=? AND l.code=? AND p.status='COMPLETED' LIMIT 1
            """, uid, code).stream().findFirst();
        if (Set.of("earned-badge", "postcard", "sticker").contains(type)) return query("""
            SELECT JSON_OBJECT('unlocked',TRUE) FROM user_rewards u JOIN rewards r ON r.id=u.reward_id
            WHERE u.user_id=? AND r.code=?
            """, uid, code).stream().findFirst();
        return documents(owner, type).stream().filter(n -> code.equals(n.path("id").asString())).findFirst();
    }
    public JsonNode get(String owner, String type, String code) {
        return find(owner, type, code).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    public JsonNode lock(String owner, String type, String code) {
        return query("SELECT content_snapshot_json FROM learning_attempts WHERE user_id=? AND id=? AND attempt_type=? FOR UPDATE",
            userId(owner), code, attemptType(type)).stream().findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    @Transactional
    public JsonNode save(String owner, String type, String code, JsonNode data) {
        long uid = userId(owner);
        switch (type) {
            case "journal" -> jdbc.update("""
                INSERT INTO journal_entries(id,user_id,title,content,entry_date) VALUES(?,?,?,?,?)
                ON DUPLICATE KEY UPDATE title=VALUES(title),content=VALUES(content),entry_date=VALUES(entry_date)
                """, code, uid, data.path("title").asString(), data.path("content").asString(), data.path("date").asString());
            case "grammar-state" -> jdbc.update("""
                INSERT INTO item_progress(user_id,item_id,learning_status)
                SELECT ?,id,? FROM learning_items WHERE code=? AND item_type='GRAMMAR' AND status='PUBLISHED'
                ORDER BY revision DESC LIMIT 1
                ON DUPLICATE KEY UPDATE learning_status=VALUES(learning_status),revision=item_progress.revision+1
                """, uid, data.path("status").asString(), code);
            case "pronunciation-complete" -> jdbc.update("""
                INSERT INTO lesson_progress(user_id,lesson_id,status,completed_at)
                SELECT ?,id,'COMPLETED',UTC_TIMESTAMP(6) FROM lessons WHERE code=? AND status='PUBLISHED'
                ORDER BY revision DESC LIMIT 1
                ON DUPLICATE KEY UPDATE status='COMPLETED',completed_at=COALESCE(completed_at,UTC_TIMESTAMP(6))
                """, uid, code);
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
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported document");
        }
        return data;
    }
    public void activity(String owner, String type, String id, int xp) {
        String zone = jdbc.queryForObject("SELECT timezone_name FROM users WHERE id=?", String.class, userId(owner));
        jdbc.update("""
            INSERT IGNORE INTO learning_events(user_id,attempt_id,event_type,xp,activity_date,timezone_snapshot)
            VALUES(?,?,?,?,?,?)
            """, userId(owner), id, type, xp, LocalDate.now(ZoneId.of(zone)).toString(), zone);
    }
    public void delete(String owner, String type, String code) {
        if (!type.equals("journal")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        if (jdbc.update("DELETE FROM journal_entries WHERE user_id=? AND id=?", userId(owner), code) == 0)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
