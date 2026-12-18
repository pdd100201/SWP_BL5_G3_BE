package com.koreanlearning.api.features.contentmanagement.repository;

import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.*;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Repository
public class LearningContentRepository {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    public LearningContentRepository(JdbcTemplate jdbc, ObjectMapper json) { this.jdbc=jdbc; this.json=json; }

    public StoredCatalog load(String kind) {
        if (kind.equals("recognition")) return loadRecognition();
        List<Map<String,Object>> rows = kind.equals("hangul")
                ? jdbc.queryForList("SELECT i.*,w.strokes_json FROM learning_items i LEFT JOIN writing_templates w ON w.item_id=i.id WHERE i.item_type='HANGUL' ORDER BY i.code,i.revision")
                : jdbc.queryForList("SELECT * FROM lessons WHERE lesson_type=? ORDER BY code,revision", kind.equals("topik")?"TOPIK":"SHADOWING");
        Map<String,ObjectNode> entries = new TreeMap<>();
        long historyVersion = 0;
        for (var row: rows) {
            String code=(String)row.get("code"), status=(String)row.get("status");
            // Count immutable revisions and hide transitions from this same query snapshot.
            historyVersion = Math.addExact(historyVersion, ((Number) row.get("revision")).longValue());
            if (status.equals("HIDDEN")) {
                historyVersion = Math.addExact(historyVersion, 1);
                continue;
            }
            ObjectNode entry=entries.computeIfAbsent(code,k->json.createObjectNode().put("id",k));
            ObjectNode data;
            if (kind.equals("hangul")) {
                data=json.createObjectNode().put("text",(String)row.get("korean_text"))
                        .put("meaning",Objects.toString(row.get("meaning_vi"),""))
                        .put("category",Objects.toString(row.get("category"),""))
                        .put("note",Objects.toString(row.get("explanation"),""));
                JsonNode extra=read(row.get("examples_json"));
                data.put("word",extra.path("word").asString(""));
                data.put("sound",extra.path("sound").asString(data.path("text").asString()));
                data.set("paths",readArray(row.get("strokes_json")));
            } else {
                data=(ObjectNode)read(row.get("content_json"));
                data.put("title",(String)row.get("title"));
                if(kind.equals("topik")){
                    data.put("level","TOPIK_II".equals(row.get("exam_group"))?"TOPIK II":"TOPIK I");
                    Number seconds=(Number)row.get("duration_seconds");
                    data.put("duration",seconds==null?1:seconds.intValue()/60);
                    data.set("questions", json.valueToTree(topikQuestions(
                            ((Number) row.get("id")).longValue(), status)));
                }
            }
            if(status.equals("PUBLISHED"))entry.set("published",data);
            else if(!status.equals("HIDDEN"))entry.set("draft",data);
        }
        String records=json.writeValueAsString(entries.values());
        return new StoredCatalog(historyVersion,records);
    }

    private StoredCatalog loadRecognition() {
        List<Map<String, Object>> rows = jdbc.queryForList("""
            SELECT q.* FROM questions q
            WHERE q.section_code='GENERAL'
              AND q.question_type IN ('MEANING_CHOICE','LISTENING_CHOICE')
            ORDER BY q.code,q.revision
            """);
        Map<String, ObjectNode> entries = new TreeMap<>();
        long historyVersion = 0;
        for (var row : rows) {
            String code = Objects.toString(row.get("code"), "");
            String status = Objects.toString(row.get("status"), "");
            historyVersion += ((Number) row.get("revision")).longValue();
            if (status.equals("HIDDEN")) { historyVersion++; continue; }
            ObjectNode data = json.createObjectNode()
                    .put("title", code)
                    .put("mode", "LISTENING_CHOICE".equals(row.get("question_type")) ? "LISTENING" : "MEANING")
                    .put("prompt", Objects.toString(row.get("prompt"), ""))
                    .put("explanation", Objects.toString(row.get("explanation"), ""));
            ArrayNode options = json.createArrayNode();
            int correct = -1;
            List<Map<String, Object>> choices = jdbc.queryForList(
                    "SELECT option_text,is_correct FROM question_options WHERE question_id=? ORDER BY display_order,id",
                    ((Number) row.get("id")).longValue());
            for (int index = 0; index < choices.size(); index++) {
                var choice = choices.get(index);
                options.add(Objects.toString(choice.get("option_text"), ""));
                Object value = choice.get("is_correct");
                if (value instanceof Boolean && (Boolean) value || value instanceof Number && ((Number) value).intValue() != 0) correct = index;
            }
            data.set("options", options).put("correct", correct);
            ObjectNode entry = entries.computeIfAbsent(code, key -> json.createObjectNode().put("id", key));
            if (status.equals("PUBLISHED")) entry.set("published", data); else entry.set("draft", data);
        }
        return new StoredCatalog(historyVersion, json.writeValueAsString(entries.values()));
    }
    private JsonNode read(Object value){return value==null?json.createObjectNode():json.readTree(value.toString());}
    private JsonNode readArray(Object value){return value==null?json.createArrayNode():json.readTree(value.toString());}

