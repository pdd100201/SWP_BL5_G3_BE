package com.koreanlearning.api.features.journal.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.koreanlearning.api.features.journal.repository.JournalRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

class JournalServiceImplTest {
    private final ObjectMapper json = new ObjectMapper();
    private final JournalRepository repository = mock(JournalRepository.class);
    private final JournalServiceImpl service = new JournalServiceImpl(repository, json);

    @Test
    void searchesOnlyTheCurrentOwnersEntries() {
        when(repository.documents("learner", "journal")).thenReturn(List.of(
                json.readTree("{\"id\":\"one\",\"title\":\"Hangul\",\"content\":\"Practice\"}"),
                json.readTree("{\"id\":\"two\",\"title\":\"Reading\",\"content\":\"Book\"}")));
        var result = service.entries("learner", "HANGUL", 0, 20);
        assertEquals(1, result.path("items").size());
        assertEquals("one", result.path("items").get(0).path("id").asString());
        verify(repository).documents("learner", "journal");
    }

    @Test
    void cannotUpdateAnEntryOutsideTheOwnerScope() {
        when(repository.get("other", "journal", "entry"))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));
        var body = json.readTree("{\"title\":\"Title\",\"content\":\"Content\",\"date\":\"2026-12-12\"}");
        assertEquals(HttpStatus.NOT_FOUND,
                assertThrows(ResponseStatusException.class, () -> service.save("other", "entry", body, false)).getStatusCode());
        verify(repository, never()).save(anyString(), anyString(), anyString(), any());
    }

    @Test
    void invalidDateDoesNotReachPersistence() {
        var body = json.readTree("{\"title\":\"Title\",\"content\":\"Content\",\"date\":\"2026-02-30\"}");
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> service.save("learner", "entry", body, true)).getStatusCode());
        verifyNoInteractions(repository);
    }
}
