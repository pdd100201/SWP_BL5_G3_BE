package com.koreanlearning.api.features.collectible.repository;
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
public class CollectibleRepository {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    private final AccountAccess accounts;
    private final JsonJdbc queries;
    public CollectibleRepository(JdbcTemplate jdbc, ObjectMapper json, AccountAccess accounts, JsonJdbc queries) {
        this.jdbc = jdbc; this.json = json; this.accounts = accounts; this.queries = queries;
    }
    // Lay cac muc da bat va cong bo theo loai, uu tien thu tu quan tri vien da dat.
    public List<JsonNode> resources(String type) {
        return switch (type) {
            case "postcard", "sticker", "achievement-badge" -> queries.query("""
                SELECT JSON_OBJECT('code',code,'title',title,'description',COALESCE(description,''),
                  'requirement',COALESCE(description,''),'imageUrl',COALESCE(image_url,''),
                  'iconUrl',COALESCE(image_url,''),'target',CAST(COALESCE(JSON_EXTRACT(condition_json,'$.target'),'1') AS JSON),
                  'metric',COALESCE(JSON_UNQUOTE(JSON_EXTRACT(condition_json,'$.metric')),'xp'))
                FROM rewards WHERE enabled=TRUE AND is_draft=FALSE AND reward_type=? ORDER BY display_order,id
                """, type.equals("postcard") ? "POSTCARD" : type.equals("sticker") ? "STICKER" : "BADGE");
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        };
    }
    // Kiem tra hoc vien da mo khoa ma phan thuong nay hay chua.
    public Optional<JsonNode> find(String owner, String type, String code) {
        long uid = accounts.userId(owner);
        if (Set.of("earned-badge", "postcard", "sticker").contains(type)) return queries.query("""
            SELECT JSON_OBJECT('unlocked',TRUE) FROM user_rewards u JOIN rewards r ON r.id=u.reward_id
            WHERE u.user_id=? AND r.code=?
            """, uid, code).stream().findFirst();
        return Optional.empty();
    }

    // Buu thiep / Sticker / Huy hieu thu thap: Khi mo bo suu tap, ghi nhan muc du dieu kien roi doc lai trang thai mo khoa. So luot duoc dem tich luy.
    public List<JsonNode> forUser(String owner,String type) {
        String rewardType=switch(type) {
            case "postcard" -> "POSTCARD";
            case "sticker" -> "STICKER";
            case "achievement-badge" -> "BADGE";
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Unknown collectible type");
        };
        long userId = accounts.userId(owner);
        // Dieu kien nhan thuong Sticker va Buu thiep: dem luot tich luy, ghi muc du dieu kien vao user_rewards.
        jdbc.update("""
            INSERT IGNORE INTO user_rewards(user_id,reward_id)
            SELECT ?,r.id FROM rewards r
            WHERE r.enabled=TRUE AND r.is_draft=FALSE AND r.reward_type=?
              AND (r.available_month IS NULL OR DATE_FORMAT(r.available_month,'%Y-%m')=DATE_FORMAT(CURRENT_DATE(),'%Y-%m'))
              AND (
                JSON_UNQUOTE(JSON_EXTRACT(r.condition_json,'$.metric'))='none'
                OR (JSON_UNQUOTE(JSON_EXTRACT(r.condition_json,'$.metric')) IN
                      ('writing','reading','shadowing','topik','grammar','recognition','pronunciation')
                  AND CAST(JSON_UNQUOTE(JSON_EXTRACT(r.condition_json,'$.target')) AS UNSIGNED)>0
                  AND (CASE WHEN JSON_UNQUOTE(JSON_EXTRACT(r.condition_json,'$.metric'))='topik'
                    THEN (SELECT COUNT(*) FROM learning_attempts a WHERE a.user_id=? AND a.attempt_type='TOPIK' AND a.status='COMPLETED')
                    ELSE (SELECT COUNT(*) FROM learning_events e WHERE e.user_id=?
                      AND e.event_type=JSON_UNQUOTE(JSON_EXTRACT(r.condition_json,'$.metric')))
                  END)>=CAST(JSON_UNQUOTE(JSON_EXTRACT(r.condition_json,'$.target')) AS UNSIGNED))
              )
            """, userId, rewardType, userId, userId);
        // Ten Sticker (vi du Vui ve len, Ban lam tot lam) lay tu rewards.title. Anh lay tu image_url.
        return queries.query("""
            SELECT JSON_OBJECT('code',r.code,'title',r.title,'korean',COALESCE(r.korean_quote,''),'description',COALESCE(r.description,''),
              'requirement',COALESCE(r.description,''),'imageUrl',COALESCE(r.image_url,''),
              'iconUrl',COALESCE(r.image_url,''),'target',CAST(COALESCE(JSON_EXTRACT(r.condition_json,'$.target'),'1') AS JSON),
              'metric',COALESCE(JSON_UNQUOTE(JSON_EXTRACT(r.condition_json,'$.metric')),'xp'),
              'current',CASE WHEN JSON_UNQUOTE(JSON_EXTRACT(r.condition_json,'$.metric'))='topik'
                THEN (SELECT COUNT(*) FROM learning_attempts a WHERE a.user_id=? AND a.attempt_type='TOPIK' AND a.status='COMPLETED')
                WHEN JSON_UNQUOTE(JSON_EXTRACT(r.condition_json,'$.metric')) IN
                  ('writing','reading','shadowing','grammar','recognition','pronunciation')
                THEN (SELECT COUNT(*) FROM learning_events e WHERE e.user_id=?
                  AND e.event_type=JSON_UNQUOTE(JSON_EXTRACT(r.condition_json,'$.metric')))
                ELSE 0 END,
              'unlocked',u.user_id IS NOT NULL)
            FROM rewards r LEFT JOIN user_rewards u ON u.reward_id=r.id AND u.user_id=?
            WHERE r.enabled=TRUE AND r.is_draft=FALSE AND r.reward_type=?
              AND (r.available_month IS NULL OR DATE_FORMAT(r.available_month,'%Y-%m')=DATE_FORMAT(CURRENT_DATE(),'%Y-%m'))
            ORDER BY r.display_order,r.id
            """,userId,userId,userId,rewardType);
    }

}
