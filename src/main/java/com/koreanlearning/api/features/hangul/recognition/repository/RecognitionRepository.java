package com.koreanlearning.api.features.hangul.recognition.repository;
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
public class RecognitionRepository {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    private final AccountAccess accounts;
    private final JsonJdbc queries;
    public RecognitionRepository(JdbcTemplate jdbc, ObjectMapper json, AccountAccess accounts, JsonJdbc queries) {
        this.jdbc = jdbc; this.json = json; this.accounts = accounts; this.queries = queries;
    }
    public List<JsonNode> questions() {
        var questions = queries.query("""
            SELECT JSON_OBJECT('code',q.code,'id',CAST(q.id AS CHAR),'prompt',q.prompt,
              'audioUrl',q.audio_url,'mode',IF(q.question_type='LISTENING_CHOICE','LISTENING','MEANING'),
              'explanation',COALESCE(q.explanation,''))
            FROM questions q WHERE q.status='PUBLISHED'
              AND q.section_code='GENERAL'
              AND (q.lesson_id IS NULL OR EXISTS (
                SELECT 1 FROM lessons l WHERE l.id=q.lesson_id AND l.status='PUBLISHED' AND l.lesson_type<>'TOPIK'))
              AND q.question_type IN ('MEANING_CHOICE','LISTENING_CHOICE')
              AND q.revision=(SELECT MAX(x.revision) FROM questions x WHERE x.code=q.code AND x.status='PUBLISHED')
            ORDER BY q.id
            """);
        var valid = new ArrayList<JsonNode>();
        for (JsonNode q : questions) {
            var options = queries.query("SELECT JSON_OBJECT('id',CAST(id AS CHAR),'text',option_text,'correct',is_correct) FROM question_options WHERE question_id=? ORDER BY display_order", q.path("id").asString());
            if (options.size() < 2 || options.stream().filter(o -> o.path("correct").asInt() == 1).count() != 1) continue;
            var choices = json.createArrayNode();
            for (JsonNode o : options) {
                if (o.path("correct").asInt() == 1) ((ObjectNode) q).put("correctChoiceId", o.path("id").asString());
                ((ObjectNode) o).remove("correct"); choices.add(o);
            }
            ((ObjectNode) q).set("choices", choices); valid.add(q);
        }
        return valid;
    }

}
