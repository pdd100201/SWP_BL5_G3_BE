package com.koreanlearning.api.features.contentmanagement.repository;

import java.util.*;
import java.util.zip.CRC32;
import java.nio.charset.StandardCharsets;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.*;
import tools.jackson.databind.node.ObjectNode;

@Repository
public class LearningContentRepository {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    public LearningContentRepository(JdbcTemplate jdbc, ObjectMapper json) { this.jdbc=jdbc; this.json=json; }

    public StoredCatalog load(String kind) {
        List<Map<String,Object>> rows = kind.equals("hangul")
            ? jdbc.queryForList("SELECT i.*,w.strokes_json FROM learning_items i LEFT JOIN writing_templates w ON w.item_id=i.id WHERE i.item_type='HANGUL' ORDER BY i.code,i.revision")
            : jdbc.queryForList("SELECT * FROM lessons WHERE lesson_type=? ORDER BY code,revision", kind.equals("topik")?"TOPIK":"SHADOWING");
        Map<String,ObjectNode> entries = new TreeMap<>();
        for (var row: rows) {
            String code=(String)row.get("code"), status=(String)row.get("status");
            ObjectNode entry=entries.computeIfAbsent(code,k->json.createObjectNode().put("id",k));
            ObjectNode data;
            if (kind.equals("hangul")) {
                data=json.createObjectNode().put("text",(String)row.get("korean_text"))
                    .put("meaning",Objects.toString(row.get("meaning_vi"),""))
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
                }
            }
            if(status.equals("PUBLISHED"))entry.set("published",data);
            else if(!status.equals("HIDDEN"))entry.set("draft",data);
        }
        String records=json.writeValueAsString(entries.values());
        CRC32 crc=new CRC32();crc.update(records.getBytes(StandardCharsets.UTF_8));
        return new StoredCatalog(crc.getValue(),records);
    }
    private JsonNode read(Object value){return value==null?json.createObjectNode():json.readTree(value.toString());}
    private JsonNode readArray(Object value){return value==null?json.createArrayNode():json.readTree(value.toString());}

    @Transactional
    public boolean replace(String kind,long expectedRevision,String records) {
        String collection="managed-"+kind;
        jdbc.update("INSERT IGNORE INTO learning_collections(code,module_code,title,status) VALUES(?,?,?,'PUBLISHED')",collection,kind,kind);
        Long collectionId=jdbc.queryForObject("SELECT id FROM learning_collections WHERE code=? FOR UPDATE",Long.class,collection);
        StoredCatalog current=load(kind);
        if(current.revision()!=expectedRevision)return false;
        Map<String,JsonNode> before=new HashMap<>();
        for(JsonNode n:json.readTree(current.records()))before.put(n.path("id").asString(),n);
        for(JsonNode entry:json.readTree(records)){
            String code=entry.path("id").asString();
            if(entry.equals(before.get(code)))continue;
            if(kind.equals("hangul")){
                jdbc.update("UPDATE learning_items SET status='HIDDEN' WHERE code=? AND item_type='HANGUL'",code);
                for(String state:List.of("published","draft"))if(entry.hasNonNull(state))saveHangul(code,entry.path(state),state.equals("published")?"PUBLISHED":"DRAFT");
            }else{
                jdbc.update("UPDATE lessons SET status='HIDDEN' WHERE code=? AND lesson_type=?",code,kind.equals("topik")?"TOPIK":"SHADOWING");
                for(String state:List.of("published","draft"))if(entry.hasNonNull(state))saveLesson(kind,code,collectionId,entry.path(state),state.equals("published")?"PUBLISHED":"DRAFT");
            }
        }
        return true;
    }
    private void saveHangul(String code,JsonNode data,String status){
        Integer revision=jdbc.queryForObject("SELECT COALESCE(MAX(revision),0)+1 FROM learning_items WHERE code=?",Integer.class,code);
        jdbc.update("""
            INSERT INTO learning_items(code,revision,item_type,korean_text,meaning_vi,explanation,examples_json,status)
            VALUES(?,?,'HANGUL',?,?,?,?,?)
            """,code,revision,data.path("text").asString(),data.path("meaning").asString(),data.path("note").asString(),
            json.writeValueAsString(json.createObjectNode().put("word",data.path("word").asString()).put("sound",data.path("sound").asString())),status);
        Long id=jdbc.queryForObject("SELECT id FROM learning_items WHERE code=? AND revision=?",Long.class,code,revision);
        jdbc.update("INSERT INTO writing_templates(item_id,strokes_json) VALUES(?,?)",id,json.writeValueAsString(data.path("paths")));
    }
    private void saveLesson(String kind,String code,long collectionId,JsonNode data,String status){
        Integer revision=jdbc.queryForObject("SELECT COALESCE(MAX(revision),0)+1 FROM lessons WHERE code=?",Integer.class,code);
        jdbc.update("""
            INSERT INTO lessons(code,revision,collection_id,lesson_type,title,content_json,exam_group,duration_seconds,status)
            VALUES(?,?,?,?,?,?,?,?,?)
            """,code,revision,collectionId,kind.equals("topik")?"TOPIK":"SHADOWING",data.path("title").asString(),
            json.writeValueAsString(data),kind.equals("topik")?(data.path("level").asString().equals("TOPIK II")?"TOPIK_II":"TOPIK_I"):null,
            kind.equals("topik")?data.path("duration").asInt()*60:null,status);
        if(kind.equals("topik")){
            Long lesson=jdbc.queryForObject("SELECT id FROM lessons WHERE code=? AND revision=?",Long.class,code,revision);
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
    public record StoredCatalog(long revision,String records){}
}
