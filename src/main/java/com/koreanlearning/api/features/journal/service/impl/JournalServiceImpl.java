package com.koreanlearning.api.features.journal.service.impl;

import com.koreanlearning.api.features.journal.service.JournalService;
import com.koreanlearning.api.features.journal.repository.JournalRepository;
import com.koreanlearning.api.shared.api.ApiData;
import java.time.DateTimeException;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

@Service
public class JournalServiceImpl implements JournalService {
    private final JournalRepository repository;
    private final ObjectMapper json;
    public JournalServiceImpl(JournalRepository repository, ObjectMapper json) { this.repository = repository; this.json = json; }

    public ObjectNode entries(String user, String query, int page, int size) {
        if (query.length() > 200 || page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid search or pagination");
        }
        var rows = repository.search(user, query.strip(), page, size);
        ObjectNode result = json.createObjectNode().put("page", page).put("size", size).put("hasNext", rows.size() > size);
        result.set("items", json.valueToTree(rows.stream().limit(size).toList()));
        return result;
    }

    public JsonNode get(String user, String id) { return repository.get(user, "journal", id); }

    @Transactional
    public JsonNode save(String user, String id, JsonNode input, boolean create) {
        if (!create) get(user, id);
        String title = ApiData.text(input, "title", 150).strip();
        String content = ApiData.text(input, "content", 10000);
        String date = ApiData.text(input, "date", 10);
        try {
            LocalDate parsed = LocalDate.parse(date);
            if (!date.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}") || parsed.getYear() < 1000) throw new DateTimeException("Unsupported date");
        } catch (DateTimeException error) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid date");
        }
        ObjectNode data = json.createObjectNode().put("title", title).put("content", content).put("date", date);
        return repository.save(user, "journal", id, data, create);
    }

    @Transactional
    public void delete(String user, String id) { repository.delete(user, "journal", id); }
}