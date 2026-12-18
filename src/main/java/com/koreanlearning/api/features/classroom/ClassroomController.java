package com.koreanlearning.api.features.classroom;

import com.koreanlearning.api.features.account.api.AccountAccess;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/v1/classroom/classes")
public class ClassroomController {
    private final JdbcTemplate jdbc;
    private final AccountAccess accounts;
    private final ObjectMapper json;

    public ClassroomController(JdbcTemplate jdbc, AccountAccess accounts, ObjectMapper json) {
        this.jdbc = jdbc; this.accounts = accounts; this.json = json;
    }

    private long owner(Authentication user) {
        if (user == null || !user.isAuthenticated()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return accounts.userId(user.getName());
    }

    private long admin(Authentication user) {
        if (user == null || !user.isAuthenticated() || user.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN")))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return accounts.userId(user.getName());
    }

    private String text(JsonNode input, String key, int max) {
        String value = input.path(key).asString("").trim();
        if (value.isEmpty() || value.length() > max) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid " + key);
        return value;
    }

    private void owned(long classId, long ownerId) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM classroom_classes WHERE id=? AND owner_id=?", Integer.class, classId, ownerId);
        if (count == null || count == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    @GetMapping
    public List<JsonNode> classes(Authentication user) {
        return jdbc.query("SELECT id,name FROM classroom_classes WHERE owner_id=? ORDER BY id DESC", (row, i) ->
            json.createObjectNode().put("id", row.getLong("id")).put("name", row.getString("name")), owner(user));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public List<JsonNode> createClass(Authentication user, @RequestBody JsonNode input) {
        jdbc.update("INSERT INTO classroom_classes(owner_id,name) VALUES(?,?)", admin(user), text(input, "name", 120));
        return classes(user);
    }

    @PutMapping("/{classId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void renameClass(Authentication user, @PathVariable long classId, @RequestBody JsonNode input) {
        owned(classId, admin(user));
        jdbc.update("UPDATE classroom_classes SET name=? WHERE id=?", text(input, "name", 120), classId);
    }

    @DeleteMapping("/{classId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteClass(Authentication user, @PathVariable long classId) {
        owned(classId, admin(user));
        jdbc.update("DELETE FROM classroom_classes WHERE id=?", classId);
    }

    @GetMapping("/{classId}/students")
    public List<JsonNode> students(Authentication user, @PathVariable long classId) {
        owned(classId, admin(user));
        return jdbc.query("SELECT id,name,score,paid,notes FROM classroom_students WHERE class_id=? ORDER BY id", (row, i) -> {
            var item = json.createObjectNode().put("id", row.getLong("id")).put("name", row.getString("name"))
                .put("paid", row.getBoolean("paid")).put("notes", row.getString("notes"));
            if (row.getBigDecimal("score") == null) item.putNull("score");
            else item.put("score", row.getBigDecimal("score"));
            return item;
        }, classId);
    }

    @PostMapping("/{classId}/students")
    @ResponseStatus(HttpStatus.CREATED)
    public List<JsonNode> addStudent(Authentication user, @PathVariable long classId, @RequestBody JsonNode input) {
        owned(classId, admin(user));
        jdbc.update("INSERT INTO classroom_students(class_id,name) VALUES(?,?)", classId, text(input, "name", 70));
        return students(user, classId);
    }

    @PutMapping("/{classId}/students/{studentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateStudent(Authentication user, @PathVariable long classId, @PathVariable long studentId, @RequestBody JsonNode input) {
        owned(classId, admin(user));
        String name = text(input, "name", 70);
        String notes = input.path("notes").asString("").trim();
        if (notes.length() > 300) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid notes");
        JsonNode score = input.path("score");
        if (!score.isNull() && !score.isMissingNode() && (!score.isNumber() || score.asDouble() < 0 || score.asDouble() > 10))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid score");
        int changed = jdbc.update("UPDATE classroom_students SET name=?,score=?,paid=?,notes=? WHERE id=? AND class_id=?",
            name, score.isNull() || score.isMissingNode() ? null : score.asDouble(), input.path("paid").asBoolean(), notes, studentId, classId);
        if (changed == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{classId}/students/{studentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStudent(Authentication user, @PathVariable long classId, @PathVariable long studentId) {
        owned(classId, admin(user));
        if (jdbc.update("DELETE FROM classroom_students WHERE id=? AND class_id=?", studentId, classId) == 0)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    @GetMapping("/activities")
    public List<JsonNode> activities(Authentication user) {
        admin(user);
        return jdbc.query("SELECT id,class_id,activity_type,title,details_json,created_at FROM classroom_activities WHERE activity_type='MATCH' ORDER BY created_at DESC,id DESC", (row, i) -> {
            var item = json.createObjectNode().put("id", row.getLong("id")).put("type", row.getString("activity_type"))
                .put("title", row.getString("title")).put("createdAt", row.getObject("created_at", java.time.LocalDateTime.class)
                    .toInstant(java.time.ZoneOffset.UTC).toString())
                .set("details", json.readTree(row.getString("details_json")));
            if (row.getObject("class_id") == null) item.putNull("classId");
            else item.put("classId", row.getLong("class_id"));
            return item;
        });
    }

    @PostMapping("/activities")
    @ResponseStatus(HttpStatus.CREATED)
    public List<JsonNode> createActivity(Authentication user, @RequestBody JsonNode input) {
        long ownerId = owner(user);
        String type = text(input, "type", 10);
        if (!type.equals("MATCH")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        Long classId = input.path("classId").isNumber() ? input.path("classId").asLong() : null;
        if (classId != null) owned(classId, ownerId);
        JsonNode details = input.path("details");
        if (!details.isObject() || details.toString().length() > 10000) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        jdbc.update("INSERT INTO classroom_activities(owner_id,class_id,activity_type,title,details_json,created_at) VALUES(?,?,?,?,?,UTC_TIMESTAMP(6))",
            ownerId, classId, type, text(input, "title", 200), json.writeValueAsString(details));
        return List.of();
    }

    @DeleteMapping("/activities/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteActivity(Authentication user, @PathVariable long id) {
        admin(user);
        if (jdbc.update("DELETE FROM classroom_activities WHERE id=?", id) == 0)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
