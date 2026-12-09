package com.koreanlearning.api.modules.catalog.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class LearningCatalogRepository {
    private final JdbcTemplate jdbc;

    public LearningCatalogRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public StoredCatalog load(String kind) {
        return jdbc.queryForObject("SELECT revision, records FROM learning_catalog WHERE kind = ?",
                (row, index) -> new StoredCatalog(row.getLong("revision"), row.getString("records")), kind);
    }

    public boolean replace(String kind, long expectedRevision, String records) {
        return jdbc.update("""
                UPDATE learning_catalog SET revision = revision + 1, records = ?
                WHERE kind = ? AND revision = ?
                """, records, kind, expectedRevision) == 1;
    }

    public record StoredCatalog(long revision, String records) {}
}
