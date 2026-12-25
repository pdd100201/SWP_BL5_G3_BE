package com.koreanlearning.api.features.contentmanagement.repository;

import com.koreanlearning.api.features.contentmanagement.dto.CatalogManagementDto.Item;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

/** SQL for staged management data and its normalized publication targets. */
@Repository
public class ExtendedContentManagementRepository {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;

    public ExtendedContentManagementRepository(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    public record State(long version, List<Item> items) {}

    public State load(String kind) {
        long version = jdbc.query("SELECT revision FROM extended_content_management WHERE kind=? AND code=''",
                (row, index) -> row.getLong(1), kind).stream().findFirst().orElse(0L);
        Map<String, JsonNode> published = published(kind);
        Map<String, JsonNode> drafts = new TreeMap<>();
        jdbc.query("SELECT code,draft_json FROM extended_content_management WHERE kind=? AND code<>'' ORDER BY code",
                (org.springframework.jdbc.core.RowCallbackHandler) row -> {
                    String value = row.getString("draft_json");
                    drafts.put(row.getString("code"), value == null ? null : json.readTree(value));
                }, kind);
        var codes = new TreeSet<>(published.keySet());
        codes.addAll(drafts.keySet());
        List<Item> items = new ArrayList<>();
        for (String code : codes) {
            JsonNode draft = drafts.get(code), live = published.get(code);
            // Metadata is permanent; an item without a public row remains a managed draft.
            items.add(new Item(code, live == null ? "DRAFT" : draft == null ? "PUBLISHED" : "PUBLISHED_WITH_DRAFT", draft, live));
        }
        return new State(version, items);
    }

    /** The sentinel serializes all mutations of one catalog, including its first write. */
    public long lock(String kind) {
        jdbc.update("""
            INSERT INTO extended_content_management(kind,code,revision) VALUES(?,'',0)
            ON DUPLICATE KEY UPDATE revision=extended_content_management.revision
            """, kind);
        return Objects.requireNonNull(jdbc.queryForObject(
                "SELECT revision FROM extended_content_management WHERE kind=? AND code='' FOR UPDATE", Long.class, kind));
    }

    public void stage(String kind, String id, JsonNode data) {
        jdbc.update("""
            INSERT INTO extended_content_management(kind,code,revision,draft_json) VALUES(?,?,1,?)
            ON DUPLICATE KEY UPDATE revision=extended_content_management.revision+1,draft_json=VALUES(draft_json)
            """, kind, id, data == null ? null : json.writeValueAsString(data));
    }

    public JsonNode draft(String kind, String id) {
        return jdbc.query("SELECT draft_json FROM extended_content_management WHERE kind=? AND code=?",
                (row, index) -> row.getString(1), kind, id).stream()
                .map(value -> value == null ? null : json.readTree(value)).findFirst().orElse(null);
    }

    public void clearDraft(String kind, String id) {
        jdbc.update("DELETE FROM extended_content_management WHERE kind=? AND code=?", kind, id);
    }

    public void delete(String kind, String id) {
        if (kind.equals("sounds")) {
            jdbc.update("DELETE li FROM lesson_items li JOIN learning_items i ON i.id=li.item_id WHERE i.code=?", id);
            jdbc.update("DELETE ip FROM item_progress ip JOIN learning_items i ON i.id=ip.item_id WHERE i.code=?", id);
            jdbc.update("DELETE FROM learning_items WHERE code=?", id);
        }
        if (kind.equals("grammar")) {
            jdbc.update("UPDATE learning_items SET status='HIDDEN' WHERE code=? AND item_type='GRAMMAR'", id);
        }
        if (kind.equals("pronunciation")) {
            // A pronunciation stage owns its lesson, questions/links and the
            // manually supplied sound rows created during publication. Remove
            // all revisions so the stage code can be imported again.
            // Learner history points to lessons and items by foreign key. Keep
            // attempt records, but detach the deleted lesson before removing
            // its progress and lesson rows.
            jdbc.update("UPDATE learning_attempts a JOIN lessons l ON l.id=a.lesson_id SET a.lesson_id=NULL WHERE l.code=? AND l.lesson_type='PRONUNCIATION'", id);
            jdbc.update("DELETE lp FROM lesson_progress lp JOIN lessons l ON l.id=lp.lesson_id WHERE l.code=? AND l.lesson_type='PRONUNCIATION'", id);
            jdbc.update("DELETE ip FROM item_progress ip JOIN learning_items i ON i.id=ip.item_id WHERE i.code LIKE CONCAT(?,'-sound-%') AND i.item_type='SOUND'", id);
            jdbc.update("DELETE qo FROM question_options qo JOIN questions q ON q.id=qo.question_id JOIN lessons l ON l.id=q.lesson_id WHERE l.code=? AND l.lesson_type='PRONUNCIATION'", id);
            jdbc.update("DELETE q FROM questions q JOIN lessons l ON l.id=q.lesson_id WHERE l.code=? AND l.lesson_type='PRONUNCIATION'", id);
            jdbc.update("DELETE li FROM lesson_items li JOIN lessons l ON l.id=li.lesson_id WHERE l.code=? AND l.lesson_type='PRONUNCIATION'", id);
            jdbc.update("DELETE FROM lessons WHERE code=? AND lesson_type='PRONUNCIATION'", id);
            jdbc.update("DELETE FROM learning_items WHERE code LIKE CONCAT(?,'-sound-%') AND item_type='SOUND'", id);
        }
        jdbc.update("DELETE FROM extended_content_management WHERE kind=? AND code=?", kind, id);
    }

    public void advance(String kind) {
        jdbc.update("UPDATE extended_content_management SET revision=revision+1 WHERE kind=? AND code=''", kind);
    }

    /** Reject collisions even with hidden history, so stable identifiers cannot be recycled. */
    public boolean reserved(String kind, String id) {
        String table = switch (kind) {
            case "grammar", "sounds" -> "learning_items";
            case "reading", "pronunciation" -> "lessons";
            case "blog" -> "blog_articles";
            case "tutors" -> "tutor_profiles";
            default -> "resource_links";
        };
        String column = kind.equals("blog") ? "slug" : "code";
        String existingSql = kind.equals("pronunciation")
                ? "SELECT " + column + " FROM " + table + " WHERE " + column + "=? AND lesson_type='PRONUNCIATION' AND status='PUBLISHED' FOR UPDATE"
                : kind.equals("grammar")
                ? "SELECT " + column + " FROM " + table + " WHERE " + column + "=? AND item_type='GRAMMAR' AND status='PUBLISHED' FOR UPDATE"
                : "SELECT " + column + " FROM " + table + " WHERE " + column + "=? FOR UPDATE";
        return !jdbc.queryForList(existingSql, id).isEmpty()
                || !jdbc.queryForList("SELECT code FROM extended_content_management WHERE kind=? AND code=?", kind, id).isEmpty();
    }

    public void publish(String kind, String id, JsonNode data) {
        switch (kind) {
            case "grammar", "sounds" -> publishItem(kind, id, data);
            case "pronunciation", "reading" -> publishLesson(kind, id, data);
            case "library", "books", "podcasts" -> publishResource(kind, id, data);
            case "blog" -> publishBlog(id, data);
            case "tutors" -> publishTutor(id, data);
            default -> throw new IllegalArgumentException("Unsupported catalog");
        }
    }

    public void hide(String kind, String id) {
        switch (kind) {
            case "grammar", "sounds" -> jdbc.update(
                    "UPDATE learning_items SET status='HIDDEN' WHERE code=? AND item_type=? AND status='PUBLISHED'", id, itemType(kind));
            case "reading", "pronunciation" -> {
                jdbc.update("""
                    UPDATE questions q JOIN lessons l ON l.id=q.lesson_id SET q.status='HIDDEN'
                    WHERE l.code=? AND l.lesson_type=? AND l.status='PUBLISHED' AND q.status='PUBLISHED'
                    """, id, lessonType(kind));
                jdbc.update("UPDATE lessons SET status='HIDDEN' WHERE code=? AND lesson_type=? AND status='PUBLISHED'", id, lessonType(kind));
            }
            case "blog" -> jdbc.update("UPDATE blog_articles SET status='HIDDEN' WHERE slug=? AND status='PUBLISHED'", id);
            case "tutors" -> jdbc.update("UPDATE tutor_profiles SET status='HIDDEN' WHERE code=? AND status='PUBLISHED'", id);
            default -> jdbc.update("UPDATE resource_links SET status='HIDDEN' WHERE code=? AND resource_type=? AND status='PUBLISHED'", id, resourceType(kind));
        }
    }

    private Map<String, JsonNode> published(String kind) {
        List<JsonNode> data = switch (kind) {
            case "grammar", "sounds" -> query("""
                SELECT JSON_OBJECT('code',i.code,'title',i.korean_text,'level',COALESCE(i.topik_band,1),'category',COALESCE(i.category,''),
                  'hangul',i.korean_text,'korean',i.korean_text,'meaning',COALESCE(i.meaning_vi,''),'meaningVi',COALESCE(i.meaning_vi,''),
                  'pattern',COALESCE(i.pattern_text,''),'explanation',COALESCE(i.explanation,''),'guidance',COALESCE(i.explanation,''),
                  'group',COALESCE(i.category,''),
                  'romanization',COALESCE(i.romanization,''),'audioUrl',i.audio_url,'examples',COALESCE(i.examples_json,JSON_ARRAY()))
                FROM learning_items i WHERE i.item_type=? AND i.status='PUBLISHED'
                  AND (? <> 'SOUND' OR i.code NOT LIKE '%-sound-%')
                  AND i.revision=(SELECT MAX(x.revision) FROM learning_items x WHERE x.code=i.code AND x.item_type=i.item_type AND x.status='PUBLISHED')
                ORDER BY i.code
                """, itemType(kind), itemType(kind));
            case "reading", "pronunciation" -> publishedLessons(kind);
            // Quan ly Thu vien > Dang cong bo: Doc tai lieu da cong bo de ghep voi ban nhap tren trang quan ly Thu vien.
            case "library" -> query("""
                SELECT JSON_OBJECT('code',code,'title',title,'description',description,'category',category,
                  'path',COALESCE(details_json->>'$.path',''),'url',COALESCE(source_url,''))
                FROM resource_links WHERE resource_type='LIBRARY' AND status='PUBLISHED' ORDER BY code
                """);
            case "books" -> query("""
                SELECT JSON_OBJECT('code',code,'title',title,'description',description,
                  'publisher',COALESCE(details_json->>'$.publisher',''),'seller',COALESCE(details_json->>'$.seller',''),'url',COALESCE(source_url,''))
                FROM resource_links WHERE resource_type='BOOK' AND status='PUBLISHED' ORDER BY code
                """);
            case "podcasts" -> query("""
                SELECT JSON_OBJECT('code',code,'title',title,'description',description,'channel',COALESCE(details_json->>'$.channel',''),
                  'platform',COALESCE(details_json->>'$.platform',''),'url',COALESCE(source_url,''),'videoId',COALESCE(details_json->>'$.videoId',''),
                  'publishedAt',DATE_FORMAT(published_at,'%Y-%m-%dT%H:%i:%s.%f'))
                FROM resource_links WHERE resource_type='PODCAST' AND status='PUBLISHED' ORDER BY code
                """);
            case "blog" -> query("""
                SELECT JSON_OBJECT('slug',slug,'title',title,'category',category,'preview',preview,
                  'cover',COALESCE(JSON_EXTRACT(cover_json,'$.decorations'),cover_json),
                  'coverImage',COALESCE(NULLIF(cover_image_url,''),JSON_UNQUOTE(JSON_EXTRACT(cover_json,'$.imageUrl')),''),
                  'sections',sections_json,'activity',IF(activity_path IS NULL OR activity_path='',NULL,JSON_OBJECT('path',activity_path,'label',activity_label)),
                  'publishedAt',DATE_FORMAT(published_at,'%Y-%m-%dT%H:%i:%s.%f'))
                FROM blog_articles WHERE status='PUBLISHED' ORDER BY slug
                """);
            case "tutors" -> query("""
                SELECT JSON_OBJECT('id',code,'name',display_name,'initials',initials,'credential',credential,'phone',phone,
                  'locations',locations_json,'subjects',subjects_json,'lesson',class_title,'description',class_description,'format',class_format)
                FROM tutor_profiles WHERE status='PUBLISHED' ORDER BY code
                """);
            default -> throw new IllegalArgumentException("Unsupported catalog");
        };
        Map<String, JsonNode> result = new TreeMap<>();
        String key = kind.equals("blog") ? "slug" : kind.equals("tutors") ? "id" : "code";
        for (JsonNode row : data) {
            String id = row.path(key).asString();
            // Reading's management payload has no code field; its ID lives in the envelope.
            if (kind.equals("reading")) ((ObjectNode) row).remove("code");
            result.put(id, row);
        }
        return result;
    }

    private List<JsonNode> publishedLessons(String kind) {
        List<JsonNode> rows = query("""
            SELECT JSON_OBJECT('code',l.code,'title',l.title,'collectionCode',c.code,'collectionTitle',c.title,
              'korean',COALESCE(l.korean_text,''),'translation',COALESCE(l.translation_text,''),
              'grammarCode',COALESCE(l.content_json->>'$.grammarCode',''),
              'grammarCodes',COALESCE(JSON_EXTRACT(l.content_json,'$.grammarCodes'),JSON_ARRAY()),
              'grammarItems',COALESCE(JSON_EXTRACT(l.content_json,'$.grammarItems'),JSON_ARRAY()),
              'grammarNote',COALESCE(l.content_json->>'$.grammarNote',''),
              'level',COALESCE(CAST(l.content_json->>'$.level' AS UNSIGNED),c.topik_band),
              'displayOrder',l.display_order,'description',COALESCE(l.content_json->>'$.description',''),
              'lessonId',l.id)
            FROM lessons l JOIN learning_collections c ON c.id=l.collection_id
            WHERE l.lesson_type=? AND l.status='PUBLISHED'
              AND l.revision=(SELECT MAX(x.revision) FROM lessons x WHERE x.code=l.code AND x.status='PUBLISHED')
            ORDER BY l.code
            """, lessonType(kind));
        for (JsonNode row : rows) {
            ObjectNode data = (ObjectNode) row;
            long lessonId = data.path("lessonId").asLong();
            data.remove("lessonId");
            if (kind.equals("pronunciation")) {
                data.remove("korean");
                data.remove("translation");
                data.set("soundCodes", json.valueToTree(jdbc.queryForList("""
                    SELECT i.code FROM lesson_items li JOIN learning_items i ON i.id=li.item_id
                    WHERE li.lesson_id=? AND i.item_type='SOUND' ORDER BY li.display_order,i.code
                    """, String.class, lessonId)));
                data.set("sounds", json.valueToTree(query("""
                    SELECT JSON_OBJECT('hangul',i.korean_text,
                      'romanization',COALESCE(i.romanization,''),
                      'guidance',COALESCE(i.explanation,''))
                    FROM lesson_items li JOIN learning_items i ON i.id=li.item_id
                    WHERE li.lesson_id=? AND i.item_type='SOUND' ORDER BY li.display_order,i.code
                    """, lessonId)));
            } else {
                List<JsonNode> questions = query("""
                    SELECT JSON_OBJECT('questionId',q.id,'prompt',q.prompt,'explanation',COALESCE(q.explanation,''))
                    FROM questions q WHERE q.lesson_id=? AND q.question_type='READING_CHOICE' AND q.status='PUBLISHED'
                      AND q.revision=(SELECT MAX(x.revision) FROM questions x WHERE x.code=q.code AND x.status='PUBLISHED')
                    ORDER BY q.display_order,q.id
                    """, lessonId);
                for (JsonNode question : questions) {
                    List<JsonNode> options = query("SELECT JSON_OBJECT('text',option_text,'correct',is_correct) FROM question_options WHERE question_id=? ORDER BY display_order,id",
                            question.path("questionId").asLong());
                    ObjectNode q = (ObjectNode) question;
                    q.remove("questionId");
                    q.set("options", json.valueToTree(options.stream().map(n -> n.path("text").asString()).toList()));
                    int correct = -1;
                    for (int index = 0; index < options.size(); index++) if (options.get(index).path("correct").asInt() == 1) correct = index;
                    q.put("correct", correct);
                }
                data.set("questions", json.valueToTree(questions));
            }
        }
        return rows;
    }

    private void publishItem(String kind, String id, JsonNode data) {
        String type = itemType(kind);
        matchingType("learning_items", "item_type", id, type);
        int revision = nextRevision("learning_items", id);
        hide(kind, id);
        // New item IDs deliberately start with no item_progress links.
        jdbc.update("""
            INSERT INTO learning_items(code,revision,item_type,korean_text,meaning_vi,topik_band,category,pattern_text,explanation,romanization,audio_url,examples_json,status)
            VALUES(?,?,?,?,?,?,?,?,?,?,?,?,'PUBLISHED')
            """, id, revision, type, text(data, "hangul"), kind.equals("sounds") ? text(data, "meaning") : "", data.path("level").asInt(1),
                kind.equals("sounds") ? text(data, "group") : text(data, "category"),
                kind.equals("sounds") ? "" : text(data, "pattern"),
                kind.equals("sounds") ? "" : text(data, "explanation"),
                text(data, "romanization"), nullableText(data, "audioUrl"), json.writeValueAsString(data.path("examples")));
    }

    private void publishLesson(String kind, String id, JsonNode data) {
        matchingType("lessons", "lesson_type", id, lessonType(kind));
        long collection = collection(kind, data);
        List<Long> sounds = new ArrayList<>();
        if (kind.equals("pronunciation") && !data.has("sounds")) {
            // Lock in stable code order, independent of the requested display order.
            Map<String, Long> ids = new TreeMap<>();
            for (JsonNode code : data.path("soundCodes")) ids.put(code.asString(), null);
            for (String code : ids.keySet()) {
                Long sound = jdbc.query("""
                    SELECT id FROM learning_items WHERE code=? AND item_type='SOUND' AND status='PUBLISHED'
                    ORDER BY revision DESC LIMIT 1 FOR SHARE
                    """, (row, index) -> row.getLong(1), code).stream().findFirst()
                        .orElseThrow(() -> conflict("Sound must be published: " + code));
                ids.put(code, sound);
            }
            for (JsonNode code : data.path("soundCodes")) sounds.add(ids.get(code.asString()));
        } else if (kind.equals("pronunciation")) {
            // Pronunciation stages may own their sounds directly. Materialize
            // those sounds before linking them to the published lesson.
            int soundNumber = 0;
            for (JsonNode sound : data.path("sounds")) {
                String soundCode = id + "-sound-" + (++soundNumber);
                int soundRevision = nextRevision("learning_items", soundCode);
                jdbc.update("UPDATE learning_items SET status='HIDDEN' WHERE code=? AND item_type='SOUND' AND status='PUBLISHED'", soundCode);
                jdbc.update("""
                    INSERT INTO learning_items(code,revision,item_type,korean_text,meaning_vi,topik_band,category,pattern_text,explanation,romanization,audio_url,examples_json,status)
                    VALUES(?,?,?,?,?,?,?,?,?,?,?,?,'PUBLISHED')
                    """, soundCode, soundRevision, "SOUND", text(sound, "hangul"), "", 1,
                        "pronunciation", "", text(sound, "guidance"), text(sound, "romanization"), null,
                        json.writeValueAsString(json.createArrayNode()));
                Long soundId = Objects.requireNonNull(jdbc.queryForObject(
                        "SELECT id FROM learning_items WHERE code=? AND revision=?", Long.class, soundCode, soundRevision));
                sounds.add(soundId);
            }
        }
        int revision = nextRevision("lessons", id);
        List<Map<String, Object>> previous = jdbc.queryForList(
                "SELECT display_order,prerequisite_lesson_id FROM lessons WHERE code=? ORDER BY revision DESC LIMIT 1", id);
        Object order = kind.equals("pronunciation") ? data.path("displayOrder").asInt() : previous.isEmpty() ? 0 : previous.getFirst().get("display_order");
        Object prerequisite = previous.isEmpty() ? null : previous.getFirst().get("prerequisite_lesson_id");
        hide(kind, id);
        jdbc.update("""
            INSERT INTO lessons(code,revision,collection_id,lesson_type,title,description,korean_text,translation_text,content_json,display_order,prerequisite_lesson_id,status)
            VALUES(?,?,?,?,?,?,?,?,?,?,?,'PUBLISHED')
            """, id, revision, collection, lessonType(kind), text(data, "title"), text(data, "description"), text(data, "korean"), text(data, "translation"),
                json.writeValueAsString(data), order, prerequisite);
        long lesson = Objects.requireNonNull(jdbc.queryForObject("SELECT id FROM lessons WHERE code=? AND revision=?", Long.class, id, revision));
        int display = 0;
        for (Long sound : sounds) jdbc.update("INSERT INTO lesson_items(lesson_id,item_id,display_order,`required`) VALUES(?,?,?,TRUE)", lesson, sound, display++);
        if (kind.equals("reading")) {
            int number = 0;
            for (JsonNode q : data.path("questions")) {
                String code = "reading-" + lesson + "-" + (++number);
                jdbc.update("""
                    INSERT INTO questions(code,lesson_id,question_type,section_code,prompt,explanation,display_order,status)
                    VALUES(?,?,'READING_CHOICE','READING',?,?,?,'PUBLISHED')
                    """, code, lesson, text(q, "prompt"), text(q, "explanation"), number);
                long question = Objects.requireNonNull(jdbc.queryForObject("SELECT id FROM questions WHERE code=? AND revision=1", Long.class, code));
                int option = 0;
                for (JsonNode value : q.path("options")) {
                    jdbc.update("INSERT INTO question_options(question_id,option_text,display_order,is_correct) VALUES(?,?,?,?)",
                            question, value.asString(), option, option == q.path("correct").asInt());
                    option++;
                }
            }
        }
    }

    private long collection(String kind, JsonNode data) {
        String code = text(data, "collectionCode");
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT id,module_code,status FROM learning_collections WHERE code=? FOR SHARE", code);
        if (rows.isEmpty() && (kind.equals("reading") || kind.equals("pronunciation"))) {
            jdbc.update("INSERT INTO learning_collections(code,module_code,title,description,display_order,status) VALUES(?,?,?,?,?,'PUBLISHED')", code, kind, text(data, "collectionTitle"), text(data, "description"), kind.equals("pronunciation") ? data.path("displayOrder").asInt() : 0);
            return Objects.requireNonNull(jdbc.queryForObject("SELECT id FROM learning_collections WHERE code=?", Long.class, code));
        }
        if (rows.isEmpty() || !kind.equals(rows.getFirst().get("module_code")) || !"PUBLISHED".equals(rows.getFirst().get("status"))) {
            throw conflict("Collection must be published in module " + kind);
        }
        return ((Number) rows.getFirst().get("id")).longValue();
    }

    // Thu vien > Cong bo / Mo tai lieu: Khi cong bo, luu duong dan noi bo trong details_json va lien ket ngoai trong source_url.
    private void publishResource(String kind, String id, JsonNode data) {
        matchingType("resource_links", "resource_type", id, resourceType(kind));
        ObjectNode details = json.createObjectNode();
        List<String> fields = switch (kind) {
            case "library" -> List.of("path");
            case "books" -> List.of("publisher", "seller");
            default -> List.of("channel", "platform", "videoId");
        };
        for (String field : fields) details.put(field, text(data, field));
        // Them moi hoac cap nhat tai lieu cung ma va dat trang thai PUBLISHED.
        jdbc.update("""
            INSERT INTO resource_links(code,resource_type,title,description,category,source_url,details_json,published_at,status)
            VALUES(?,?,?,?,?,?,?,?,'PUBLISHED') ON DUPLICATE KEY UPDATE title=VALUES(title),description=VALUES(description),
              category=VALUES(category),source_url=VALUES(source_url),details_json=VALUES(details_json),published_at=VALUES(published_at),status='PUBLISHED'
            """, id, resourceType(kind), text(data, "title"), text(data, "description"), text(data, "category"),
                text(data, "url"), json.writeValueAsString(details), timestamp(data));
    }

    private void publishBlog(String id, JsonNode data) {
        JsonNode activity = data.path("activity");
        jdbc.update("""
            INSERT INTO blog_articles(slug,title,category,preview,cover_json,cover_image_url,sections_json,activity_path,activity_label,published_at,status)
            VALUES(?,?,?,?,?,?,?,?,?,?,'PUBLISHED') ON DUPLICATE KEY UPDATE title=VALUES(title),category=VALUES(category),preview=VALUES(preview),
              cover_json=VALUES(cover_json),cover_image_url=VALUES(cover_image_url),sections_json=VALUES(sections_json),activity_path=VALUES(activity_path),
              activity_label=VALUES(activity_label),published_at=VALUES(published_at),status='PUBLISHED'
            """, id, text(data, "title"), text(data, "category"), text(data, "preview"), json.writeValueAsString(data.path("cover")), text(data, "coverImage"),
                json.writeValueAsString(data.path("sections")), activity.isNull() ? null : text(activity, "path"),
                activity.isNull() ? null : text(activity, "label"), timestamp(data));
    }

    private void publishTutor(String id, JsonNode data) {
        jdbc.update("""
            INSERT INTO tutor_profiles(code,display_name,initials,credential,phone,locations_json,subjects_json,class_title,class_description,class_format,status)
            VALUES(?,?,?,?,?,?,?,?,?,?,'PUBLISHED') ON DUPLICATE KEY UPDATE display_name=VALUES(display_name),initials=VALUES(initials),
              credential=VALUES(credential),phone=VALUES(phone),locations_json=VALUES(locations_json),subjects_json=VALUES(subjects_json),
              class_title=VALUES(class_title),class_description=VALUES(class_description),class_format=VALUES(class_format),status='PUBLISHED'
            """, id, text(data, "name"), text(data, "initials"), text(data, "credential"), text(data, "phone"), json.writeValueAsString(data.path("locations")),
                json.writeValueAsString(data.path("subjects")), text(data, "lesson"), text(data, "description"), text(data, "format"));
    }

    private void matchingType(String table, String column, String id, String type) {
        List<String> types = jdbc.queryForList("SELECT " + column + " FROM " + table + " WHERE code=? FOR UPDATE", String.class, id);
        if (types.stream().anyMatch(value -> !type.equals(value))) throw conflict("Code belongs to another content type");
    }

    private int nextRevision(String table, String code) {
        return Objects.requireNonNull(jdbc.queryForObject("SELECT COALESCE(MAX(revision),0)+1 FROM " + table + " WHERE code=?", Integer.class, code));
    }

    private List<JsonNode> query(String sql, Object... arguments) {
        return jdbc.query(sql, (row, index) -> json.readTree(row.getString(1)), arguments);
    }

    private static String text(JsonNode data, String field) { return data.path(field).asString(""); }
    private static String nullableText(JsonNode data, String field) { return data.path(field).isNull() ? null : text(data, field); }
    private static Timestamp timestamp(JsonNode data) {
        return !data.hasNonNull("publishedAt") ? null : Timestamp.valueOf(LocalDateTime.parse(text(data, "publishedAt")));
    }
    private static String itemType(String kind) { return kind.equals("grammar") ? "GRAMMAR" : "SOUND"; }
    private static String lessonType(String kind) { return kind.equals("reading") ? "READING" : "PRONUNCIATION"; }
    private static String resourceType(String kind) {
        return switch (kind) { case "library" -> "LIBRARY"; case "books" -> "BOOK"; case "podcasts" -> "PODCAST"; default -> throw new IllegalArgumentException("Unsupported resource kind"); };
    }
    private static ResponseStatusException conflict(String reason) { return new ResponseStatusException(HttpStatus.CONFLICT, reason); }
}
