package com.koreanlearning.api.features.contentmanagement.service.impl;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

import java.util.HashSet;
import java.util.Map;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;

final class LearningContentValidation {
    private static final Map<String, Integer> CANONICAL_STROKE_COUNTS = Map.ofEntries(
            Map.entry("ㅏ", 2), Map.entry("ㅓ", 2), Map.entry("ㅗ", 2), Map.entry("ㅜ", 2),
            Map.entry("ㅑ", 3), Map.entry("ㅕ", 3), Map.entry("ㅛ", 3), Map.entry("ㅠ", 3),
            Map.entry("ㅡ", 1), Map.entry("ㅣ", 1), Map.entry("ㄱ", 1), Map.entry("ㄴ", 1),
            Map.entry("ㄷ", 2), Map.entry("ㄹ", 3), Map.entry("ㅁ", 3), Map.entry("ㅂ", 4),
            Map.entry("ㅅ", 2), Map.entry("ㅇ", 1), Map.entry("ㅈ", 3), Map.entry("ㅊ", 4),
            Map.entry("ㅋ", 2), Map.entry("ㅌ", 3), Map.entry("ㅍ", 4), Map.entry("ㅎ", 3));

    private LearningContentValidation() {}

    static void validate(String kind, JsonNode data) {
        require(data != null && data.isObject() && data.toString().length() <= 250_000, "Invalid content");
        switch (kind) {
            case "hangul" -> validateHangul(data);
            case "recognition" -> validateRecognition(data);
            case "shadowing" -> validateVideo(data);
            case "topik" -> validateTopik(data);
            default -> throw new ResponseStatusException(BAD_REQUEST, "Invalid catalog");
        }
    }

    private static void validateHangul(JsonNode data) {
        require(text(data, "text", 1).matches("\\p{IsHangul}"), "Invalid Hangul letter");
        for (String field : new String[]{"sound", "word"}) {
            require(text(data, field, 80).matches("\\p{IsHangul}+"), "Invalid " + field);
        }
        text(data, "meaning", 140);
        text(data, "note", 400);
        JsonNode paths = array(data, "paths", 1, 64);
        Integer expected = CANONICAL_STROKE_COUNTS.get(data.path("text").asString());
        require(expected == null || paths.size() == expected,
                "Stroke count does not match Hangul letter");
        for (JsonNode stroke : paths) {
            require(stroke.isString() && stroke.asString().length() <= 4000
                    && stroke.asString().matches("[Mm]\\s*-?\\d[MmZzLlHhVvCcSsQqTtAaEe0-9. ,+-]*"), "Invalid stroke path");
        }
    }

    private static void validateVideo(JsonNode data) {
        text(data, "title", 140);
        text(data, "author", 100);
        text(data, "level", 80);
        require(text(data, "videoId", 11).matches("[A-Za-z0-9_-]{11}"), "Invalid YouTube ID");
        int end = number(data, "end", 1, 86400);
        int previous = -1;
        for (JsonNode cue : array(data, "cues", 1, 200)) {
            int start = number(cue, "start", 0, end - 1);
            require(start > previous, "Subtitle times must increase");
            text(cue, "korean", 300);
            require(cue.path("meaning").isString() && cue.path("meaning").asString().length() <= 300,
                    "Invalid meaning");
            require(cue.path("romanization").isString() && cue.path("romanization").asString().length() <= 300,
                    "Invalid romanization");
            previous = start;
        }
    }

    private static void validateRecognition(JsonNode data) {
        text(data, "title", 140);
        String mode = text(data, "mode", 10);
        require(mode.equals("MEANING") || mode.equals("LISTENING"), "Invalid recognition mode");
        text(data, "prompt", 120);
        text(data, "explanation", 400);
        JsonNode options = array(data, "options", 2, 6);
        var distinct = new HashSet<String>();
        for (JsonNode option : options) {
            require(option.isString() && !option.asString().isBlank() && option.asString().length() <= 120
                    && distinct.add(option.asString().strip()), "Invalid or repeated option");
        }
        number(data, "correct", 0, options.size() - 1);
    }

    private static void validateTopik(JsonNode data) {
        text(data, "title", 140);
        require(text(data, "level", 8).matches("TOPIK I{1,2}"), "Invalid TOPIK level");
        number(data, "duration", 1, 300);
        for (JsonNode question : array(data, "questions", 1, 200)) {
            String section = text(question, "section", 5);
            require(section.equals("Nghe") || section.equals("Đọc"), "Invalid section");
            text(question, section.equals("Nghe") ? "audio" : "korean", 1200);
            text(question, "prompt", 400);
            JsonNode options = array(question, "options", 2, 4);
            var distinct = new HashSet<String>();
            for (JsonNode option : options) {
                require(option.isString() && !option.asString().isBlank() && option.asString().length() <= 1200
                        && distinct.add(option.asString().strip()), "Invalid or repeated option");
            }
            number(question, "correct", 0, options.size() - 1);
        }
    }

    private static JsonNode array(JsonNode data, String field, int min, int max) {
        JsonNode value = data.path(field);
        require(value.isArray() && value.size() >= min && value.size() <= max, "Invalid " + field);
        return value;
    }

    private static String text(JsonNode data, String field, int limit) {
        JsonNode value = data.path(field);
        require(value.isString() && !value.asString().isBlank() && value.asString().length() <= limit, "Invalid " + field);
        return value.asString();
    }

    private static int number(JsonNode data, String field, int min, int max) {
        JsonNode value = data.path(field);
        require(value.isIntegralNumber() && value.canConvertToInt() && value.asInt() >= min && value.asInt() <= max,
                "Invalid " + field);
        return value.asInt();
    }

    private static void require(boolean valid, String message) {
        if (!valid) throw new ResponseStatusException(BAD_REQUEST, message);
    }
}
