package com.koreanlearning.api.features.achievement.repository;
import java.time.*;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
@Repository
public class AchievementRepository {
 private final JdbcTemplate jdbc;
 public AchievementRepository(JdbcTemplate jdbc) { this.jdbc=jdbc; }
 public List<LocalDate> activityDays(long userId, ZoneId zone) {
  return jdbc.query("SELECT occurred_at FROM learning_events WHERE user_id=? ORDER BY occurred_at",(r,n)->r.getTimestamp(1).toInstant().atZone(zone).toLocalDate(),userId);
 }
 public Long xp(long userId) { return jdbc.queryForObject("SELECT COALESCE(SUM(xp),0) FROM learning_events WHERE user_id=?",Long.class,userId); }
 public Long learnedCharacters(long userId) {
  return jdbc.queryForObject("SELECT COUNT(*) FROM item_progress p JOIN learning_items i ON i.id=p.item_id WHERE p.learning_status='MASTERED' AND i.item_type='HANGUL' AND p.user_id=?",Long.class,userId);
 }
}
