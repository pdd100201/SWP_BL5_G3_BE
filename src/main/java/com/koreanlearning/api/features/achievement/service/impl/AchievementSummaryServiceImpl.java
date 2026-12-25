package com.koreanlearning.api.features.achievement.service.impl;

import com.koreanlearning.api.features.account.api.AccountAccess;
import com.koreanlearning.api.features.achievement.api.AchievementSummaryAccess;
import com.koreanlearning.api.features.achievement.repository.AchievementRepository;
import com.koreanlearning.api.features.learningprogress.service.XpPolicy;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Set;
import java.util.TreeSet;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
@Transactional(readOnly = true)
public class AchievementSummaryServiceImpl implements AchievementSummaryAccess {
    private final AccountAccess accounts;
    private final AchievementRepository repository;
    private final ObjectMapper json;
    public AchievementSummaryServiceImpl(AccountAccess accounts, AchievementRepository repository, ObjectMapper json) {
        this.accounts = accounts; this.repository = repository; this.json = json;
    }

    // Hanh trinh > Chuoi ngay hoc: Tinh chuoi ngay theo mui gio cua hoc vien de xac dinh dung moc hom nay.
    public JsonNode summary(String user) {
        long userId = accounts.userId(user);
        String zone = accounts.timeZone(user);
        ZoneId timeZone = ZoneId.of(zone);
        Set<LocalDate> days = new TreeSet<>(repository.activityDays(userId, timeZone));
        int best = 0, run = 0;
        LocalDate previous = null;
        // Ky luc: Duyet ngay theo thu tu tang dan. Neu bi ngat quang thi dem lai tu mot va giu ky luc cu.
        for (LocalDate day : days) {
            run = previous != null && previous.plusDays(1).equals(day) ? run + 1 : 1;
            best = Math.max(best, run);
            previous = day;
        }
        LocalDate today = LocalDate.now(timeZone);
        // Neu hom nay chua du XP thi tinh chuoi hien tai tu hom qua.
        LocalDate cursor = days.contains(today) ? today : today.minusDays(1);
        int streak = 0;
        while (days.contains(cursor)) { streak++; cursor = cursor.minusDays(1); }
        long xp = repository.xp(userId);
        // Dung tong XP de suy ra cap do va danh hieu hien thi tren Hanh trinh.
        int level = XpPolicy.level(xp);
        return json.createObjectNode().put("streakDays", streak).put("bestStreakDays", best)
                .put("xp", xp).put("level", level).put("levelTitle", XpPolicy.title(level))
                .put("learnedCharacters", repository.learnedCharacters(userId))
                .put("activeDays", days.size()).put("timeZone", zone);
    }
}
