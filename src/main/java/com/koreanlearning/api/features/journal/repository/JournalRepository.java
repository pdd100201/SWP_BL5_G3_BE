package com.koreanlearning.api.features.journal.repository;

import com.koreanlearning.api.features.account.api.AccountAccess;
import com.koreanlearning.api.platform.persistence.JsonJdbc;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

@Repository
public class JournalRepository {
    private static final String SELECT_ENTRY = """
        SELECT JSON_OBJECT('id',id,'title',title,'content',content,'mood',COALESCE(mood,''),
          'koreanText',COALESCE(korean_text,''),'date',CAST(entry_date AS CHAR),
          'createdAt',DATE_FORMAT(created_at,'%Y-%m-%dT%H:%i:%s.%fZ'),
          'updatedAt',DATE_FORMAT(updated_at,'%Y-%m-%dT%H:%i:%s.%fZ'))
        FROM journal_entries
        """;
    private final JdbcTemplate jdbc;
    private final AccountAccess accounts;
    private final JsonJdbc queries;

    public JournalRepository(JdbcTemplate jdbc, AccountAccess accounts, JsonJdbc queries) {
        this.jdbc = jdbc;
        this.accounts = accounts;
        this.queries = queries;
    }

    // Tim kiem nhat ky / Loc theo thang / Loc theo cam xuc: Tim trong tieu de, noi dung va cau tieng Han. Loc theo ngay ghi chu, khong theo ngay tao.
    public List<JsonNode> search(String owner, String query, String month, String mood, int page, int size) {
        return queries.query(SELECT_ENTRY + """
            WHERE user_id=? AND (INSTR(LOWER(title),LOWER(?))>0 OR INSTR(LOWER(content),LOWER(?))>0
              OR INSTR(LOWER(COALESCE(korean_text,'')),LOWER(?))>0)
              AND (?='' OR DATE_FORMAT(entry_date,'%Y-%m')=?) AND (?='' OR mood=?)
            ORDER BY entry_date DESC,updated_at DESC,id LIMIT ? OFFSET ?
            """, accounts.userId(owner), query, query, query, month, month, mood, mood, size, (long) page * size);
    }

