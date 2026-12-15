package com.koreanlearning.api.features.achievement.service;
import java.util.List;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;
public interface AchievementsService {
    JsonNode summary(String user);
    JsonNode journey(String user,Integer level,int page,int size);
    JsonNode badges(String user,int page,int size);
    JsonNode dailyQuest(String user);
    JsonNode claimDailyQuest(String user);
}
