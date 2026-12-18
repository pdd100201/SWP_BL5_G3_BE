package com.koreanlearning.api.features.tutor.repository;

import com.koreanlearning.api.features.account.api.AccountAccess;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Repository
public class TutorApplicationRepository {
    private final JdbcTemplate jdbc;
    private final AccountAccess accounts;
    private final ObjectMapper json;

    public TutorApplicationRepository(JdbcTemplate jdbc, AccountAccess accounts, ObjectMapper json) {
        this.jdbc = jdbc; this.accounts = accounts; this.json = json;
    }

    public JsonNode create(String email, JsonNode input) {
        long applicant = accounts.userId(email);
        jdbc.update("INSERT INTO tutor_applications(applicant_id,display_name,location,subject,class_description,initials,credential,phone,class_title,class_format,locations_json,subjects_json) VALUES(?,?,?,?,?,?,?,?,?,?,?,?)",
            applicant, input.path("displayName").asString(), input.path("location").asString(),
            input.path("subject").asString(), input.path("description").asString(), input.path("initials").asString(),
            input.path("credential").asString(), input.path("phone").asString(), input.path("lesson").asString(), input.path("format").asString(),
            json.writeValueAsString(input.path("locations")), json.writeValueAsString(input.path("subjects")));
        return mine(email).get(0);
    }

    public List<JsonNode> mine(String email) {
        return query("WHERE a.applicant_id=?", accounts.userId(email));
    }

    public boolean existsFor(String email) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM tutor_applications WHERE applicant_id=? AND status IN ('PENDING','APPROVED')", Integer.class, accounts.userId(email)) > 0;
    }

    public List<JsonNode> all() { return query("", new Object[0]); }

    public record Certificate(String name, String type, byte[] data) {}

    public void saveCertificate(long applicationId, Certificate file) {
        jdbc.update("UPDATE tutor_applications SET certificate_name=?,certificate_type=?,certificate_image=? WHERE id=?",
            file.name(), file.type(), file.data(), applicationId);
    }

    public Certificate certificate(long applicationId) {
        return jdbc.query("SELECT certificate_name,certificate_type,certificate_image FROM tutor_applications WHERE id=? AND certificate_image IS NOT NULL",
            (row, index) -> new Certificate(row.getString(1), row.getString(2), row.getBytes(3)), applicationId)
            .stream().findFirst().orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
    }

    @jakarta.transaction.Transactional
    public void delete(long id) {
        hidePublishedApplication(id);
        jdbc.update("DELETE FROM tutor_applications WHERE id=?", id);
    }

    public void update(long id, JsonNode input) {
        jdbc.update("UPDATE tutor_applications SET display_name=?,location=?,subject=?,class_description=?,initials=?,credential=?,phone=?,class_title=?,class_format=?,locations_json=?,subjects_json=? WHERE id=?",
            input.path("displayName").asString(), input.path("location").asString(), input.path("subject").asString(), input.path("description").asString(),
            input.path("initials").asString(), input.path("credential").asString(), input.path("phone").asString(), input.path("lesson").asString(), input.path("format").asString(),
            json.writeValueAsString(input.path("locations")), json.writeValueAsString(input.path("subjects")), id);
    }

    @jakarta.transaction.Transactional
    public void review(long id, String reviewerEmail, String status, String note) {
        long reviewer = accounts.userId(reviewerEmail);
        jdbc.update("UPDATE tutor_applications SET status=?,review_note=?,reviewed_by=?,reviewed_at=UTC_TIMESTAMP(6) WHERE id=?",
            status, note, reviewer, id);
        if ("APPROVED".equals(status)) {
            jdbc.update("INSERT INTO tutor_profiles(code,display_name,initials,credential,phone,locations_json,subjects_json,class_title,class_description,class_format,status) " +
                "SELECT CONCAT('tutor-application-',id),display_name,initials,credential,phone,locations_json,subjects_json,class_title,class_description,class_format,'PUBLISHED' FROM tutor_applications WHERE id=? " +
                "ON DUPLICATE KEY UPDATE display_name=VALUES(display_name),initials=VALUES(initials),credential=VALUES(credential),phone=VALUES(phone),locations_json=VALUES(locations_json),subjects_json=VALUES(subjects_json),class_title=VALUES(class_title),class_description=VALUES(class_description),class_format=VALUES(class_format),status='PUBLISHED'", id);
        } else hidePublishedApplication(id);
    }

    private void hidePublishedApplication(long id) {
        jdbc.update("UPDATE tutor_profiles SET status='HIDDEN' WHERE code=CONCAT('tutor-application-',?)", id);
    }

    private List<JsonNode> query(String where, Object... args) {
        boolean hasImageColumn = jdbc.queryForObject("SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='tutor_applications' AND column_name='certificate_image'", Integer.class) > 0;
        String certificate = hasImageColumn ? "(a.certificate_image IS NOT NULL)" : "FALSE";
        String sql = "SELECT a.id,a.display_name,a.location,a.subject,a.class_description,a.status,a.initials,a.credential,a.phone,a.class_title,a.class_format,a.locations_json,a.subjects_json,COALESCE(u.display_name,u.email) applicant," + certificate + " has_certificate FROM tutor_applications a JOIN users u ON u.id=a.applicant_id " + where + " ORDER BY a.created_at DESC,a.id DESC";
        return jdbc.query(sql, (row, index) -> json.createObjectNode().put("id", row.getLong("id")).put("displayName", row.getString("display_name"))
            .put("location", row.getString("location")).put("subject", row.getString("subject")).put("description", row.getString("class_description"))
            .put("status", row.getString("status")).put("applicant", row.getString("applicant"))
            .put("initials", row.getString("initials")).put("credential", row.getString("credential"))
            .put("phone", row.getString("phone"))
            .put("hasCertificate", row.getBoolean("has_certificate"))
            .put("lesson", row.getString("class_title")).put("format", row.getString("class_format"))
            .set("locations", row.getString("locations_json") == null ? json.createArrayNode() : json.readTree(row.getString("locations_json")))
            .set("subjects", row.getString("subjects_json") == null ? json.createArrayNode() : json.readTree(row.getString("subjects_json"))), args);
    }
}
