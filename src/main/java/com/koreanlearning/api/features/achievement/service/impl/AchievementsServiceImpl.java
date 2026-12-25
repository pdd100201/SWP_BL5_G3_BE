package com.koreanlearning.api.features.achievement.service.impl;

import com.koreanlearning.api.features.achievement.service.AchievementsService;
import com.koreanlearning.api.features.achievement.api.AchievementSummaryAccess;
import com.koreanlearning.api.features.collectible.api.CollectibleAccess;
import com.koreanlearning.api.features.studycollection.api.StudyCollectionAccess;
import com.koreanlearning.api.features.account.api.AccountAccess;
import com.koreanlearning.api.features.learningprogress.api.LearningAttemptAccess;
import java.time.LocalDate;
import java.time.ZoneId;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import com.koreanlearning.api.features.achievement.repository.AchievementRepository;
import com.koreanlearning.api.shared.api.ApiData;
import java.util.ArrayList;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

@Service
public class AchievementsServiceImpl implements AchievementsService {
    private final AchievementSummaryAccess summary;
    private final CollectibleAccess collectibles;
    private final StudyCollectionAccess collections;
    private final ObjectMapper json;
    private final AccountAccess accounts;
    private final AchievementRepository repository;
    private final LearningAttemptAccess attempts;

    public AchievementsServiceImpl(AchievementSummaryAccess summary, CollectibleAccess collectibles,
                                   StudyCollectionAccess collections, ObjectMapper json, AccountAccess accounts,
                                   AchievementRepository repository, LearningAttemptAccess attempts) {
        this.summary = summary; this.collectibles = collectibles; this.collections = collections; this.json = json;
        this.accounts = accounts; this.repository = repository; this.attempts = attempts;
    }

    // Dung chung ket qua tong hop de cac man hinh hien cung so XP va chuoi ngay.
    public JsonNode summary(String user) { return summary.summary(user); }

    // Hanh trinh > Lo trinh hoc: Bo qua nhom rong. Nhom chua xong dau tien la chang hien tai, cac nhom chua xong sau do la chang sap toi.
    public JsonNode journey(String user, Integer level, int page, int size) {
        if (level != null && (level < 1 || level > 6)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        var stages = new ArrayList<JsonNode>();
        boolean foundCurrent = false;
        for (JsonNode original : collections.progress(user)) {
            if (original.path("lessonCount").asInt() == 0 || level != null && original.path("level").asInt() != level) continue;
            ObjectNode stage = (ObjectNode) original.deepCopy();
            boolean completed = stage.path("completedLessons").asInt() == stage.path("lessonCount").asInt();
            stage.put("status", completed ? "COMPLETED" : foundCurrent ? "UPCOMING" : "CURRENT");
            if (!completed) foundCurrent = true;
            stages.add(stage);
        }
        return ApiData.page(json, stages, page, size);
    }

    // Huy hieu thu thap: Dung cung co che mo khoa bo suu tap nhung chi lay loai huy hieu.
    public JsonNode badges(String user, int page, int size) {
        return collectibles.collectibles(user, "achievement-badge", page, size);
    }

    // Nhiem vu hom nay > Luyen viet mot chu Hangul / Hoan thanh mot luot nhan dien / Hoan thanh mot bai doc: Kiem tra cac hoat dong trong ngay de xac dinh muc tieu da hoan thanh.
    public JsonNode dailyQuest(String user) {
        LocalDate day = LocalDate.now(ZoneId.of(accounts.timeZone(user)));
        ObjectNode result = json.createObjectNode().put("date", day.toString()).put("rewardXp", 30);
        var goals = result.putArray("goals");
        addGoal(goals, "writing", "Luyện viết một chữ Hangul", repository.hasActivity(accounts.userId(user), day, "writing"));
        addGoal(goals, "recognition", "Hoàn thành một lượt nhận diện", repository.hasActivity(accounts.userId(user), day, "recognition"));
        addGoal(goals, "reading", "Hoàn thành một bài đọc", repository.hasActivity(accounts.userId(user), day, "reading"));
        boolean complete = goals.valueStream().allMatch(item -> item.path("completed").asBoolean());
        result.put("completed", complete).put("claimed", repository.hasActivity(accounts.userId(user), day, "daily-quest"));
        return result;
    }

    @Transactional
    // Nhan XP hom nay: Kiem tra lai nhiem vu tai may chu thay vi tin trang thai nut nhan XP tren giao dien.
    public JsonNode claimDailyQuest(String user) {
        JsonNode quest = dailyQuest(user);
        // Chan nhan som va nhan lai. Ma luot thuong duoc tao tu tai khoan va ngay.
        if (!quest.path("completed").asBoolean()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Daily quest is not complete");
        if (quest.path("claimed").asBoolean()) throw new ResponseStatusException(HttpStatus.CONFLICT, "Daily quest already claimed");
        LocalDate day = LocalDate.parse(quest.path("date").asText());
        String id = UUID.nameUUIDFromBytes((user + "|daily-quest|" + day).getBytes(StandardCharsets.UTF_8)).toString();
        ObjectNode attempt = json.createObjectNode().put("status", "COMPLETED").put("mode", "DAILY_QUEST").put("date", day.toString());
        attempts.save(user, "daily-quest", id, attempt);
        // Ghi 30 XP co ban vao luong tinh diem chung de Nhat ky co the tong hop.
        attempts.activity(user, "daily-quest", id, 30);
        return json.createObjectNode().put("claimed", true).put("xp", 30).put("date", day.toString());
    }

    // Them trang thai cua tung muc tieu vao danh sach de kiem tra ca nhom.
    private void addGoal(tools.jackson.databind.node.ArrayNode goals, String code, String title, boolean completed) {
        goals.addObject().put("code", code).put("title", title).put("completed", completed);
    }
}
