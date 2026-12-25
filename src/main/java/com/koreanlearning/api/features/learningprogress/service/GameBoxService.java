package com.koreanlearning.api.features.learningprogress.service;

import com.koreanlearning.api.features.learningprogress.api.LearningAttemptAccess;
import com.koreanlearning.api.features.contentmanagement.api.GameBoxVocabulary;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

@Service
public class GameBoxService {
    private final LearningAttemptAccess attempts;
    private final GameBoxVocabulary vocabulary;
    private final ObjectMapper json;

    public GameBoxService(LearningAttemptAccess attempts, GameBoxVocabulary vocabulary, ObjectMapper json) {
        this.attempts = attempts;
        this.vocabulary = vocabulary;
        this.json = json;
    }

    private static final Map<String, List<String[]>> BANK = Map.of(
            "syllable_builder", List.of(new String[]{"한", "ㅎ", "ㅏ", "ㄴ"}, new String[]{"문", "ㅁ", "ㅜ", "ㄴ"}, new String[]{"가", "ㄱ", "ㅏ", ""}),
            "block_puzzle", List.of(new String[]{"한", "ㅎ", "ㅏ", "ㄴ"}, new String[]{"월", "ㅇ", "ㅝ", "ㄹ"}, new String[]{"문", "ㅁ", "ㅜ", "ㄴ"}),
            "word_match", List.of(new String[]{"학교", "trường học"}, new String[]{"물", "nước"}, new String[]{"사람", "người"}),
            "hangul_block", List.of(new String[]{"한", "ㅎ", "ㅏ", "ㄴ"}, new String[]{"문", "ㅁ", "ㅜ", "ㄴ"}, new String[]{"가", "ㄱ", "ㅏ", ""}),
            "audio_snap", List.of(new String[]{"학교", "trường học"}, new String[]{"물", "nước"}, new String[]{"사람", "người"}),
            "sentence_domino", List.of(new String[]{"저는 학생입니다", "Tôi là học sinh"}, new String[]{"저는 한국어를 공부해요", "Tôi học tiếng Hàn"}, new String[]{"친구가 학교에 가요", "Bạn tôi đến trường"}),
            "word_catch", List.of(new String[]{"학교", "trường học"}, new String[]{"물", "nước"}, new String[]{"사람", "người"}));

    @Transactional
    // Game Box > Do kho / Bat dau: Tao luot choi va luu bo cau hoi de cham dung de khi nop bai.
    public JsonNode start(String user, JsonNode input) {
        String game = input.path("gameId").asString("");
        String difficulty = input.path("difficulty").asString("easy");
        if (!BANK.containsKey(game) || !Set.of("easy", "medium", "hard").contains(difficulty))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported game or difficulty");
        String id = UUID.randomUUID().toString();
        ObjectNode attempt = json.createObjectNode().put("id", id).put("status", "IN_PROGRESS")
                .put("mode", "GAME_BOX").put("gameId", game).put("difficulty", difficulty);
        attempt.set("items", buildItems(game, id));
        attempts.save(user, "game-box", id, attempt);
        return view(attempt);
    }

    @Transactional(readOnly = true)
    // Lay lai phien cua hoc vien va chi tra du lieu can hien thi.
    public JsonNode get(String user, String id) { return view(attempts.get(user, "game-box", validId(id))); }

    @Transactional
    // Hoan thanh van choi: Khoa phien truoc khi cham. Neu da nop thi tra ket qua cu de tranh cong XP lan nua.
    public JsonNode complete(String user, String id, JsonNode input) {
        JsonNode attempt = attempts.lock(user, "game-box", validId(id));
        if ("COMPLETED".equals(attempt.path("status").asString())) return attempt.path("result");
        JsonNode answers = input.path("answers");
        ArrayNode items = items(attempt);
        // Moi cau phai co mot phan tu dap an theo dung thu tu trong de.
        if (!answers.isArray() || answers.size() != items.size())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid game answers");
        int correct = 0;
        for (int i = 0; i < items.size(); i++) {
            String answer = answers.get(i).asString("");
            if (answer.length() > 80) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid answer");
            String expected = items.get(i).path("answer").asString();
            if (expected.equals(answer)) correct++;
        }
        int accuracy = Math.round(correct * 100f / items.size());
        String difficulty = attempt.path("difficulty").asString();
        // Duoi 60 phan tram thi khong co XP. Dung het duoc cong 50 diem truoc khi nhan he so do kho.
        int xp = correct * 100 < items.size() * 60 ? 0
                : Math.min(150, Math.round((50 + (correct == items.size() ? 50 : 0))
                * ("hard".equals(difficulty) ? 1.5f : "medium".equals(difficulty) ? 1.2f : 1f)));
        // Dung diem thuc nhan sau khi ap dung gioi han ngay va thuong chuoi hoc.
        int awardedXp = attempts.activity(user, "game-box", id, xp);
        ObjectNode result = json.createObjectNode().put("correct", correct).put("total", items.size())
                .put("accuracyPercent", accuracy).put("xpEarned", awardedXp);
        ObjectNode completed = (ObjectNode) attempt.deepCopy();
        completed.put("status", "COMPLETED").set("result", result);
        attempts.save(user, "game-box", id, completed);
        return result;
    }

