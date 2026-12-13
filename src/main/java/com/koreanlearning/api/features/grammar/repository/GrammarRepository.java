package com.koreanlearning.api.features.grammar.repository;

import com.koreanlearning.api.features.account.api.AccountAccess;
import com.koreanlearning.api.platform.persistence.JsonJdbc;
import com.koreanlearning.api.shared.api.CatalogQuery;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;

@Repository
public class GrammarRepository {
    private static final String TOPIC = """
        SELECT JSON_OBJECT('code',i.code,'revision',i.revision,'level',i.topik_band,
          'category',COALESCE(i.category,''),'group',COALESCE(i.category,''),
          'title',i.korean_text,'hangul',i.korean_text,'pattern',COALESCE(i.pattern_text,''),
          'explanation',COALESCE(i.explanation,''),'guidance',COALESCE(i.explanation,''),
          'romanization',COALESCE(i.romanization,''),'audioUrl',i.audio_url,
          'examples',COALESCE(i.examples_json,JSON_ARRAY()),
          'status',COALESCE(p.learning_status,'LEARNING'))
        """;
    private static final String PUBLISHED = """
        FROM learning_items i LEFT JOIN item_progress p ON p.item_id=i.id AND p.user_id=?
        WHERE i.item_type='GRAMMAR' AND i.status='PUBLISHED'
          AND i.revision=(SELECT MAX(x.revision) FROM learning_items x
            WHERE x.code=i.code AND x.item_type='GRAMMAR' AND x.status='PUBLISHED')
        """;
    private final JdbcTemplate jdbc;
    private final AccountAccess accounts;
    private final JsonJdbc queries;

    public GrammarRepository(JdbcTemplate jdbc, AccountAccess accounts, JsonJdbc queries) {
        this.jdbc = jdbc;
        this.accounts = accounts;
        this.queries = queries;
    }

    public List<JsonNode> list(String user, int level, String category, String status, CatalogQuery query) {
        return queries.query(TOPIC + PUBLISHED + """
              AND (?=0 OR i.topik_band=?) AND (?='' OR i.category=?)
              AND (?='' OR COALESCE(p.learning_status,'LEARNING')=?)
              AND CONCAT_WS(' ',i.korean_text,i.pattern_text,i.explanation,i.meaning_vi,i.meaning_en) LIKE ? ESCAPE '!'
            ORDER BY i.code LIMIT ? OFFSET ?
            """, accounts.userId(user), level, level, category, category, status, status,
                query.pattern(), query.limit(), query.offset());
    }

    public JsonNode get(String user, String code) {
        return queries.query(TOPIC + PUBLISHED + " AND i.code=?", accounts.userId(user), code)
                .stream().findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Grammar topic not found"));
    }

    public JsonNode summary(String user, int level) {
        return queries.query("""
            SELECT JSON_OBJECT('total',COUNT(*),'mastered',COALESCE(SUM(p.learning_status='MASTERED'),0),
              'due',COALESCE(SUM(p.learning_status='REVIEW'),0))
            """ + PUBLISHED + " AND (?=0 OR i.topik_band=?)", accounts.userId(user), level, level).getFirst();
    }

    public void saveState(String user, String code, String status) {
        Long itemId = jdbc.query("""
            SELECT id FROM learning_items WHERE code=? AND item_type='GRAMMAR' AND status='PUBLISHED'
            ORDER BY revision DESC LIMIT 1 FOR SHARE
            """, (row, index) -> row.getLong(1), code).stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Grammar topic not found"));
        jdbc.update("""
            INSERT INTO item_progress(user_id,item_id,learning_status) VALUES(?,?,?)
            ON DUPLICATE KEY UPDATE
              revision=item_progress.revision+IF(learning_status<>VALUES(learning_status),1,0),
              learning_status=VALUES(learning_status)
            """, accounts.userId(user), itemId, status);
    }
}

