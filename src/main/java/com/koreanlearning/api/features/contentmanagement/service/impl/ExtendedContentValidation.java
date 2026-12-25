package com.koreanlearning.api.features.contentmanagement.service.impl;

import com.koreanlearning.api.shared.api.CatalogQuery;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;

/** Validates the management payload before either staging or publication. */
final class ExtendedContentValidation {
    private ExtendedContentValidation() {}

    static void validate(String kind, String id, JsonNode data) {
        CatalogQuery.code(id);
        require(data != null && data.isObject() && data.toString().length() <= 250_000, "Invalid content");
        switch (kind) {
            case "grammar", "sounds" -> {
                fields(data, kind.equals("grammar") ? new String[]{"level", "category", "hangul", "pattern", "explanation", "romanization", "audioUrl", "examples"}
                        : new String[]{"hangul", "group", "meaning", "romanization", "audioUrl", "guidance", "examples"});
                if (kind.equals("grammar")) number(data, "level", 1, 6);
                text(data, kind.equals("grammar") ? "category" : "group", 80, kind.equals("sounds"));
                text(data, "hangul", 500, true);
                if (kind.equals("sounds")) text(data, "meaning", 20_000, false);
                if (kind.equals("sounds")) for (JsonNode example : array(data, "examples", 0, 100)) {
                    fields(example, "korean", "translation");
                    text(example, "korean", 2000, true);
                    text(example, "translation", 2000, true);
                }
                if (kind.equals("grammar")) {
                    text(data, "pattern", 500, false);
                    text(data, "explanation", 20_000, false);
                }
                text(data, "romanization", 255, false);
                url(data, "audioUrl", true);
                if (kind.equals("grammar")) {
                    for (JsonNode example : array(data, "examples", 0, 100)) {
                        fields(example, "korean", "translation");
                        text(example, "korean", 2000, true);
                        text(example, "translation", 2000, false);
                    }
                }
            }
            case "pronunciation" -> {
                fields(data, "title", "collectionCode", "collectionTitle", "sounds", "displayOrder", "description");
                text(data, "title", 200, true);
                text(data, "description", 20_000, false);
                number(data, "displayOrder", 1, 999);
                CatalogQuery.code(text(data, "collectionCode", 80, true));
                for (JsonNode sound : array(data, "sounds", 1, 200)) {
                    require(sound.isObject(), "Invalid pronunciation sound");
                    text(sound, "hangul", 120, true);
                    optionalText(sound, "romanization", 120);
                    optionalText(sound, "guidance", 400);
                }
            }
            case "reading" -> {
                fields(data, "title", "collectionCode", "collectionTitle", "korean", "translation", "questions", "grammarCode", "grammarCodes", "grammarItems", "grammarNote", "level");
                number(data, "level", 1, 6);
                text(data, "title", 200, true);
                CatalogQuery.code(text(data, "collectionCode", 80, true));
                text(data, "collectionTitle", 200, true);
                text(data, "korean", 50_000, true);
                text(data, "translation", 50_000, false);
                String grammarCode = text(data, "grammarCode", 80, false);
                if (!grammarCode.isBlank()) CatalogQuery.code(grammarCode);
                if (data.has("grammarCodes")) for (JsonNode code : array(data, "grammarCodes", 0, 20)) {
                    require(code.isTextual(), "Invalid grammar code");
                    CatalogQuery.code(code.asString());
                }
                if (data.has("grammarItems")) for (JsonNode item : array(data, "grammarItems", 0, 20)) {
                    fields(item, "code", "note");
                    CatalogQuery.code(text(item, "code", 80, true));
                    text(item, "note", 4_000, false);
                }
                text(data, "grammarNote", 4_000, false);
                for (JsonNode question : array(data, "questions", 1, 100)) {
                    fields(question, "prompt", "options", "correct", "explanation");
                    text(question, "prompt", 4000, true);
                    text(question, "explanation", 4000, false);
                    JsonNode options = array(question, "options", 2, 6);
                    var distinct = new HashSet<String>();
                    for (JsonNode option : options) {
                        require(option.isString() && !option.asString().isBlank() && option.asString().length() <= 4000
                                && distinct.add(option.asString().strip()), "Invalid or repeated reading option");
                    }
                    number(question, "correct", 0, options.size() - 1);
                }
            }
            // Thu vien > Duong dan noi bo / URL nguon: Tai lieu Thu vien phai co duong dan noi bo hoac URL nguon de hoc vien mo duoc.
            case "library" -> {
                fields(data, "code", "title", "description", "category", "path", "url");
                resource(data, id);
                text(data, "category", 80, false);
                path(data, "path", true);
                url(data, "url", true);
                require(!data.path("path").asString().isEmpty() || !data.path("url").asString().isEmpty(), "Resource needs path or URL");
            }
            case "books" -> {
                fields(data, "code", "title", "description", "publisher", "seller", "url");
                resource(data, id);
                text(data, "publisher", 200, false);
                text(data, "seller", 200, false);
                url(data, "url", false);
            }
            case "podcasts" -> {
                fields(data, "code", "title", "description", "channel", "platform", "url", "videoId", "publishedAt");
                resource(data, id);
                text(data, "channel", 200, false);
                text(data, "platform", 200, false);
                url(data, "url", false);
                String video = text(data, "videoId", 11, false);
                require(video.isEmpty() || video.matches("[A-Za-z0-9_-]{11}"), "Invalid videoId");
                date(data);
            }
            case "blog" -> {
                fields(data, "title", "category", "preview", "cover", "coverImage", "sections", "activity", "publishedAt");
                text(data, "title", 200, true);
                text(data, "category", 80, false);
                text(data, "preview", 20_000, false);
                strings(data, "cover", 0, 30, 500);
                if (data.has("coverImage")) url(data, "coverImage", true);
                for (JsonNode section : array(data, "sections", 1, 100)) {
                    fields(section, "title", "text");
                    text(section, "title", 200, false);
                    text(section, "text", 20_000, true);
                }
                require(data.has("activity"), "Missing activity");
                JsonNode activity = data.path("activity");
                if (!activity.isNull()) {
                    fields(activity, "path", "label");
                    path(activity, "path", false);
                    text(activity, "label", 200, true);
                }
                date(data);
            }
            case "tutors" -> {
                fields(data, "name", "initials", "credential", "phone", "locations", "subjects", "lesson", "description", "format");
                text(data, "name", 100, true);
                text(data, "initials", 8, false);
                text(data, "credential", 200, false);
                text(data, "phone", 20, false);
                strings(data, "locations", 0, 50, 80);
                strings(data, "subjects", 0, 50, 80);
                text(data, "lesson", 200, true);
                text(data, "description", 20_000, false);
                text(data, "format", 200, true);
            }
            default -> require(false, "Invalid catalog");
        }
    }

