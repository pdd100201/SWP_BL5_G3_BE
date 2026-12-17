package com.koreanlearning.api.features.classroom;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/v1/classroom/match-questions")
public class ClassroomQuestionController {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;

    public ClassroomQuestionController(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    private void requireStaff(Authentication user) {
        if (user == null || user.getAuthorities().stream().noneMatch(a ->
            a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_MANAGER")))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    private String value(JsonNode input, String field, int max) {
        String text = input.path(field).asString("").trim();
        if (text.isEmpty() || text.length() > max)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid " + field);
        return text;
    }

    @GetMapping
    public List<JsonNode> list() {
        return jdbc.query("SELECT id,kind,prompt,choice_a,choice_b,choice_c,choice_d,correct,explanation FROM classroom_match_questions ORDER BY id DESC", (row, i) -> {
            var item = json.createObjectNode().put("id", row.getLong("id"))
                .put("kind", row.getString("kind")).put("prompt", row.getString("prompt"))
                .put("correct", row.getString("correct")).put("explanation", row.getString("explanation"));
            var choices = json.createArrayNode();
            for (String key : List.of("a", "b", "c", "d")) choices.add(json.createObjectNode()
                .put("id", key).put("text", row.getString("choice_" + key)));
            item.set("choices", choices);
            return item;
        });
    }

    private Object[] fields(JsonNode input) {
        String kind = value(input, "kind", 10);
        if (!List.of("meaning", "listen", "sentence").contains(kind))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid kind");
        JsonNode choices = input.path("choices");
        if (!choices.isArray() || choices.size() != 4)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Four choices required");
        String correct = value(input, "correct", 1);
        if (!List.of("a", "b", "c", "d").contains(correct))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid correct");
        return new Object[] { kind, value(input, "prompt", 500),
            value(choices.get(0), "text", 300), value(choices.get(1), "text", 300),
            value(choices.get(2), "text", 300), value(choices.get(3), "text", 300),
            correct, explanation(input) };
    }

    private String explanation(JsonNode input) {
        String text = input.path("explanation").asString("").trim();
        if (text.length() > 500) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid explanation");
        return text;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public List<JsonNode> create(Authentication user, @RequestBody JsonNode input) {
        requireStaff(user);
        jdbc.update("INSERT INTO classroom_match_questions(kind,prompt,choice_a,choice_b,choice_c,choice_d,correct,explanation) VALUES(?,?,?,?,?,?,?,?)", fields(input));
        return list();
    }

    @PutMapping("/{id}")
    public List<JsonNode> update(Authentication user, @PathVariable long id, @RequestBody JsonNode input) {
        requireStaff(user);
        Object[] values = fields(input);
        Object[] params = new Object[9];
        System.arraycopy(values, 0, params, 0, 8);
        params[8] = id;
        if (jdbc.update("UPDATE classroom_match_questions SET kind=?,prompt=?,choice_a=?,choice_b=?,choice_c=?,choice_d=?,correct=?,explanation=? WHERE id=?", params) == 0)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return list();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication user, @PathVariable long id) {
        requireStaff(user);
        if (jdbc.update("DELETE FROM classroom_match_questions WHERE id=?", id) == 0)
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