    // Nhat ky ngay > XP hom nay / Muc tieu: Doi tai khoan sang user_id mot lan de dung cho cac thong ke trong ngay.
    public ObjectNode daily(String owner, String date, ObjectMapper json) {
        long userId = accounts.userId(owner);
        ObjectNode result = json.createObjectNode().put("date", date).put("dailyGoalXp", 150);
        // Cong XP da ghi nhan cua dung hoc vien trong ngay. Neu khong co su kien thi tra 0.
        Integer xp = jdbc.queryForObject("SELECT COALESCE(SUM(xp),0) FROM learning_events WHERE user_id=? AND activity_date=?", Integer.class, userId, date);
        result.put("totalXp", xp == null ? 0 : xp);
        // Hoat dong trong ngay / Bai luyen & thi: lay tung su kien va XP theo thu tu phat sinh.
        result.set("practiceSessions", json.valueToTree(queries.query("""
            SELECT JSON_OBJECT('id',CAST(e.id AS CHAR),'module',e.event_type,
              'title',CASE WHEN e.event_type='writing' THEN CONCAT('Luyện viết chữ ',COALESCE(JSON_UNQUOTE(JSON_EXTRACT(a.content_snapshot_json,'$.letter')),'Hangul'))
                WHEN e.event_type='topik' THEN 'Bài kiểm tra TOPIK' ELSE CONCAT('Hoàn thành ',e.event_type) END,
              'summary',CASE WHEN e.event_type='writing' THEN CONCAT('Chữ ',COALESCE(JSON_UNQUOTE(JSON_EXTRACT(a.content_snapshot_json,'$.letter')),'Hangul'),' · ',e.xp,' XP')
                ELSE CONCAT('Hoàn thành hoạt động · ',e.xp,' XP') END,'xp',e.xp)
            FROM learning_events e LEFT JOIN learning_attempts a ON a.id=e.attempt_id
            WHERE e.user_id=? AND e.activity_date=? ORDER BY e.occurred_at,e.id
            """, userId, date)));
        result.set("quizzes", json.createArrayNode());
        // Chu da hoc / Chu da luyen: Gom cac luot viet cung mot chu thanh mot dong va cong XP cua cac luot do.
        result.set("learnedLetters", json.valueToTree(queries.query("""
            SELECT JSON_OBJECT('char',learned.letter,'xp',SUM(learned.xp))
            FROM (
              SELECT JSON_UNQUOTE(JSON_EXTRACT(a.content_snapshot_json,'$.letter')) AS letter,
                e.xp,e.occurred_at
              FROM learning_events e JOIN learning_attempts a ON a.id=e.attempt_id
              WHERE e.user_id=? AND e.activity_date=? AND e.event_type='writing'
                AND JSON_EXTRACT(a.content_snapshot_json,'$.letter') IS NOT NULL
            ) learned
            GROUP BY learned.letter ORDER BY MIN(learned.occurred_at)
            """, userId, date)));
        // Phan thuong ngay / Da nhan hom nay: Loc theo ngay mo khoa thuc te trong user_rewards, chi tinh buu thiep va sticker.
        result.set("rewardsEarned", json.valueToTree(queries.query("""
            SELECT JSON_OBJECT('code',r.code,'name',r.title,'type',LOWER(r.reward_type),'unlockedAt',u.unlocked_at)
            FROM user_rewards u JOIN rewards r ON r.id=u.reward_id
            WHERE u.user_id=? AND DATE(u.unlocked_at)=? AND r.reward_type IN ('POSTCARD','STICKER')
            ORDER BY u.unlocked_at
            """, userId, date)));
        // Dieu kien nhan thuong: Doc metric va target de tao mo ta. Viec cap thuong nam trong CollectibleRepository.forUser.
        result.set("rewardRules", json.valueToTree(jdbc.query("""
            SELECT LOWER(reward_type) type, title,
              COALESCE(JSON_UNQUOTE(JSON_EXTRACT(condition_json,'$.metric')),'none') metric,
              CAST(COALESCE(JSON_UNQUOTE(JSON_EXTRACT(condition_json,'$.target')),'0') AS UNSIGNED) target
            FROM rewards
            WHERE reward_type IN ('POSTCARD','STICKER') AND enabled=TRUE AND is_draft=FALSE
            ORDER BY reward_type, display_order, id
            """, (row, index) -> {
                String type = row.getString("type");
                String metric = row.getString("metric");
                int target = row.getInt("target");
                String condition = switch (metric) {
                    case "writing" -> "Luyện viết " + target + " chữ trong ngày";
                    case "reading" -> "Hoàn thành " + target + " bài đọc trong ngày";
                    case "recognition" -> "Hoàn thành " + target + " lượt nhận diện trong ngày";
                    case "pronunciation" -> "Hoàn thành " + target + " lượt phát âm trong ngày";
                    case "shadowing" -> "Hoàn thành " + target + " lượt Shadowing trong ngày";
                    case "topik" -> "Hoàn thành " + target + " đề TOPIK trong ngày";
                    case "grammar" -> "Hoàn thành " + target + " bài Ngữ pháp trong ngày";
                    default -> "Đạt " + target + " XP trong ngày";
                };
                return java.util.Map.of("type", type, "title", row.getString("title"), "condition", condition, "target", target);
            })));
        return result;
    }

