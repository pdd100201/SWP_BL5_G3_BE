package com.koreanlearning.api.platform.persistence;

import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Converts a single JSON column from JDBC; feature repositories own the SQL. */
@Component
public class JsonJdbc {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    public JsonJdbc(JdbcTemplate jdbc, ObjectMapper json) { this.jdbc = jdbc; this.json = json; }
    public List<JsonNode> query(String sql, Object... args) {
        return jdbc.query(sql, (row, index) -> {
            String raw = row.getString(1);
            return raw == null ? json.createObjectNode() : json.readTree(raw);
        }, args);
    }
}
