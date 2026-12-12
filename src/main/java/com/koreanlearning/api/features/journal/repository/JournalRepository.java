package com.koreanlearning.api.features.journal.repository;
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
public class JournalRepository {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    private final AccountAccess accounts;
    private final JsonJdbc queries;
    public JournalRepository(JdbcTemplate jdbc, ObjectMapper json, AccountAccess accounts, JsonJdbc queries) {
        this.jdbc = jdbc; this.json = json; this.accounts = accounts; this.queries = queries;
    }
    public List<JsonNode> documents(String owner, String type) {
        long uid = accounts.userId(owner);
        if (type.equals("journal")) return queries.query("""
            SELECT JSON_OBJECT('id',id,'title',title,'content',content,'date',CAST(entry_date AS CHAR),
              'updatedAt',DATE_FORMAT(updated_at,'%Y-%m-%dT%H:%i:%s.%fZ'))
            FROM journal_entries WHERE user_id=? ORDER BY updated_at DESC,id
            """, uid);
        return List.of();
    }

    public JsonNode get(String owner, String type, String code) {
        return documents(owner, type).stream().filter(n -> code.equals(n.path("id").asString())).findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    @Transactional
    public JsonNode save(String owner, String type, String code, JsonNode data) {
        long uid = accounts.userId(owner);
        switch (type) {
            case "journal" -> jdbc.update("""
                INSERT INTO journal_entries(id,user_id,title,content,entry_date) VALUES(?,?,?,?,?)
                ON DUPLICATE KEY UPDATE title=VALUES(title),content=VALUES(content),entry_date=VALUES(entry_date)
                """, code, uid, data.path("title").asString(), data.path("content").asString(), data.path("date").asString());
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return data;
    }
    public void delete(String owner, String type, String code) {
        if (!type.equals("journal")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        if (jdbc.update("DELETE FROM journal_entries WHERE user_id=? AND id=?", accounts.userId(owner), code) == 0)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
