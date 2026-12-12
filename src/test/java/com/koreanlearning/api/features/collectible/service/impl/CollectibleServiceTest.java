package com.koreanlearning.api.features.collectible.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.koreanlearning.api.features.collectible.repository.CollectibleRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

class CollectibleServiceTest {
    @Test
    void badgesRetainTheirEarnedStateWhenReadThroughAchievements() {
        var json = new ObjectMapper();
        var repository = mock(CollectibleRepository.class);
        var badge = json.readTree("{\"code\":\"first\",\"title\":\"First badge\"}");
        when(repository.resources("achievement-badge")).thenReturn(List.of(badge));
        when(repository.find("learner", "earned-badge", "first")).thenReturn(Optional.of(json.createObjectNode()));
        var result = new CollectibleService(repository, json).collectibles("learner", "achievement-badge", 0, 20);
        assertTrue(result.path("items").get(0).path("unlocked").asBoolean());
        assertEquals(0, result.path("items").get(0).path("current").asInt());
        assertFalse(badge.has("unlocked"));
    }
}