    private static void resource(JsonNode data, String id) {
        text(data, "title", 200, true);
        text(data, "description", 20_000, false);
    }

    private static void identity(JsonNode data, String key, String id) {
        require(id.equals(text(data, key, 80, true)), "Payload identifier must match content ID");
    }

    private static void fields(JsonNode data, String... allowed) {
        require(data.isObject(), "Expected object");
        Set<String> names = Set.of(allowed);
        for (var property : data.properties()) require(names.contains(property.getKey()), "Unknown field: " + property.getKey());
    }

    private static String text(JsonNode data, String key, int max, boolean required) {
        JsonNode value = data.path(key);
        require(value.isString() && value.asString().length() <= max && (!required || !value.asString().isBlank()), "Invalid " + key);
        require(value.asString().codePoints().noneMatch(c -> c == 0), "Invalid " + key);
        return value.asString();
    }

    private static String optionalText(JsonNode data, String key, int max) {
        JsonNode value = data.path(key);
        if (value.isMissingNode() || value.isNull()) return "";
        return text(data, key, max, false);
    }

    private static JsonNode array(JsonNode data, String key, int min, int max) {
        JsonNode value = data.path(key);
        require(value.isArray() && value.size() >= min && value.size() <= max, "Invalid " + key);
        return value;
    }

    private static void strings(JsonNode data, String key, int min, int max, int length) {
        for (JsonNode value : array(data, key, min, max)) {
            require(value.isString() && !value.asString().isBlank() && value.asString().length() <= length, "Invalid " + key);
        }
    }

    private static void number(JsonNode data, String key, int min, int max) {
        JsonNode value = data.path(key);
        require(value.isIntegralNumber() && value.canConvertToInt() && value.asInt() >= min && value.asInt() <= max, "Invalid " + key);
    }

    private static void url(JsonNode data, String key, boolean empty) {
        JsonNode value = data.path(key);
        if (empty && value.isNull()) return;
        String link = text(data, key, 1000, !empty);
        require(empty && link.isEmpty() || !CatalogQuery.webUrl(link).isEmpty(), "Invalid " + key);
    }

    private static void path(JsonNode data, String key, boolean empty) {
        String value = text(data, key, 300, !empty);
        require(empty && value.isEmpty() || !CatalogQuery.internalPath(value).isEmpty(), "Invalid " + key);
    }

    private static void date(JsonNode data) {
        require(data.has("publishedAt"), "Missing publishedAt");
        if (data.path("publishedAt").isNull()) return;
        String value = text(data, "publishedAt", 40, true);
        try {
            int year = LocalDateTime.parse(value).getYear();
            require(year >= 1000 && year <= 9999, "Invalid publishedAt");
        } catch (DateTimeParseException exception) {
            require(false, "Invalid publishedAt");
        }
    }

    private static void require(boolean valid, String message) {
        if (!valid) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