    // Tong hop su kien tu ngay bat dau den het ngay thu bay.
    public ObjectNode week(String owner, String start, ObjectMapper json) {
        long userId = accounts.userId(owner);
        ObjectNode result = json.createObjectNode().put("start", start);
        result.set("days", json.valueToTree(queries.query("""
            SELECT JSON_OBJECT('date',CAST(activity_date AS CHAR),'totalXp',SUM(xp),'hasActivity',COUNT(*)>0)
            FROM learning_events WHERE user_id=? AND activity_date BETWEEN ? AND DATE_ADD(?,INTERVAL 6 DAY)
            GROUP BY activity_date ORDER BY activity_date
            """, userId, start, start)));
        return result;
    }

    // Ghi chu tay > Trang truoc / Trang sau: Dem voi cung dieu kien nhu search nhung khong gioi han so dong cua mot trang.
    public long count(String owner, String query, String month, String mood) {
        return jdbc.queryForObject("""
            SELECT COUNT(*) FROM journal_entries
            WHERE user_id=? AND (INSTR(LOWER(title),LOWER(?))>0 OR INSTR(LOWER(content),LOWER(?))>0
              OR INSTR(LOWER(COALESCE(korean_text,'')),LOWER(?))>0)
              AND (?='' OR DATE_FORMAT(entry_date,'%Y-%m')=?) AND (?='' OR mood=?)
            """, Long.class, accounts.userId(owner), query, query, query, month, month, mood, mood);
    }

    // Lay toan bo ghi chu cua chu tai khoan theo lan sua gan nhat.
    public List<JsonNode> documents(String owner, String type) {
        requireJournal(type);
        return queries.query(SELECT_ENTRY + " WHERE user_id=? ORDER BY updated_at DESC,id", accounts.userId(owner));
    }

    // Kiem tra dong thoi ma ghi chu va chu so huu. Khong khop thi tra 404.
    public JsonNode get(String owner, String type, String id) {
        requireJournal(type);
        return queries.query(SELECT_ENTRY + " WHERE user_id=? AND id=?", accounts.userId(owner), id).stream()
                .findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    // Loi goi khong truyen co create mac dinh di vao nhanh cap nhat.
    public JsonNode save(String owner, String type, String id, JsonNode data) {
        return save(owner, type, id, data, false);
    }

    // Ghi chu tay > Luu nhat ky / Luu thay doi: Dung ma tai khoan tu phien thay vi nhan user_id tu du lieu form.
    public JsonNode save(String owner, String type, String id, JsonNode data, boolean create) {
        requireJournal(type);
        long userId = accounts.userId(owner);
        // Tao moi gan ca hai moc thoi gian. Khi sua chi doi updated_at va du lieu tren form.
        if (create) {
            jdbc.update("""
                INSERT INTO journal_entries(id,user_id,title,content,mood,korean_text,entry_date,created_at,updated_at)
                VALUES(?,?,?,?,?,?,?,UTC_TIMESTAMP(6),UTC_TIMESTAMP(6))
                """, id, userId, data.path("title").asString(), data.path("content").asString(),
                data.path("mood").asString(), data.path("koreanText").asString(), data.path("date").asString());
        } else {
            int updated = jdbc.update("""
                UPDATE journal_entries SET title=?,content=?,mood=?,korean_text=?,entry_date=?,updated_at=UTC_TIMESTAMP(6)
                WHERE id=? AND user_id=?
                """, data.path("title").asString(), data.path("content").asString(),
                data.path("mood").asString(), data.path("koreanText").asString(), data.path("date").asString(), id, userId);
            if (updated == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return get(owner, type, id);
    }

    // Ghi chu tay > Xoa bai nhat ky nay?: Xoa han ghi chu theo ca ma va chu so huu. Khong tim thay thi tra 404.
    public void delete(String owner, String type, String id) {
        requireJournal(type);
        if (jdbc.update("DELETE FROM journal_entries WHERE user_id=? AND id=?", accounts.userId(owner), id) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    // Tu choi loai tai lieu khac truoc khi truy cap bang journal_entries.
    private void requireJournal(String type) {
        if (!"journal".equals(type)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
    }
}
