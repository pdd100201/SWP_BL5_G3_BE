package com.koreanlearning.api.features.journal.service.impl;

import com.koreanlearning.api.features.journal.service.JournalService;
import com.koreanlearning.api.features.journal.repository.JournalRepository;
import com.koreanlearning.api.shared.api.ApiData;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Set;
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

    public ObjectNode daily(String user, String date) {
        validateDate(date);
        return repository.daily(user, date, json);
    }

    public ObjectNode week(String user, String start) {
        validateDate(start);
        return repository.week(user, start, json);
    }

    public ObjectNode entries(String user, String query, String month, String mood, int page, int size) {
        if (query.length() > 200 || page < 0 || size < 1 || size > 100
                || !month.isEmpty() && !month.matches("[0-9]{4}-(0[1-9]|1[0-2])")
                || !Set.of("", "calm", "happy", "determined", "peaceful", "sad").contains(mood)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid search or pagination");
        }
        // Dung cung bo loc cho danh sach va tong so ban ghi de phan trang dung.
        var rows = repository.search(user, query.strip(), month, mood, page, size);
        long total = repository.count(user, query.strip(), month, mood);
        ObjectNode result = json.createObjectNode().put("page", page).put("size", size).put("total", total)
                .put("hasNext", (long) (page + 1) * size < total);
        result.set("items", json.valueToTree(rows));
        return result;
    }

    public JsonNode get(String user, String id) { return repository.get(user, "journal", id); }

    @Transactional
    public JsonNode save(String user, String id, JsonNode input, boolean create) {
        // Khi sua, kiem tra ghi chu thuoc tai khoan hien tai truoc khi xu ly form.
        if (!create) get(user, id);
        String title = ApiData.text(input, "title", 150).strip();
        String content = ApiData.text(input, "content", 10000);
        String date = ApiData.text(input, "date", 10);
        // Cam xuc co the bo trong. Neu nhap thi phai thuoc danh sach ma cho phep.
        String mood = optional(input, "mood", 20);
        if (!Set.of("", "calm", "happy", "determined", "peaceful", "sad").contains(mood))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid mood");
        String koreanText = optional(input, "koreanText", 1000);
        try {
            LocalDate parsed = LocalDate.parse(date);
            if (!date.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}") || parsed.getYear() < 1000) throw new DateTimeException("Unsupported date");
        } catch (DateTimeException error) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid date");
        }
        ObjectNode data = json.createObjectNode().put("title", title).put("content", content)
                .put("mood", mood).put("koreanText", koreanText).put("date", date);
        return repository.save(user, "journal", id, data, create);
    }

    private String optional(JsonNode input, String field, int max) {
        JsonNode value = input.path(field);
        if (value.isMissingNode() || value.isNull()) return "";
        if (!value.isString() || value.asString().length() > max)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid " + field);
        return value.asString().strip();
    }

    private void validateDate(String value) {
        try {
            LocalDate parsed = LocalDate.parse(value);
            if (!value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}") || parsed.getYear() < 1000)
                throw new DateTimeException("Unsupported date");
        } catch (DateTimeException error) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid date");
        }
    }

    @Transactional
    public void delete(String user, String id) { repository.delete(user, "journal", id); }
}