    private List<ObjectNode> topikQuestions(long lessonId, String lessonStatus) {
        List<ObjectNode> result = new ArrayList<>();
        List<Map<String, Object>> rows = jdbc.queryForList("""
            SELECT q.id,q.section_code,q.prompt,q.korean_text,q.display_order
            FROM questions q
            WHERE q.lesson_id=? AND q.status=?
              AND q.revision=(SELECT MAX(x.revision) FROM questions x WHERE x.code=q.code AND x.status=?)
            ORDER BY q.display_order,q.id
        """, lessonId, lessonStatus, lessonStatus);
        for (Map<String, Object> row : rows) {
            long questionId = ((Number) row.get("id")).longValue();
            boolean listening = "LISTENING".equals(row.get("section_code"));
            ObjectNode question = json.createObjectNode()
                    .put("section", listening ? "Nghe" : "Đọc")
                    .put("prompt", Objects.toString(row.get("prompt"), ""));
            question.put(listening ? "audio" : "korean", Objects.toString(row.get("korean_text"), ""));
            ArrayNode options = json.createArrayNode();
            int correct = -1;
            List<Map<String, Object>> choices = jdbc.queryForList("""
                SELECT option_text,is_correct FROM question_options
                WHERE question_id=? ORDER BY display_order,id
                """, questionId);
            for (int index = 0; index < choices.size(); index++) {
                Map<String, Object> choice = choices.get(index);
                options.add(Objects.toString(choice.get("option_text"), ""));
                Object value = choice.get("is_correct");
                if (value instanceof Boolean && (Boolean) value || value instanceof Number && ((Number) value).intValue() != 0) correct = index;
            }
            question.set("options", options);
            question.put("correct", correct);
            result.add(question);
        }
        return result;
    }

    @Transactional
    public boolean replace(String kind,long expectedRevision,String records) {
        if (kind.equals("recognition")) {
            StoredCatalog current = load(kind);
            if (current.revision() != expectedRevision) return false;
            return replaceRecognition(expectedRevision, records, current);
        }
        String collection="managed-"+kind;
        jdbc.update("""
            INSERT INTO learning_collections(code,module_code,title,status) VALUES(?,?,?,'PUBLISHED')
            ON DUPLICATE KEY UPDATE code=VALUES(code)
            """,collection,kind,kind);
        Long collectionId=jdbc.queryForObject("SELECT id FROM learning_collections WHERE code=? FOR UPDATE",Long.class,collection);
        StoredCatalog current=load(kind);
        if(current.revision()!=expectedRevision)return false;
        Map<String,JsonNode> before=new HashMap<>();
        for(JsonNode n:json.readTree(current.records()))before.put(n.path("id").asString(),n);
        Set<String> presentCodes = new HashSet<>();
        for(JsonNode entry:json.readTree(records)){
            String code=entry.path("id").asString();
            presentCodes.add(code);
            if(entry.equals(before.get(code)))continue;
            requireMatchingType(kind, code);
            Map<String,Object> lessonMetadata = kind.equals("hangul") ? null : jdbc.queryForList("""
                SELECT id,collection_id,display_order,prerequisite_lesson_id FROM lessons
                WHERE code=? AND lesson_type=? ORDER BY (status='HIDDEN'),revision DESC LIMIT 1
                """, code, kind.equals("topik") ? "TOPIK" : "SHADOWING").stream().findFirst().orElse(null);
            for(String state:List.of("published","draft")) {
                JsonNode oldData=stateData(before.get(code),state),newData=stateData(entry,state);
                if(Objects.equals(oldData,newData))continue;
                hideState(kind,code,state);
                if(newData!=null) {
                    String status=state.equals("published")?"PUBLISHED":"DRAFT";
                    if(kind.equals("hangul"))saveHangul(code,newData,status);
                    else saveLesson(kind,code,collectionId,newData,status,lessonMetadata);
                }
            }
        }
        for (String code : before.keySet()) {
            if (presentCodes.contains(code)) continue;
            hideState(kind, code, "published");
            hideState(kind, code, "draft");
        }
        return true;
    }

