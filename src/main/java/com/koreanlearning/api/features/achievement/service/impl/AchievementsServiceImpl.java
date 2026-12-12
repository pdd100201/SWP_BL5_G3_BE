package com.koreanlearning.api.features.achievement.service.impl;
import com.koreanlearning.api.features.achievement.service.AchievementsService;
import com.koreanlearning.api.shared.api.ApiData;
import com.koreanlearning.api.features.account.api.AccountAccess;
import com.koreanlearning.api.features.collectible.api.CollectibleAccess;
import com.koreanlearning.api.features.studycollection.api.StudyCollectionAccess;
import java.time.*;
import java.util.*;
import com.koreanlearning.api.features.achievement.repository.AchievementRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.*;
@Service
public class AchievementsServiceImpl implements AchievementsService{
 private final AccountAccess accounts;private final CollectibleAccess collectibles;private final StudyCollectionAccess collections;private final ObjectMapper json;private final AchievementRepository repository;
 public AchievementsServiceImpl(AccountAccess accounts,CollectibleAccess collectibles,StudyCollectionAccess collections,ObjectMapper json,AchievementRepository repository){this.accounts=accounts;this.collectibles=collectibles;this.collections=collections;this.json=json;this.repository=repository;}
 public JsonNode summary(String user){String zone=accounts.timeZone(user);ZoneId tz=ZoneId.of(zone);List<LocalDate> days=repository.activityDays(accounts.userId(user),tz);Set<LocalDate> unique=new TreeSet<>(days);int best=0,run=0;LocalDate previous=null;for(LocalDate day:unique){run=previous!=null&&previous.plusDays(1).equals(day)?run+1:1;best=Math.max(best,run);previous=day;}LocalDate today=LocalDate.now(tz),cursor=unique.contains(today)?today:today.minusDays(1);int streak=0;while(unique.contains(cursor)){streak++;cursor=cursor.minusDays(1);}Long xp=repository.xp(accounts.userId(user));Long learned=repository.learnedCharacters(accounts.userId(user));return json.createObjectNode().put("streakDays",streak).put("bestStreakDays",best).put("xp",xp).put("learnedCharacters",learned).put("timeZone",zone);}
 public JsonNode journey(String user,Integer level,int page,int size){if(level!=null&&(level<1||level>6))throw new ResponseStatusException(HttpStatus.BAD_REQUEST);return ApiData.page(json,collections.resources("journey-stage").stream().filter(n->level==null||n.path("level").asInt()==level).toList(),page,size);}
 public JsonNode badges(String user,int page,int size){return collectibles.collectibles(user,"achievement-badge",page,size);}
}
