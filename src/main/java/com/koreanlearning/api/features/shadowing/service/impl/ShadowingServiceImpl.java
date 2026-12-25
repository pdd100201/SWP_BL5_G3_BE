package com.koreanlearning.api.features.shadowing.service.impl;

import com.koreanlearning.api.features.contentmanagement.service.LearningContentService;
import com.koreanlearning.api.features.shadowing.service.ShadowingService;
import com.koreanlearning.api.features.learningprogress.api.LearningAttemptAccess;
import com.koreanlearning.api.features.learningprogress.service.XpPolicy;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class ShadowingServiceImpl implements ShadowingService {
    private final LearningContentService content;
    private final LearningAttemptAccess attempts;
    private final ObjectMapper json;
    public ShadowingServiceImpl(LearningContentService content, LearningAttemptAccess attempts, ObjectMapper json) { this.content = content; this.attempts = attempts; this.json = json; }
    // Tra cuu noi dung bai Shadowing theo ma bai hoc.
    public JsonNode lesson(String id) { return content.publishedItem("shadowing", id); }
    // Tai loi luyen: Ghep cac cau trong bai thanh noi dung tep van ban cho nguoi hoc tai.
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
    // Danh dau da luyen xong: Chi ghi nhan diem tu 0 den 100 cho bai ton tai. Ma luot hoc gan voi nguoi hoc va bai.
    public JsonNode complete(String user, String id, JsonNode input) {
        lesson(id);
        int score = input.path("score").asInt(-1);
        if (score < 0 || score > 100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Score must be between 0 and 100");
        String attemptId = UUID.nameUUIDFromBytes((user + "|shadowing|" + id).getBytes(StandardCharsets.UTF_8)).toString();
        ObjectNode attempt = json.createObjectNode()
                .put("status", "COMPLETED").put("mode", "SHADOWING").put("lessonCode", id).put("score", score);
        attempts.save(user, "shadowing", attemptId, attempt);
        int xp = score >= 75 ? XpPolicy.calculate(30, score, 0, 1) : 0;
        attempts.activity(user, "shadowing", attemptId, xp);
        return json.createObjectNode().put("score", score).put("xp", xp);
    }
}
