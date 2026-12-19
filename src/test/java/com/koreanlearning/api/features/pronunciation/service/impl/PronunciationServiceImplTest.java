package com.koreanlearning.api.features.pronunciation.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.koreanlearning.api.features.learningprogress.api.LearningAttemptAccess;
import com.koreanlearning.api.features.pronunciation.repository.PronunciationRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class PronunciationServiceImplTest {
    private final JsonMapper json = new JsonMapper();
    private final PronunciationRepository repository = mock(PronunciationRepository.class);
    private final LearningAttemptAccess attempts = mock(LearningAttemptAccess.class);
    private final PronunciationServiceImpl service = new PronunciationServiceImpl(repository, json, attempts);

    @Test
    void reopeningCompletedLessonReturnsStoredSessionWithoutNewAttempt() {
        var lesson = json.readTree("""
            {"code":"lesson-1","sounds":[{"code":"sound-1"}],"prerequisiteLessonCode":"lesson-0"}
            """);
        var completed = json.readTree("""
            {"id":"completed-session","lessonCode":"lesson-1","status":"COMPLETED","sounds":[{"code":"sound-1"}]}
            """);
        when(repository.resource("pronunciation-lesson", "lesson-1")).thenReturn(lesson);
        when(repository.completedSession("learner", "lesson-1")).thenReturn(Optional.of(completed));

        var result = service.start("learner", json.readTree("{\"lessonCode\":\"lesson-1\"}"));

        assertEquals("completed-session", result.path("id").asString());
        assertEquals("COMPLETED", result.path("status").asString());
        verify(repository).completedSession("learner", "lesson-1");
        verifyNoInteractions(attempts);
    }

    @Test
    void firstOpeningCreatesAnInProgressSession() {
        when(repository.resource("pronunciation-lesson", "lesson-1")).thenReturn(json.readTree("""
            {"code":"lesson-1","sounds":[{"code":"sound-1"}]}
            """));
        when(repository.completedSession("learner", "lesson-1")).thenReturn(Optional.empty());

        var result = service.start("learner", json.readTree("{\"lessonCode\":\"lesson-1\"}"));

        assertEquals("IN_PROGRESS", result.path("status").asString());
        verify(attempts).save("learner", "pronunciation-session", result.path("id").asString(), result);
    }
}