    @Transactional
    private boolean replaceRecognition(long expectedRevision, String records, StoredCatalog current) {
        Map<String, JsonNode> before = new HashMap<>();
        for (JsonNode n : json.readTree(current.records())) before.put(n.path("id").asString(), n);
        Set<String> presentCodes = new HashSet<>();
        for (JsonNode entry : json.readTree(records)) {
            String code = entry.path("id").asString();
            presentCodes.add(code);
            for (String state : List.of("published", "draft")) {
                JsonNode oldData = stateData(before.get(code), state);
                JsonNode newData = stateData(entry, state);
                if (Objects.equals(oldData, newData)) continue;
                hideRecognitionState(code, state);
                if (newData != null) saveRecognition(code, newData, state.equals("published") ? "PUBLISHED" : "DRAFT");
            }
        }
        for (String code : before.keySet()) {
            if (presentCodes.contains(code)) continue;
            hideRecognitionState(code, "published");
            hideRecognitionState(code, "draft");
        }
        return true;
    }

    private void hideRecognitionState(String code, String state) {
        String statuses = state.equals("published") ? "('PUBLISHED')" : "('DRAFT','PENDING_REVIEW','CHANGES_REQUESTED')";
        jdbc.update("UPDATE questions SET status='HIDDEN' WHERE code=? AND section_code='GENERAL' AND status IN " + statuses, code);
    }

    private void saveRecognition(String code, JsonNode data, String status) {
        Integer revision = jdbc.queryForObject("SELECT COALESCE(MAX(revision),0)+1 FROM questions WHERE code=?", Integer.class, code);
        String mode = data.path("mode").asText();
        jdbc.update("""
            INSERT INTO questions(code,revision,question_type,section_code,prompt,explanation,display_order,status)
            VALUES(?,?,?,?,?,?,?,?)
            """, code, revision, mode.equals("LISTENING") ? "LISTENING_CHOICE" : "MEANING_CHOICE", "GENERAL",
                data.path("prompt").asText(), data.path("explanation").asText(), revision, status);
        Long questionId = jdbc.queryForObject("SELECT id FROM questions WHERE code=? AND revision=?", Long.class, code, revision);
        int index = 0;
        for (JsonNode option : data.path("options")) {
            jdbc.update("INSERT INTO question_options(question_id,option_text,display_order,is_correct) VALUES(?,?,?,?)",
                    questionId, option.asText(), index, index++ == data.path("correct").asInt());
        }
    }

    private JsonNode stateData(JsonNode entry,String state) {
        return entry!=null&&entry.hasNonNull(state)?entry.get(state):null;
    }

    private void requireMatchingType(String kind,String code) {
        Integer conflicts=kind.equals("hangul")
                ? jdbc.queryForObject("SELECT COUNT(*) FROM learning_items WHERE code=? AND item_type<>'HANGUL'",Integer.class,code)
                : jdbc.queryForObject("SELECT COUNT(*) FROM lessons WHERE code=? AND lesson_type<>?",Integer.class,code,kind.equals("topik")?"TOPIK":"SHADOWING");
        if(conflicts!=null&&conflicts>0)throw new ResponseStatusException(HttpStatus.CONFLICT,"Code belongs to another content type");
    }

