package com.koreanlearning.api.modules.achievements.service.impl;
import com.koreanlearning.api.modules.achievements.service.AchievementsService;
import com.koreanlearning.api.common.persistence.*;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.*;
@Service
public class AchievementsServiceImpl implements AchievementsService{
 private final LearningStore store;private final ObjectMapper json;private final JdbcTemplate jdbc;
 public AchievementsServiceImpl(LearningStore store,ObjectMapper json,JdbcTemplate jdbc){this.store=store;this.json=json;this.jdbc=jdbc;}
 public JsonNode summary(String user){String zone=store.find(user,"preferences","default").map(n->n.path("timeZone").asString("Asia/Ho_Chi_Minh")).orElse("Asia/Ho_Chi_Minh");ZoneId tz=ZoneId.of(zone);List<LocalDate> days=jdbc.query("SELECT occurred_at FROM learning_events WHERE user_id=? ORDER BY occurred_at",(r,n)->r.getTimestamp(1).toInstant().atZone(tz).toLocalDate(),store.userId(user));Set<LocalDate> unique=new TreeSet<>(days);int best=0,run=0;LocalDate previous=null;for(LocalDate day:unique){run=previous!=null&&previous.plusDays(1).equals(day)?run+1:1;best=Math.max(best,run);previous=day;}LocalDate today=LocalDate.now(tz),cursor=unique.contains(today)?today:today.minusDays(1);int streak=0;while(unique.contains(cursor)){streak++;cursor=cursor.minusDays(1);}Long xp=jdbc.queryForObject("SELECT COALESCE(SUM(xp),0) FROM learning_events WHERE user_id=?",Long.class,store.userId(user));Long learned=jdbc.queryForObject("SELECT COUNT(*) FROM item_progress p JOIN learning_items i ON i.id=p.item_id WHERE p.learning_status='MASTERED' AND i.item_type='HANGUL' AND p.user_id=?",Long.class,store.userId(user));return json.createObjectNode().put("streakDays",streak).put("bestStreakDays",best).put("xp",xp).put("learnedCharacters",learned).put("timeZone",zone);}
 public JsonNode journey(String user,Integer level,int page,int size){if(level!=null&&(level<1||level>6))throw new ResponseStatusException(HttpStatus.BAD_REQUEST);return ApiData.page(json,store.resources("journey-stage").stream().filter(n->level==null||n.path("level").asInt()==level).toList(),page,size);}
 public JsonNode badges(String user,int page,int size){return ApiData.page(json,store.resources("achievement-badge").stream().map(n->{var out=(tools.jackson.databind.node.ObjectNode)n.deepCopy();out.put("unlocked",store.find(user,"earned-badge",n.path("code").asString()).isPresent());out.put("current",0);return (JsonNode)out;}).toList(),page,size);}
}
