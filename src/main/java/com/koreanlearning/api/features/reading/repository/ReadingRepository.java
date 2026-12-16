package com.koreanlearning.api.features.reading.repository;

import com.koreanlearning.api.platform.persistence.JsonJdbc;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

@Repository
public class ReadingRepository {
    private final JsonJdbc queries;
    private final ObjectMapper json;
    public ReadingRepository(JsonJdbc queries, ObjectMapper json) { this.queries = queries; this.json = json; }

    public List<JsonNode> list() {
        return queries.query("""
            SELECT JSON_OBJECT('id',CAST(l.id AS CHAR),'code',l.code,'revision',l.revision,'title',l.title,
              'description',COALESCE(l.description,''),'level',COALESCE(CAST(l.content_json->>'$.level' AS UNSIGNED),c.topik_band))
            FROM lessons l JOIN learning_collections c ON c.id=l.collection_id
            WHERE l.lesson_type='READING' AND l.status='PUBLISHED' AND c.status='PUBLISHED'
              AND l.revision=(SELECT MAX(x.revision) FROM lessons x WHERE x.code=l.code AND x.status='PUBLISHED')
            ORDER BY l.display_order,l.code
            """);
    }

    public ObjectNode get(String code) {
        ObjectNode passage = (ObjectNode) queries.query("""
            SELECT JSON_OBJECT('id',CAST(l.id AS CHAR),'code',l.code,'revision',l.revision,'title',l.title,
              'korean',COALESCE(l.korean_text,''),'translation',COALESCE(l.translation_text,''),
              'content',COALESCE(l.content_json,JSON_OBJECT()))
            FROM lessons l JOIN learning_collections c ON c.id=l.collection_id
            WHERE l.code=? AND l.lesson_type='READING' AND l.status='PUBLISHED' AND c.status='PUBLISHED'
            ORDER BY l.revision DESC LIMIT 1
            """, code).stream().findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        List<JsonNode> questions = queries.query("""
            SELECT JSON_OBJECT('id',CAST(q.id AS CHAR),'prompt',q.prompt,'explanation',COALESCE(q.explanation,''))
            FROM questions q WHERE q.lesson_id=? AND q.status='PUBLISHED' AND q.question_type='READING_CHOICE'
              AND q.revision=(SELECT MAX(x.revision) FROM questions x
                WHERE x.code=q.code AND x.lesson_id=q.lesson_id AND x.status='PUBLISHED')
            ORDER BY q.display_order,q.id
            """, passage.path("id").asString());
        for (JsonNode question : questions) {
            ((ObjectNode) question).set("choices", json.valueToTree(queries.query("""
                SELECT JSON_OBJECT('id',CAST(id AS CHAR),'text',option_text,'correct',is_correct)
                FROM question_options WHERE question_id=? ORDER BY display_order,id
                """, question.path("id").asString())));
        }
        passage.set("questions", json.valueToTree(questions));
        return passage;
    }
}
