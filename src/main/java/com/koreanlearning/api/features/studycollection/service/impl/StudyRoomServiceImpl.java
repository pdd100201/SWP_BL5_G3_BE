package com.koreanlearning.api.features.studycollection.service.impl;

import com.koreanlearning.api.features.studycollection.service.StudyRoomService;
import com.koreanlearning.api.features.studycollection.repository.StudyCollectionRepository;
import com.koreanlearning.api.features.studycollection.api.StudyCollectionAccess;
import com.koreanlearning.api.shared.api.ApiData;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

@Service
@Transactional(readOnly = true)
public class StudyRoomServiceImpl implements StudyRoomService, StudyCollectionAccess {
    private final StudyCollectionRepository repository;
    private final ObjectMapper json;
    public StudyRoomServiceImpl(StudyCollectionRepository repository, ObjectMapper json) { this.repository = repository; this.json = json; }

    // Goc hoc > Phat am / Giao trinh Han ngu / Luyen TOPIK / Doc hieu: Loc cac bo bai theo nhom truoc khi tra trang ket qua.
    public JsonNode collections(String user, String section, int page, int size) {
        if (!section.isEmpty() && !Set.of("PRONUNCIATION", "TEXTBOOK", "TOPIK", "READING").contains(section)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid study section");
        }
        return ApiData.page(json, progress(user).stream()
                .filter(row -> row.path("lessonCount").asInt() > 0)
                .filter(row -> section.isEmpty() || section.equals(row.path("section").asString())).toList(), page, size);
    }

    // Tim theo ma trong danh sach co tien do ca nhan, tra 404 neu khong co bo bai phu hop.
    public JsonNode collection(String user, String code) {
        return progress(user).stream().filter(row -> code.equals(row.path("code").asString())).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    // Dung ma bo bai de lay danh sach bai va tien do cua hoc vien.
    public JsonNode lessons(String user, String code, int page, int size) {
        resource("study-collection", code);
        return ApiData.page(json, lessonsForUser(user, code), page, size);
    }

    // Goc hoc > Tien do: Tai bai hoc mot lan roi nhom theo collectionCode de dem so bai hoan thanh cua tung bo.
    public List<JsonNode> progress(String user) {
        List<JsonNode> lessons = lessonsForUser(user, "");
        return resources("study-collection").stream().map(original -> {
            ObjectNode row = (ObjectNode) original.deepCopy();
            List<JsonNode> items = lessons.stream().filter(lesson -> row.path("code").asString()
                    .equals(lesson.path("collectionCode").asString())).toList();
            long completed = items.stream().filter(lesson -> "COMPLETED".equals(lesson.path("status").asString())).count();
            long started = items.stream().filter(lesson -> "IN_PROGRESS".equals(lesson.path("status").asString())).count();
            row.put("lessonCount", items.size()).put("completedLessons", completed).put("inProgressLessons", started);
            row.put("totalItems", items.stream().mapToInt(lesson -> lesson.path("wordCount").asInt()).sum());
            row.put("learnedItems", items.stream().mapToInt(lesson -> lesson.path("learnedCount").asInt()).sum());
            row.put("progressPercent", items.isEmpty() ? 0 : (int) (100 * completed / items.size()));
            return (JsonNode) row;
        }).toList();
    }

    // Chuyen tai khoan va ma bo bai cho truy van tien do ca nhan.
    public List<JsonNode> lessonsForUser(String user, String collectionCode) {
        return repository.personalLessons(user, collectionCode);
    }

    // Uy quyen cho kho du lieu chon truy van phu hop voi loai tai nguyen.
    public List<JsonNode> resources(String type) { return repository.resources(type); }
    // Tim tai nguyen theo ca loai va ma truoc khi mo noi dung.
    public JsonNode resource(String type, String code) {
        return resources(type).stream().filter(row -> code.equals(row.path("code").asString())).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
