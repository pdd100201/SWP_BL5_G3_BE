package com.koreanlearning.api.features.grammar.repository;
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
public class GrammarRepository {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    private final AccountAccess accounts;
    private final JsonJdbc queries;
    public GrammarRepository(JdbcTemplate jdbc, ObjectMapper json, AccountAccess accounts, JsonJdbc queries) {
        this.jdbc = jdbc; this.json = json; this.accounts = accounts; this.queries = queries;
    }
    public List<JsonNode> resources(String type) {
        return switch (type) {
            case "grammar" -> queries.query("""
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
        if (type.equals("grammar-state")) return queries.query("""
            SELECT JSON_OBJECT('status',p.learning_status) FROM item_progress p
            JOIN learning_items i ON i.id=p.item_id WHERE p.user_id=? AND i.code=? ORDER BY i.revision DESC LIMIT 1
            """, uid, code).stream().findFirst();
        return Optional.empty();
    }
    @Transactional
    public JsonNode save(String owner, String type, String code, JsonNode data) {
        long uid = accounts.userId(owner);
        switch (type) {
            case "grammar-state" -> jdbc.update("""
                INSERT INTO item_progress(user_id,item_id,learning_status)
                SELECT ?,id,? FROM learning_items WHERE code=? AND item_type='GRAMMAR' AND status='PUBLISHED'
                ORDER BY revision DESC LIMIT 1
                ON DUPLICATE KEY UPDATE learning_status=VALUES(learning_status),revision=item_progress.revision+1
                """, uid, data.path("status").asString(), code);
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return data;
    }

}
