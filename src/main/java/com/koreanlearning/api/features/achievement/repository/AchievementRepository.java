package com.koreanlearning.api.features.achievement.repository;
import java.time.*;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
@Repository
public class AchievementRepository {
 private final JdbcTemplate jdbc;
 public AchievementRepository(JdbcTemplate jdbc) { this.jdbc=jdbc; }
 // Ban da hoc / ngay lien tuc: Chi tinh ngay co tong it nhat 20 XP va khong vuot ngay hien tai cua hoc vien.
 public List<LocalDate> activityDays(long userId, ZoneId zone) {
  return jdbc.query("SELECT activity_date FROM learning_events WHERE user_id=? AND activity_date<=? GROUP BY activity_date HAVING SUM(xp)>=20 ORDER BY activity_date",
    (r,n)->r.getDate(1).toLocalDate(),userId,LocalDate.now(zone));
 }
 // Hanh trinh > XP: Cong XP tren toan bo lich su de tinh cap do, khac voi tong theo ngay trong Nhat ky.
 public Long xp(long userId) { return jdbc.queryForObject("SELECT COALESCE(SUM(xp),0) FROM learning_events WHERE user_id=?",Long.class,userId); }
 // Chu da thuoc: Dem ma chu rieng biet de tranh tinh trung cac phien ban cua cung mot chu.
 public Long learnedCharacters(long userId) {
  return jdbc.queryForObject("""
    SELECT COUNT(DISTINCT i.code) FROM item_progress p JOIN learning_items i ON i.id=p.item_id
    WHERE p.learning_status='MASTERED' AND i.item_type='HANGUL' AND p.user_id=?
      AND NOT EXISTS(SELECT 1 FROM item_progress newer JOIN learning_items next_item ON next_item.id=newer.item_id
        WHERE newer.user_id=p.user_id AND next_item.code=i.code AND next_item.revision>i.revision)
    """,Long.class,userId);
 }
 // Nhiem vu hom nay > Da xong / Chua xong: Su kien 0 XP khong duoc tinh la hoan thanh muc tieu hang ngay.
 public boolean hasActivity(long userId, LocalDate day, String type) {
  Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM learning_events WHERE user_id=? AND activity_date=? AND event_type=? AND xp>0", Integer.class, userId, day, type);
  return count != null && count > 0;
 }
}
