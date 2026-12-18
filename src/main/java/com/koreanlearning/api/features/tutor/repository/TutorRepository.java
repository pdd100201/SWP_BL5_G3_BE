package com.koreanlearning.api.features.tutor.repository;

import com.koreanlearning.api.features.tutor.dto.*;
import com.koreanlearning.api.shared.api.CatalogQuery;
import java.sql.*;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

@Repository
public class TutorRepository {
    // Also excludes previously published applications that were later rejected or deleted.
    private static final String VISIBLE_APPLICATIONS = """
        AND (t.code NOT LIKE 'tutor-application-%' OR EXISTS (
          SELECT 1 FROM tutor_applications a
          WHERE t.code=CONCAT('tutor-application-',a.id) AND a.status='APPROVED'))
        """;
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    public TutorRepository(JdbcTemplate jdbc, ObjectMapper json) { this.jdbc = jdbc; this.json = json; }

    public List<TutorResponse> tutors(CatalogQuery query, String location, String subject) {
        return jdbc.query("""
            SELECT code,display_name,initials,credential,phone,locations_json,subjects_json,class_title,class_description,class_format
            FROM tutor_profiles t WHERE t.status='PUBLISHED'
            """ + VISIBLE_APPLICATIONS + """
              AND CONCAT_WS(' ',display_name,credential,class_title,CAST(subjects_json AS CHAR)) LIKE ? ESCAPE '!'
              AND (?='' OR JSON_CONTAINS(locations_json,JSON_QUOTE(?)))
              AND (?='' OR JSON_CONTAINS(subjects_json,JSON_QUOTE(?)))
            ORDER BY display_order,code LIMIT ? OFFSET ?
            """, this::map, query.pattern(), location, location, subject, subject, query.limit(), query.offset());
    }

    public Optional<TutorResponse> tutor(String code) {
        return jdbc.query("""
            SELECT code,display_name,initials,credential,phone,locations_json,subjects_json,class_title,class_description,class_format
            FROM tutor_profiles t WHERE t.code=? AND t.status='PUBLISHED'
            """ + VISIBLE_APPLICATIONS, this::map, code).stream().findFirst();
    }

    public TutorFiltersResponse filters() {
        return new TutorFiltersResponse(filterValues("locations_json"), filterValues("subjects_json"));
    }

    private List<String> filterValues(String column) {
        // Column is an internal constant from filters(), not a client-provided SQL identifier.
        return jdbc.queryForList("SELECT DISTINCT v.value FROM tutor_profiles t JOIN JSON_TABLE(t." + column
            + ", '$[*]' COLUMNS(value VARCHAR(80) PATH '$')) v ON TRUE"
            + " WHERE t.status='PUBLISHED' " + VISIBLE_APPLICATIONS + " AND v.value<>'' ORDER BY v.value", String.class);
    }

    private TutorResponse map(ResultSet row, int index) throws SQLException {
        return new TutorResponse(row.getString("code"), row.getString("display_name"), row.getString("initials"),
            row.getString("credential"), row.getString("phone"), List.of(json.readValue(row.getString("locations_json"), String[].class)),
            List.of(json.readValue(row.getString("subjects_json"), String[].class)), row.getString("class_title"),
            row.getString("class_description"), row.getString("class_format"));
    }
}
