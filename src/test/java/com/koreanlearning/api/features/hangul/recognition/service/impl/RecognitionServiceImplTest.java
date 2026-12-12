package com.koreanlearning.api.features.hangul.recognition.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.koreanlearning.api.features.hangul.recognition.repository.RecognitionRepository;
import com.koreanlearning.api.features.learningprogress.api.LearningAttemptAccess;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

class RecognitionServiceImplTest {
    private final ObjectMapper json = new ObjectMapper();
    private final LearningAttemptAccess attempts = mock(LearningAttemptAccess.class);
    private final RecognitionRepository questions = mock(RecognitionRepository.class);
    private final RecognitionServiceImpl service = new RecognitionServiceImpl(attempts, json, questions);

    @Test
    void readingAnAttemptDoesNotExposeAnswersOrModifyItsSnapshot() {
        var snapshot = json.readTree("""
                {"id":"attempt","questions":[{"id":"q","code":"internal","mode":"MEANING",
                "correctChoiceId":"a","explanation":"Answer","choices":[{"id":"a","text":"A"}]}]}
                """);
        when(attempts.get("learner", "recognition", "attempt")).thenReturn(snapshot);
        var result = service.get("learner", "attempt");
        assertFalse(result.path("questions").get(0).has("correctChoiceId"));
        assertFalse(result.path("questions").get(0).has("explanation"));
        assertTrue(snapshot.path("questions").get(0).has("correctChoiceId"));
    }

    @Test
    void resubmittingTheSameAnswersReturnsTheSavedResultWithoutAwardingXpAgain() {
        var input = json.readTree("{\"answers\":[{\"questionId\":\"q\",\"choiceId\":\"a\"}]}");
        var snapshot = json.createObjectNode().put("status", "COMPLETED");
        snapshot.set("submission", input);
        snapshot.set("result", json.readTree("{\"correct\":1,\"total\":1}"));
        when(attempts.lock("learner", "recognition", "attempt")).thenReturn(snapshot);
        assertEquals(snapshot.path("result"), service.submit("learner", "attempt", input));
        verify(attempts, never()).save(anyString(), anyString(), anyString(), any());
        verify(attempts, never()).activity(anyString(), anyString(), anyString(), anyInt());
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
                () -> service.submit("learner", "attempt", json.createObjectNode())).getStatusCode());
    }
}