    private void hideState(String kind,String code,String state) {
        String statuses=state.equals("published")?"('PUBLISHED')":"('DRAFT','PENDING_REVIEW','CHANGES_REQUESTED')";
        if(kind.equals("hangul")) {
            jdbc.update("UPDATE learning_items SET status='HIDDEN' WHERE code=? AND item_type='HANGUL' AND status IN "+statuses,code);
        }else {
            String type=kind.equals("topik")?"TOPIK":"SHADOWING";
            if(kind.equals("topik"))jdbc.update("""
                UPDATE questions q JOIN lessons l ON l.id=q.lesson_id SET q.status='HIDDEN'
                WHERE l.code=? AND l.lesson_type=? AND l.status IN
                """+statuses,code,type);
            jdbc.update("UPDATE lessons SET status='HIDDEN' WHERE code=? AND lesson_type=? AND status IN "+statuses,code,type);
        }
    }
    private void saveHangul(String code,JsonNode data,String status){
        Integer revision=jdbc.queryForObject("SELECT COALESCE(MAX(revision),0)+1 FROM learning_items WHERE code=?",Integer.class,code);
        jdbc.update("""
            INSERT INTO learning_items(code,revision,item_type,korean_text,meaning_vi,category,explanation,examples_json,status)
            VALUES(?,?,'HANGUL',?,?,?,?,?,?)
            """,code,revision,data.path("text").asString(),data.path("meaning").asString(),data.path("category").asString(),data.path("note").asString(),
                json.writeValueAsString(json.createObjectNode().put("word",data.path("word").asString()).put("sound",data.path("sound").asString())),status);
        Long id=jdbc.queryForObject("SELECT id FROM learning_items WHERE code=? AND revision=?",Long.class,code,revision);
        jdbc.update("INSERT INTO writing_templates(item_id,strokes_json) VALUES(?,?)",id,json.writeValueAsString(data.path("paths")));
    }
    private void saveLesson(String kind,String code,long collectionId,JsonNode data,String status,Map<String,Object> metadata){
        Integer revision=jdbc.queryForObject("SELECT COALESCE(MAX(revision),0)+1 FROM lessons WHERE code=?",Integer.class,code);
        jdbc.update("""
            INSERT INTO lessons(code,revision,collection_id,lesson_type,title,content_json,exam_group,duration_seconds,status,
              display_order,prerequisite_lesson_id)
            VALUES(?,?,?,?,?,?,?,?,?,?,?)
            """,code,revision,metadata==null?collectionId:metadata.get("collection_id"),
                kind.equals("topik")?"TOPIK":"SHADOWING",data.path("title").asString(),
                json.writeValueAsString(data),kind.equals("topik")?(data.path("level").asString().equals("TOPIK II")?"TOPIK_II":"TOPIK_I"):null,
                kind.equals("topik")?data.path("duration").asInt()*60:null,status,
                metadata==null?0:metadata.get("display_order"),metadata==null?null:metadata.get("prerequisite_lesson_id"));
        Long lesson=jdbc.queryForObject("SELECT id FROM lessons WHERE code=? AND revision=?",Long.class,code,revision);
        if(metadata!=null)copyLessonItems(((Number)metadata.get("id")).longValue(),lesson);
        if(kind.equals("topik")){
            int order=0;
            for(JsonNode q:data.path("questions")){
                String qcode="test-"+lesson+"-"+(++order);
                jdbc.update("""
                    INSERT INTO questions(code,lesson_id,question_type,section_code,prompt,korean_text,explanation,display_order,status)
                    VALUES(?,?,?,?,?,?,?,?,?)
                    """,qcode,lesson,q.path("section").asString().equals("Nghe")?"LISTENING_CHOICE":"READING_CHOICE",
                        q.path("section").asString().equals("Nghe")?"LISTENING":"READING",q.path("prompt").asString(),
                        q.path("korean").asString(q.path("audio").asString("")),"",order,status);
                Long qid=jdbc.queryForObject("SELECT id FROM questions WHERE code=?",Long.class,qcode);
                int option=0;for(JsonNode choice:q.path("options"))jdbc.update(
                        "INSERT INTO question_options(question_id,option_text,display_order,is_correct) VALUES(?,?,?,?)",
                        qid,choice.asString(),option,option++==q.path("correct").asInt());
            }
        }
    }
    private void copyLessonItems(long sourceLesson,long targetLesson) {
        // Preserve link metadata as well as ordering.
        jdbc.update("""
            INSERT INTO lesson_items(lesson_id,item_id,display_order,`required`)
            SELECT ?,item_id,display_order,`required` FROM lesson_items WHERE lesson_id=?
            """,targetLesson,sourceLesson);
    }
    public record StoredCatalog(long revision,String records){}
}
