package com.koreanlearning.api.features.contentmanagement.service.impl;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;

import com.koreanlearning.api.features.contentmanagement.dto.LearningContentDto.Entry;
import com.koreanlearning.api.features.contentmanagement.dto.LearningContentDto.Mutation;
import com.koreanlearning.api.features.contentmanagement.dto.LearningContentDto.Result;
import com.koreanlearning.api.features.contentmanagement.dto.LearningContentDto.SectionScore;
import com.koreanlearning.api.features.contentmanagement.dto.LearningContentDto.Snapshot;
import com.koreanlearning.api.features.contentmanagement.dto.LearningContentDto.Submission;
import com.koreanlearning.api.features.contentmanagement.repository.LearningContentRepository;
import com.koreanlearning.api.features.contentmanagement.service.LearningContentService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

@Service
public class LearningContentServiceImpl implements LearningContentService {
    private final LearningContentRepository repository;
    private final ObjectMapper json;

    public LearningContentServiceImpl(LearningContentRepository repository, ObjectMapper json) {
        this.repository = repository;
        this.json = json;
    }

    @Override
    public Snapshot read(String kind) {
        if (!KINDS.contains(kind)) throw new ResponseStatusException(NOT_FOUND, "Unknown catalog");
        var stored = repository.load(kind);
        List<Entry> records = json.readValue(stored.records(), new TypeReference<>() {});
        return new Snapshot(stored.revision(), records);
    }

    @Override
    public List<JsonNode> published(String kind) {
        return read(kind).records().stream()
                .filter(entry -> entry.published() != null)
                .map(entry -> publicCopy(kind, entry))
                .toList();
    }

    private JsonNode publicCopy(String kind, Entry entry) {
        ObjectNode data = (ObjectNode) entry.published().deepCopy();
        data.put("id", entry.id());
        if ("topik".equals(kind)) {
            data.put("revision", revision(entry.published()));
            for (JsonNode question : data.path("questions")) {
                ((ObjectNode) question).remove("correct");
                ((ObjectNode) question).remove("explanation");
            }
        }
        return data;
    }

    @Override
    public JsonNode publishedItem(String kind, String id) {
        return published(kind).stream().filter(item -> id.equals(item.path("id").asString())).findFirst()
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Published content not found"));
    }

    @Override
    public JsonNode publishedPage(String kind, int page, int size) {
        return com.koreanlearning.api.shared.api.ApiData.page(json, published(kind), page, size);
    }

    @Override
    public Snapshot mutate(String kind, String id, Mutation mutation) {
        if (!id.matches("[A-Za-z0-9_-]{1,80}")) throw new ResponseStatusException(BAD_REQUEST, "Invalid ID");
        Snapshot snapshot = read(kind);
        if (snapshot.version() != mutation.version()) throw conflict();
        var records = new ArrayList<>(snapshot.records());
        Entry current = records.stream().filter(entry -> entry.id().equals(id)).findFirst().orElse(null);
        Entry next = switch (mutation.action()) {
            case "draft" -> {
                LearningContentValidation.validate(kind, mutation.data());
                if (current == null && records.size() >= 500) {
                    throw new ResponseStatusException(CONFLICT, "Catalog capacity reached");
                }
                yield new Entry(id, mutation.data(), current == null ? null : current.published());
            }
            case "publish" -> {
                var source = current == null ? mutation.data() : current.draft() != null ? current.draft() : mutation.data();
                if (source == null) throw conflict();
                LearningContentValidation.validate(kind, source);
                if ("hangul".equals(kind) && records.stream().anyMatch(entry -> !entry.id().equals(id)
                        && entry.published() != null && entry.published().path("text").equals(source.path("text")))) {
                    throw new ResponseStatusException(CONFLICT, "Hangul letter already published");
                }
                yield new Entry(id, null, source);
            }
            case "archive" -> {
                if (current == null || current.published() == null) throw conflict();
                yield new Entry(id, current.draft() != null ? current.draft() : current.published(), null);
            }
            case "delete" -> {
                if (current == null) throw conflict();
                records.remove(current);
                yield null;
            }
            default -> throw new ResponseStatusException(BAD_REQUEST, "Unknown action");
        };
        if (next == null) {
            records.remove(current);
        } else if (current == null) {
            records.add(next);
        } else {
            records.set(records.indexOf(current), next);
        }
        try {
            if (!repository.replace(kind, snapshot.version(), json.writeValueAsString(records))) throw conflict();
        } catch (DuplicateKeyException duplicate) {
            throw new ResponseStatusException(CONFLICT, "Content code or revision already exists. Reload before retrying.");
        }
        return read(kind);
    }

    @Override
    public Result grade(String id, Submission submission) {
        JsonNode test = read("topik").records().stream().filter(entry -> entry.id().equals(id) && entry.published() != null)
                .findFirst().orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Published test not found"))
                .published();
        if (!revision(test).equals(submission.revision())) throw conflict();
        JsonNode questions = test.path("questions");
        for (var answer : submission.answers().entrySet()) {
            int index = answer.getKey();
            if (index < 0 || index >= questions.size() || answer.getValue() == null || answer.getValue() < 0
                    || answer.getValue() >= questions.get(index).path("options").size()) {
                throw new ResponseStatusException(BAD_REQUEST, "Invalid answer index");
            }
        }
        Map<String, SectionScore> scores = new LinkedHashMap<>();
        List<Integer> correctAnswers = new ArrayList<>();
        int index = 0;
        for (JsonNode question : questions) {
            int correct = question.path("correct").asInt();
            String section = question.path("section").asString();
            int point = Objects.equals(submission.answers().get(index++), correct) ? 1 : 0;
            scores.merge(section, new SectionScore(point, 1),
                    (left, right) -> new SectionScore(left.correct() + right.correct(), left.total() + right.total()));
            correctAnswers.add(correct);
        }
        return new Result(scores, correctAnswers);
    }

    private String revision(JsonNode data) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(json.writeValueAsString(data).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException error) {
            throw new IllegalStateException(error);
        }
    }

    private static ResponseStatusException conflict() {
        return new ResponseStatusException(CONFLICT, "Catalog changed. Reload before retrying.");
    }
}
