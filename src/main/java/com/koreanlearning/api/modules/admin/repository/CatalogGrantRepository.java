package com.koreanlearning.api.modules.admin.repository;

import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CatalogGrantRepository {
    private final JdbcTemplate jdbc;

    public CatalogGrantRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<String> find(String username) {
        return jdbc.query("SELECT modules FROM learning_catalog_manager_grants WHERE username = ?",
                (row, index) -> row.getString("modules"), username).stream().findFirst();
    }

    public void replace(String username, String modules) {
        jdbc.update("""
                INSERT INTO learning_catalog_manager_grants (username, modules) VALUES (?, ?)
                ON DUPLICATE KEY UPDATE modules = ?
                """, username, modules, modules);
    }
}
