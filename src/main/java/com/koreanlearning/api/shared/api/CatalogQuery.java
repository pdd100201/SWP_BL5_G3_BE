package com.koreanlearning.api.shared.api;

import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Validated search parameters shared by public resource catalogs. */
public record CatalogQuery(String keyword, int page, int size) {
    public CatalogQuery {
        // Chuan hoa tu khoa va chan bo loc phan trang khong hop le.
        keyword = text(keyword, 200);
        if (page < 0 || size < 1 || size > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination");
        }
    }

    public long offset() { return (long) page * size; }
    // Lay them mot dong de CatalogPage xac dinh con trang tiep theo hay khong.
    public int limit() { return size + 1; }
    public String pattern() { return pattern(keyword); }

    public static String text(String value, int maximum) {
        String result = value == null ? "" : value.strip();
        if (result.length() > maximum || result.codePoints().anyMatch(Character::isISOControl)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid search filter");
        }
        return result;
    }

    public static String pattern(String value) {
        // Escape ky tu LIKE de tu khoa duoc tim nhu van ban thong thuong.
        return "%" + value.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }

    public static String code(String value) {
        if (value == null || !value.matches("[A-Za-z0-9_-]{1,80}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid resource code");
        }
        return value;
    }

    /** Only return navigable web links; never fetch remote content on the server. */
    public static String webUrl(String value) {
        try {
            URI uri = URI.create(value == null ? "" : value);
            if (("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))
                    && uri.getHost() != null && uri.getRawUserInfo() == null) {
                return uri.toASCIIString();
            }
        } catch (IllegalArgumentException ignored) {
            // Invalid stored links are not exposed as clickable URLs.
        }
        return "";
    }

    public static String internalPath(String value) {
        if (value == null || !value.matches("/[A-Za-z0-9][A-Za-z0-9/_-]*")) return "";
        return value;
    }
}
