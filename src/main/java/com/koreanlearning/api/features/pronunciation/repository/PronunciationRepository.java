package com.koreanlearning.api.features.pronunciation.repository;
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
import com.koreanlearning.api.features.studycollection.api.StudyCollectionAccess;

@Repository
public class PronunciationRepository {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    private final AccountAccess accounts;
    private final JsonJdbc queries;
    private final StudyCollectionAccess collections;
    @org.springframework.beans.factory.annotation.Autowired
    public PronunciationRepository(JdbcTemplate jdbc, ObjectMapper json, AccountAccess accounts, JsonJdbc queries, StudyCollectionAccess collections) {
        this.jdbc=jdbc; this.json=json; this.accounts=accounts; this.queries=queries; this.collections=collections;
    }
    public List<JsonNode> resources(String type) {
        if (type.equals("pronunciation-stage")) return collections.resources(type);
        if (type.equals("pronunciation-lesson")) {
            List<JsonNode> result = collections.resources(type);
        if (type.equals("pronunciation-lesson")) for (JsonNode lesson : result) {
            var sounds = queries.query("""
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
        return switch (type) {
            case "pronunciation-sound" -> queries.query("""
                SELECT JSON_OBJECT('code',i.code,'level',i.topik_band,'category',COALESCE(i.category,''),
                  'group',COALESCE(i.category,''),'title',i.korean_text,'hangul',i.korean_text,
                  'pattern',COALESCE(i.pattern_text,''),'explanation',COALESCE(i.explanation,''),
                  'guidance',COALESCE(i.explanation,''),'romanization',COALESCE(i.romanization,''),
                  'audioUrl',i.audio_url,'examples',COALESCE(i.examples_json,JSON_ARRAY()))
                FROM learning_items i WHERE i.item_type=? AND i.status='PUBLISHED'
                  AND i.revision=(SELECT MAX(x.revision) FROM learning_items x
                    WHERE x.code=i.code AND x.status='PUBLISHED') ORDER BY i.code
                """, type.equals("grammar") ? "GRAMMAR" : "SOUND");
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        };
    }
    public JsonNode resource(String type, String code) {
        return resources(type).stream().filter(n -> code.equals(n.path("code").asString())).findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public Optional<JsonNode> find(String owner, String type, String code) {
        long uid = accounts.userId(owner);
        if (type.equals("pronunciation-complete")) return queries.query("""
            SELECT JSON_OBJECT('completed',TRUE) FROM lesson_progress p JOIN lessons l ON l.id=p.lesson_id
            WHERE p.user_id=? AND l.code=? AND p.status='COMPLETED' LIMIT 1
            """, uid, code).stream().findFirst();
        return Optional.empty();
    }
    @Transactional
    public JsonNode save(String owner, String type, String code, JsonNode data) {
        long uid = accounts.userId(owner);
        switch (type) {
            case "pronunciation-complete" -> jdbc.update("""
                INSERT INTO lesson_progress(user_id,lesson_id,status,completed_at)
                SELECT ?,id,'COMPLETED',UTC_TIMESTAMP(6) FROM lessons WHERE code=? AND status='PUBLISHED'
                ORDER BY revision DESC LIMIT 1
                ON DUPLICATE KEY UPDATE status='COMPLETED',completed_at=COALESCE(completed_at,UTC_TIMESTAMP(6))
                """, uid, code);
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return data;
    }

}
