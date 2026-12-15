package com.koreanlearning.api.features.journal.repository;

import com.koreanlearning.api.features.account.api.AccountAccess;
import com.koreanlearning.api.platform.persistence.JsonJdbc;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;

@Repository
public class JournalRepository {
    private static final String SELECT_ENTRY = """
        SELECT JSON_OBJECT('id',id,'title',title,'content',content,'mood',COALESCE(mood,''),
          'koreanText',COALESCE(korean_text,''),'date',CAST(entry_date AS CHAR),
          'createdAt',DATE_FORMAT(created_at,'%Y-%m-%dT%H:%i:%s.%fZ'),
          'updatedAt',DATE_FORMAT(updated_at,'%Y-%m-%dT%H:%i:%s.%fZ'))
        FROM journal_entries
        """;
    private final JdbcTemplate jdbc;
    private final AccountAccess accounts;
    private final JsonJdbc queries;

    public JournalRepository(JdbcTemplate jdbc, AccountAccess accounts, JsonJdbc queries) {
        this.jdbc = jdbc;
        this.accounts = accounts;
        this.queries = queries;
    }

    public List<JsonNode> search(String owner, String query, String month, String mood, int page, int size) {
        return queries.query(SELECT_ENTRY + """
            WHERE user_id=? AND (INSTR(LOWER(title),LOWER(?))>0 OR INSTR(LOWER(content),LOWER(?))>0
              OR INSTR(LOWER(COALESCE(korean_text,'')),LOWER(?))>0)
              AND (?='' OR DATE_FORMAT(entry_date,'%Y-%m')=?) AND (?='' OR mood=?)
            ORDER BY entry_date DESC,updated_at DESC,id LIMIT ? OFFSET ?
            """, accounts.userId(owner), query, query, query, month, month, mood, mood, size, (long) page * size);
    }

    public long count(String owner, String query, String month, String mood) {
        return jdbc.queryForObject("""
            SELECT COUNT(*) FROM journal_entries
            WHERE user_id=? AND (INSTR(LOWER(title),LOWER(?))>0 OR INSTR(LOWER(content),LOWER(?))>0
              OR INSTR(LOWER(COALESCE(korean_text,'')),LOWER(?))>0)
              AND (?='' OR DATE_FORMAT(entry_date,'%Y-%m')=?) AND (?='' OR mood=?)
            """, Long.class, accounts.userId(owner), query, query, query, month, month, mood, mood);
    }

    public List<JsonNode> documents(String owner, String type) {
        requireJournal(type);
        return queries.query(SELECT_ENTRY + " WHERE user_id=? ORDER BY updated_at DESC,id", accounts.userId(owner));
    }

    public JsonNode get(String owner, String type, String id) {
        requireJournal(type);
        return queries.query(SELECT_ENTRY + " WHERE user_id=? AND id=?", accounts.userId(owner), id).stream()
                .findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public JsonNode save(String owner, String type, String id, JsonNode data) {
        return save(owner, type, id, data, false);
    }

    public JsonNode save(String owner, String type, String id, JsonNode data, boolean create) {
        requireJournal(type);
        long userId = accounts.userId(owner);
        if (create) {
            jdbc.update("""
                INSERT INTO journal_entries(id,user_id,title,content,mood,korean_text,entry_date,created_at,updated_at)
                VALUES(?,?,?,?,?,?,?,UTC_TIMESTAMP(6),UTC_TIMESTAMP(6))
                """, id, userId, data.path("title").asString(), data.path("content").asString(),
                data.path("mood").asString(), data.path("koreanText").asString(), data.path("date").asString());
        } else {
            int updated = jdbc.update("""
                UPDATE journal_entries SET title=?,content=?,mood=?,korean_text=?,entry_date=?,updated_at=UTC_TIMESTAMP(6)
                WHERE id=? AND user_id=?
                """, data.path("title").asString(), data.path("content").asString(),
                data.path("mood").asString(), data.path("koreanText").asString(), data.path("date").asString(), id, userId);
            if (updated == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return get(owner, type, id);
    }

    public void delete(String owner, String type, String id) {
        requireJournal(type);
        if (jdbc.update("DELETE FROM journal_entries WHERE user_id=? AND id=?", accounts.userId(owner), id) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    private void requireJournal(String type) {
        if (!"journal".equals(type)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
    }
}