    // Kiem tra dinh dang ma phien truoc khi tim luot choi.
    private String validId(String id) {
        try { return UUID.fromString(id).toString(); }
        catch (IllegalArgumentException error) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid session id"); }
    }

    // Chi gui de va lua chon cho nguoi choi. Ket qua chi kem theo khi da hoan thanh.
    private JsonNode view(JsonNode attempt) {
        ObjectNode result = json.createObjectNode().put("id", attempt.path("id").asString())
                .put("gameId", attempt.path("gameId").asString()).put("difficulty", attempt.path("difficulty").asString())
                .put("status", attempt.path("status").asString());
        ArrayNode items = result.putArray("items");
        for (JsonNode item : items(attempt)) {
            ObjectNode row = items.addObject().put("prompt", item.path("prompt").asString());
            row.set("choices", item.path("choices").deepCopy());
        }
        if ("COMPLETED".equals(attempt.path("status").asString())) result.set("result", attempt.path("result"));
        return result;
    }

    // Ghep am dau va nguyen am, chi noi them am cuoi neu co.
    private String components(String[] item) {
        return item[1] + " + " + item[2] + (item[3].isEmpty() ? "" : " + " + item[3]);
    }

    // Uu tien de luu trong phien. Phien cu thieu de duoc dung lai tu ma phien.
    private ArrayNode items(JsonNode attempt) {
        return attempt.path("items").isArray() ? (ArrayNode) attempt.path("items")
                : buildLegacyItems(attempt.path("gameId").asString(), attempt.path("id").asString());
    }

    // Game Box > Tu vung: Tro word_catch can it nhat ba nghia khac nhau de tao lua chon khong trung.
    private ArrayNode buildItems(String game, String id) {
        if (!"word_catch".equals(game)) return buildLegacyItems(game, id);
        var words = new ArrayList<>(vocabulary.publishedWords());
        if (words.stream().map(GameBoxVocabulary.Word::meaning).distinct().count() < 3)
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Not enough published vocabulary");
        Collections.shuffle(words, new Random(id.hashCode()));
        ArrayNode result = json.createArrayNode();
        for (int i = 0; i < Math.min(3, words.size()); i++) {
            var word = words.get(i);
            List<String> options = new ArrayList<>(List.of(word.meaning()));
            for (var candidate : words) if (!options.contains(candidate.meaning())) options.add(candidate.meaning());
            options = new ArrayList<>(options.subList(0, 3));
            Collections.shuffle(options, new Random(id.hashCode() + i));
            addItem(result, word.korean(), word.meaning(), options);
        }
        return result;
    }

    // Dung ngan hang cau hoi co san cho tro khac va phien cu.
    private ArrayNode buildLegacyItems(String game, String id) {
        ArrayNode result = json.createArrayNode();
        int index = 0;
        for (String[] item : BANK.getOrDefault(game, List.of())) {
            List<String> options = new ArrayList<>();
            String answer = item.length == 2 ? item[1] : components(item);
            if (item.length > 2) {
                options.add(answer);
                options.add("ㄱ + ㅏ + ㄴ");
                options.add("ㅁ + ㅗ + ㄴ");
            } else for (String[] candidate : BANK.get("word_catch")) options.add(candidate[1]);
            options = new ArrayList<>(new LinkedHashSet<>(options));
            Collections.shuffle(options, new Random(id.hashCode() + index++));
            addItem(result, item[0], answer, options);
        }
        return result;
    }

    // Luu dap an cung cau hoi o may chu de doi chieu khi nop bai.
    private void addItem(ArrayNode items, String prompt, String answer, List<String> options) {
        ObjectNode row = items.addObject().put("prompt", prompt).put("answer", answer);
        ArrayNode choices = row.putArray("choices");
        options.forEach(choices::add);
    }
}
