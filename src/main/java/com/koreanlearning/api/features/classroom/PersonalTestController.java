package com.koreanlearning.api.features.classroom;

import com.koreanlearning.api.shared.api.ApiData;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

@RestController
@RequestMapping("/api/v1/classroom/me/practice-tests")
public class PersonalTestController {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;

    public PersonalTestController(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    @GetMapping
    public List<JsonNode> list(Authentication user) {
        return jdbc.query("SELECT code,payload FROM learner_documents WHERE owner_name=? AND document_type='CLASSROOM_PRACTICE' ORDER BY updated_at DESC,code",
            (row, index) -> {
                ObjectNode item = (ObjectNode) json.readTree(row.getString("payload"));
                item.put("id", row.getString("code"));
                return (JsonNode) item;
            }, ApiData.owner(user));
    }

    private ObjectNode validate(JsonNode input) {
        ObjectNode result = json.createObjectNode();
        result.put("title", ApiData.text(input, "title", 120).trim());
        JsonNode questions = input.path("questions");
        if (!questions.isArray() || questions.size() < 1 || questions.size() > 50)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provide 1 to 50 questions");
        var items = json.createArrayNode();
        for (JsonNode question : questions) {
            ObjectNode item = json.createObjectNode();
            item.put("prompt", ApiData.text(question, "prompt", 500).trim());
            JsonNode choices = question.path("choices");
            if (!choices.isArray() || choices.size() != 4)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provide four choices");
            var options = json.createArrayNode();
            for (JsonNode choice : choices) {
                if (!choice.isString() || choice.asString().isBlank() || choice.asString().length() > 300)
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid choice");
                options.add(choice.asString().trim());
            }
            JsonNode correct = question.path("correct");
            if (!correct.isIntegralNumber() || correct.asInt() < 0 || correct.asInt() > 3)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid correct answer");
            String explanation = question.path("explanation").asString("");
            if (explanation.length() > 500) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Explanation too long");
            item.set("choices", options);
            item.put("correct", correct.asInt());
            item.put("explanation", explanation.trim());
            items.add(item);
        }
        result.set("questions", items);
        return result;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JsonNode create(Authentication user, @RequestBody JsonNode input) {
        String owner = ApiData.owner(user);
        String id = UUID.randomUUID().toString();
        ObjectNode payload = validate(input);
        jdbc.update("INSERT INTO learner_documents(owner_name,document_type,code,payload) VALUES(?,'CLASSROOM_PRACTICE',?,?)",
            owner, id, json.writeValueAsString(payload));
        return payload.put("id", id);
    }

    @PutMapping("/{id}")
    public JsonNode update(Authentication user, @PathVariable String id, @RequestBody JsonNode input) {
        String owner = ApiData.owner(user);
        ObjectNode payload = validate(input);
        int changed = jdbc.update("UPDATE learner_documents SET payload=? WHERE owner_name=? AND document_type='CLASSROOM_PRACTICE' AND code=?",
            json.writeValueAsString(payload), owner, id);
        if (changed == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return payload.put("id", id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication user, @PathVariable String id) {
        if (jdbc.update("DELETE FROM learner_documents WHERE owner_name=? AND document_type='CLASSROOM_PRACTICE' AND code=?",
            ApiData.owner(user), id) == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
