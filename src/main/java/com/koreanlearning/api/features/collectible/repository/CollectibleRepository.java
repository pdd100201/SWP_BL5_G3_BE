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
    public List<JsonNode> resources(String type) {
        return switch (type) {
            case "postcard", "sticker", "achievement-badge" -> queries.query("""
                SELECT JSON_OBJECT('code',code,'title',title,'description',COALESCE(description,''),
                  'requirement',COALESCE(description,''),'imageUrl',COALESCE(image_url,''),
                  'iconUrl',COALESCE(image_url,''),'target',COALESCE(JSON_EXTRACT(condition_json,'$.target'),1),
                  'metric',COALESCE(JSON_UNQUOTE(JSON_EXTRACT(condition_json,'$.metric')),'xp'))
                FROM rewards WHERE enabled=TRUE AND reward_type=? ORDER BY display_order,id
                """, type.equals("postcard") ? "POSTCARD" : type.equals("sticker") ? "STICKER" : "BADGE");
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        };
    }
    public Optional<JsonNode> find(String owner, String type, String code) {
        long uid = accounts.userId(owner);
        if (Set.of("earned-badge", "postcard", "sticker").contains(type)) return queries.query("""
            SELECT JSON_OBJECT('unlocked',TRUE) FROM user_rewards u JOIN rewards r ON r.id=u.reward_id
            WHERE u.user_id=? AND r.code=?
            """, uid, code).stream().findFirst();
        return Optional.empty();
    }

}
