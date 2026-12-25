package com.koreanlearning.api.features.collectible.controller;

import java.util.Map;
import java.util.Set;
import java.time.LocalDate;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@RestController
@RequestMapping("/api/v1/management/rewards")
public class RewardManagementController {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;

    public RewardManagementController(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    @GetMapping
    // Quan ly bo suu tap > Huy hieu / Buu thiep / Sticker: Loai phan thuong gioi han pham vi dem va truy van cua tung tab.
    public Map<String, Object> list(@RequestParam(defaultValue = "POSTCARD") String type,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        String rewardType = type(type);
        if (page < 0 || size < 1 || size > 100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid page");
        // Dem theo loai phan thuong. Truy van ben duoi dung LEFT JOIN de giu ca muc chua ai mo khoa.
        long count = jdbc.queryForObject("SELECT COUNT(*) FROM rewards WHERE reward_type=?", Long.class, rewardType);
        var items = jdbc.query("""
            SELECT r.id,r.code,r.reward_type,r.title,r.korean_quote,r.description,r.image_url,r.condition_json,
              r.available_month,r.is_draft,r.display_order,r.enabled,COUNT(u.user_id) unlock_count
            FROM rewards r LEFT JOIN user_rewards u ON u.reward_id=r.id
            WHERE r.reward_type=? GROUP BY r.id ORDER BY r.display_order,r.id LIMIT ? OFFSET ?
            """, (row, index) -> Map.ofEntries(
                Map.entry("id", row.getLong("id")), Map.entry("code", row.getString("code")),
                Map.entry("type", row.getString("reward_type")), Map.entry("title", row.getString("title")),
                Map.entry("koreanQuote", row.getString("korean_quote") == null ? "" : row.getString("korean_quote")),
                Map.entry("description", row.getString("description") == null ? "" : row.getString("description")),
                Map.entry("imageUrl", row.getString("image_url") == null ? "" : row.getString("image_url")),
                Map.entry("condition", readCondition(row.getString("condition_json"))),
                Map.entry("availableMonth", row.getDate("available_month") == null ? "" : row.getDate("available_month").toLocalDate().toString().substring(0, 7)),
                Map.entry("draft", row.getBoolean("is_draft")),
                Map.entry("displayOrder", row.getInt("display_order")), Map.entry("enabled", row.getBoolean("enabled")),
                Map.entry("unlockCount", row.getLong("unlock_count"))), rewardType, size, (long) page * size);
        return Map.of("items", items, "total", count, "page", page, "size", size);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    // Them huy hieu / Them buu thiep / Them sticker / Nhap Excel: Kiem tra ma va du lieu cong bo truoc khi them vao rewards.
    public Map<String, String> create(@RequestBody JsonNode input) {
        String code = text(input, "code", 80);
        if (!code.matches("[a-z0-9][a-z0-9_-]*")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid code");
        requireCompleteWhenPublishing(input);
        try {
            jdbc.update("""
                INSERT INTO rewards(code,reward_type,title,korean_quote,description,image_url,condition_json,available_month,display_order,enabled,is_draft)
                VALUES(?,?,?,?,?,?,?,?,?,?,?)
                """, code, type(text(input, "type", 20)), text(input, "title", 150), optional(input, "koreanQuote", 150),
                optional(input, "description", 5000), optional(input, "imageUrl", 1000), condition(input), month(input),
                order(input), !input.path("draft").asBoolean(false) && input.path("enabled").asBoolean(true), input.path("draft").asBoolean(false));
        } catch (DataIntegrityViolationException error) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Reward code already exists", error);
        }
        return Map.of("code", code);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    // Sua / Bat / Tat / Cong bo: Cap nhat noi dung va trang thai, giu nguyen ma va loai phan thuong.
    public void update(@PathVariable long id, @RequestBody JsonNode input) {
        requireCompleteWhenPublishing(input);
        int changed = jdbc.update("""
            UPDATE rewards SET title=?,korean_quote=?,description=?,image_url=?,condition_json=?,available_month=?,display_order=?,enabled=?,is_draft=?
            WHERE id=? AND reward_type IN ('BADGE','POSTCARD','STICKER')
            """, text(input, "title", 150), optional(input, "koreanQuote", 150), optional(input, "description", 5000),
                optional(input, "imageUrl", 1000), condition(input), month(input), order(input),
                !input.path("draft").asBoolean(false) && input.path("enabled").asBoolean(true), input.path("draft").asBoolean(false), id);
        if (changed == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    // Quan ly bo suu tap > Xoa / Xoa da chon: Xoa lich su mo khoa cua tat ca hoc vien truoc khi xoa phan thuong trong cung giao dich.
    public void delete(@PathVariable long id) {
        jdbc.update("DELETE FROM user_rewards WHERE reward_id=?", id);
        int changed = jdbc.update("DELETE FROM rewards WHERE id=? AND reward_type IN ('BADGE','POSTCARD','STICKER')", id);
        if (changed == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    // Doc cau hinh dieu kien dang JSON de tra lai cho form sua.
    private JsonNode readCondition(String value) {
        try { return json.readTree(value); }
        catch (Exception error) { throw new IllegalStateException("Invalid stored reward condition", error); }
    }

    // Luu ban nhap / Cong bo: Chi bat buoc du thong tin cong bo khi muc duoc bat va khong con la ban nhap.
    private void requireCompleteWhenPublishing(JsonNode input) {
        if (input.path("draft").asBoolean(false) || !input.path("enabled").asBoolean(true)) return;
        text(input, "koreanQuote", 150);
        text(input, "description", 5000);
        String imageUrl = text(input, "imageUrl", 1000);
        if (!imageUrl.matches("(?i)^https?://\\S+$"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid imageUrl");
    }

    // Hoc vien can lam gi? / Can hoan thanh bao nhieu luot?: Dieu kien none co muc tieu 0. Nhiem vu hoc tap can ma hop le va so luot duong.
    private String condition(JsonNode input) {
        JsonNode condition = input.path("condition");
        if (!condition.isObject()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Condition must be a JSON object");
        String metric = condition.path("metric").asString();
        if (!Set.of("none", "writing", "reading", "shadowing", "topik", "grammar", "recognition", "pronunciation").contains(metric)
                || !condition.path("target").isIntegralNumber()
                || (metric.equals("none") ? condition.path("target").asInt() != 0 : condition.path("target").asInt() < 1))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid unlock condition");
        return json.writeValueAsString(condition);
    }

    // Kiem tra thu tu hien thi khong am truoc khi ghi vao rewards.
    private int order(JsonNode input) {
        int value = input.path("displayOrder").asInt(-1);
        if (value < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid display order");
        return value;
    }

    // Thang ap dung: Doi thang ap dung thanh ngay dau thang. Bo trong neu khong gioi han thang.
    private LocalDate month(JsonNode input) {
        String value = optional(input, "availableMonth", 7);
        if (value.isBlank()) return null;
        if (!value.matches("[0-9]{4}-(0[1-9]|1[0-2])"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid available month");
        return LocalDate.parse(value + "-01");
    }

    // Gioi han loai duoc quan ly trong ba nhom huy hieu, buu thiep va sticker.
    private String type(String value) {
        if (!value.equals("BADGE") && !value.equals("POSTCARD") && !value.equals("STICKER"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid reward type");
        return value;
    }

    // Kiem tra truong van ban bat buoc theo do dai cho phep.
    private String text(JsonNode input, String field, int max) {
        String value = optional(input, field, max);
        if (value.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing " + field);
        return value;
    }

    // Doc truong tuy chon va kiem tra do dai neu co gia tri.
    private String optional(JsonNode input, String field, int max) {
        JsonNode node = input.path(field);
        if (!node.isMissingNode() && !node.isNull() && !node.isString())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid " + field);
        String value = node.isString() ? node.asString().trim() : "";
        if (value.length() > max) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid " + field);
        return value;
    }
}
