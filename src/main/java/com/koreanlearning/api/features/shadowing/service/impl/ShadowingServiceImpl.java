package com.koreanlearning.api.features.shadowing.service.impl;

import com.koreanlearning.api.features.contentmanagement.service.LearningContentService;
import com.koreanlearning.api.features.shadowing.service.ShadowingService;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;

@Service
public class ShadowingServiceImpl implements ShadowingService {
    private final LearningContentService content;
    public ShadowingServiceImpl(LearningContentService content) { this.content = content; }
    public JsonNode lesson(String id) { return content.publishedItem("shadowing", id); }
    public String script(String id) {
        JsonNode lesson = lesson(id);
        StringBuilder script = new StringBuilder(lesson.path("title").asString()).append('\n');
        for (JsonNode cue : lesson.path("cues")) {
            int seconds = cue.path("start").asInt();
            script.append("\n[%02d:%02d] ".formatted(seconds / 60, seconds % 60))
                    .append(cue.path("korean").asString()).append('\n')
                    .append(cue.path("romanization").asString("")).append('\n')
                    .append(cue.path("meaning").asString()).append('\n');
        }
        return script.toString();
    }
}
