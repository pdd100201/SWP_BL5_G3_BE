package com.koreanlearning.api.features.studycollection.repository;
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
public class StudyCollectionRepository {
    // Resolve old lesson links to the latest published item with the same stable code/type.
    private static final String CURRENT_ITEMS = """
        FROM learning_items i WHERE i.status='PUBLISHED'
          AND i.revision=(SELECT MAX(x.revision) FROM learning_items x
            WHERE x.code=i.code AND x.item_type=i.item_type AND x.status='PUBLISHED')
          AND EXISTS(SELECT 1 FROM lesson_items li JOIN learning_items linked ON linked.id=li.item_id
            WHERE li.lesson_id=l.id AND linked.code=i.code AND linked.item_type=i.item_type)
        """;
    private static final String TOTAL_ITEMS = """
        CASE WHEN l.lesson_type='TOPIK' THEN
          (SELECT COUNT(*) FROM questions q WHERE q.lesson_id=l.id AND q.status='PUBLISHED')
        ELSE (SELECT COUNT(*)
        """ + CURRENT_ITEMS + ") END";
    private static final String MASTERED_ITEMS = "CASE WHEN l.lesson_type='TOPIK' THEN 0 ELSE (SELECT COUNT(*) " + CURRENT_ITEMS + """
          AND EXISTS(SELECT 1 FROM item_progress ip JOIN learning_items learned ON learned.id=ip.item_id
            WHERE ip.user_id=? AND ip.learning_status='MASTERED'
              AND learned.code=i.code AND learned.item_type=i.item_type
              AND NOT EXISTS(SELECT 1 FROM item_progress newer JOIN learning_items next_item ON next_item.id=newer.item_id
                WHERE newer.user_id=ip.user_id AND next_item.code=learned.code
                  AND next_item.item_type=learned.item_type AND next_item.revision>learned.revision))) END
        """;
    private static final String VISIBLE_COLLECTION = """
        (c.module_code NOT IN ('hangul','shadowing','topik') OR c.code<>CONCAT('managed-',c.module_code)
          OR EXISTS(SELECT 1 FROM lessons visible WHERE visible.collection_id=c.id AND visible.status='PUBLISHED'
            AND visible.revision=(SELECT MAX(x.revision) FROM lessons x
              WHERE x.code=visible.code AND x.status='PUBLISHED')))
        """;
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    private final AccountAccess accounts;
    private final JsonJdbc queries;
    public StudyCollectionRepository(JdbcTemplate jdbc, ObjectMapper json, AccountAccess accounts, JsonJdbc queries) {
        this.jdbc = jdbc; this.json = json; this.accounts = accounts; this.queries = queries;
    }
    public List<JsonNode> resources(String type) {
        return switch (type) {
            case "pronunciation-stage", "study-collection", "journey-stage" -> queries.query("""
                SELECT JSON_OBJECT('code',code,'title',title,'description',COALESCE(description,''),
                  'section',CASE module_code WHEN 'pronunciation' THEN 'PRONUNCIATION'
                    WHEN 'topik' THEN 'TOPIK' WHEN 'reading' THEN 'READING' ELSE 'TEXTBOOK' END,
                  'level',topik_band,'order',display_order)
                FROM learning_collections c WHERE status='PUBLISHED' AND
                """ + VISIBLE_COLLECTION + (type.equals("pronunciation-stage") ? " AND module_code='pronunciation'" : "")
                  + " ORDER BY display_order,id");
            case "pronunciation-lesson", "study-lesson" -> lessons(type);
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown collection type");
        };
    }
    private List<JsonNode> lessons(String type) {
        List<JsonNode> result = queries.query("""
            SELECT JSON_OBJECT('code',l.code,'title',l.title,'collectionCode',c.code,'stageCode',c.code,
              'sourceModule',c.module_code,'sourceCode',l.code,
              'prerequisiteLessonCode',COALESCE(p.code,''),
              'wordCount',
            """ + TOTAL_ITEMS + """
              ,
              'learnedCount',0)
            FROM lessons l JOIN learning_collections c ON c.id=l.collection_id
            LEFT JOIN lessons p ON p.id=l.prerequisite_lesson_id
            WHERE l.status='PUBLISHED' AND c.status='PUBLISHED'
              AND l.revision=(SELECT MAX(x.revision) FROM lessons x WHERE x.code=l.code AND x.status='PUBLISHED')
            """ + (type.equals("pronunciation-lesson") ? " AND l.lesson_type='PRONUNCIATION'" : "")
              + " ORDER BY l.display_order,l.id");
        return result;
    }

    public List<JsonNode> personalLessons(String user,String collectionCode) {
        long userId=accounts.userId(user);
        return queries.query("""
            SELECT JSON_OBJECT('id',CAST(s.id AS CHAR),'code',s.code,'title',s.title,
              'collectionCode',s.collection_code,'sourceModule',s.module_code,'sourceCode',s.code,
              'lessonType',s.lesson_type,'wordCount',s.total_items,
              'learnedCount',IF(s.completed,s.total_items,s.mastered_items),
              'status',CASE WHEN s.completed THEN 'COMPLETED'
                WHEN s.started OR s.mastered_items>0 THEN 'IN_PROGRESS' ELSE 'NOT_STARTED' END,
              'progressPercent',CASE WHEN s.total_items=0 THEN IF(s.completed,100,0)
                ELSE FLOOR(100*IF(s.completed,s.total_items,s.mastered_items)/s.total_items) END)
            FROM (
              SELECT l.id,l.code,l.title,l.lesson_type,c.code collection_code,c.module_code,l.display_order,
                """ + TOTAL_ITEMS + " total_items," + MASTERED_ITEMS + """
                mastered_items,
                (COALESCE(p.status='COMPLETED',FALSE) OR EXISTS(SELECT 1 FROM learning_attempts a
                  WHERE a.user_id=? AND a.lesson_id=l.id AND a.status='COMPLETED')) completed,
                (COALESCE(p.status='IN_PROGRESS',FALSE) OR EXISTS(SELECT 1 FROM learning_attempts a
                  WHERE a.user_id=? AND a.lesson_id=l.id AND a.status='IN_PROGRESS')) started
              FROM lessons l JOIN learning_collections c ON c.id=l.collection_id
              LEFT JOIN lesson_progress p ON p.lesson_id=l.id AND p.user_id=?
              WHERE l.status='PUBLISHED' AND c.status='PUBLISHED' AND (?='' OR c.code=?)
                AND l.revision=(SELECT MAX(x.revision) FROM lessons x WHERE x.code=l.code AND x.status='PUBLISHED')
            ) s ORDER BY s.display_order,s.id
            """,userId,userId,userId,userId,collectionCode,collectionCode);
    }

}
