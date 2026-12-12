package com.koreanlearning.api.features.contentmanagement.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.koreanlearning.api.features.contentmanagement.dto.LearningContentDto.Entry;
import com.koreanlearning.api.features.contentmanagement.dto.LearningContentDto.Mutation;
import com.koreanlearning.api.features.contentmanagement.dto.LearningContentDto.Submission;
import com.koreanlearning.api.features.contentmanagement.repository.LearningContentRepository;
import com.koreanlearning.api.features.contentmanagement.repository.LearningContentRepository.StoredCatalog;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

class LearningContentServiceImplTest {
    private final LearningContentRepository repository = mock(LearningContentRepository.class);
    private final ObjectMapper json = new ObjectMapper();
    private final LearningContentServiceImpl service = new LearningContentServiceImpl(repository, json);

    @Test
    void savesSeparateDraftAndRejectsConcurrentUpdates() {
        var published = json.readTree("""
                {"text":"ㅏ","sound":"아","word":"아기","meaning":"Em bé","note":"Nét dọc","paths":["M1 2 L3 4"]}
                """);
        var draft = published.deepCopy();
        ((tools.jackson.databind.node.ObjectNode) draft).put("note", "Nét mới");
        var initial = new StoredCatalog(2,
                json.writeValueAsString(List.of(new Entry("letter-1", null, published))));
        var persisted = new StoredCatalog(3,
                json.writeValueAsString(List.of(new Entry("letter-1", draft, published))));
        when(repository.load("hangul")).thenReturn(initial, persisted, initial);
        when(repository.replace(eq("hangul"), eq(2L), anyString())).thenReturn(true, false);

        var saved = service.mutate("hangul", "letter-1", new Mutation(2L, "draft", draft));
        assertEquals(3L, saved.version());
        assertEquals("Nét mới", saved.records().getFirst().draft().path("note").asString());
        assertEquals("Nét dọc", saved.records().getFirst().published().path("note").asString());
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
                () -> service.mutate("hangul", "letter-1", new Mutation(2L, "draft", draft))).getStatusCode());
    }

    @Test
    void publicTopikOmitsAnswerKeyAndGradesOnlyMatchingVersion() {
        var test = json.readTree("""
                {"title":"TOPIK","level":"TOPIK I","duration":10,
                 "questions":[{"section":"Đọc","prompt":"Chọn","korean":"안녕",
                 "options":["A","B"],"correct":1}]}
                """);
        when(repository.load("topik")).thenReturn(new StoredCatalog(3,
                json.writeValueAsString(List.of(new Entry("demo", null, test)))));

        var published = service.published("topik").getFirst();
        assertFalse(published.path("questions").get(0).has("correct"));
        assertTrue(test.path("questions").get(0).has("correct"));
        String revision = published.path("revision").asString();
        assertEquals(1, service.grade("demo", new Submission(revision, Map.of(0, 1))).scores().get("Đọc").correct());
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
                () -> service.grade("demo", new Submission(revision, Map.of(0, 2)))).getStatusCode());
        assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
                () -> service.grade("demo", new Submission("different", Map.of()))).getStatusCode());
    }
}
