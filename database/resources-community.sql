-- Run manually in MySQL 8. No migration, seed data, or changes to existing tables.
USE korean_learning_v2;

CREATE TABLE IF NOT EXISTS resource_links (
    code VARCHAR(80) NOT NULL PRIMARY KEY,
    resource_type ENUM('LIBRARY','BOOK','PODCAST') NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    category VARCHAR(80) NOT NULL DEFAULT '',
    source_url VARCHAR(1000) DEFAULT NULL,
    -- LIBRARY: path; BOOK: publisher, seller; PODCAST: channel, platform, videoId.
    details_json JSON NOT NULL,
    published_at DATETIME(6) DEFAULT NULL COMMENT 'UTC',
    display_order INT UNSIGNED NOT NULL DEFAULT 0,
    status ENUM('DRAFT','PUBLISHED','HIDDEN') NOT NULL DEFAULT 'DRAFT',
    INDEX ix_resource_catalog (resource_type,status,display_order,code),
    CHECK (REGEXP_LIKE(code,'^[A-Za-z0-9_-]{1,80}$','c')),
    CHECK (CHAR_LENGTH(TRIM(title)) > 0),
    CHECK (JSON_SCHEMA_VALID('{"type":"object","properties":{"path":{"type":"string"},"publisher":{"type":"string"},"seller":{"type":"string"},"channel":{"type":"string"},"platform":{"type":"string"},"videoId":{"type":"string"}}}',details_json)),
    CHECK (resource_type='LIBRARY' OR COALESCE(source_url REGEXP '^https?://',FALSE))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS blog_articles (
    slug VARCHAR(80) NOT NULL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    category VARCHAR(80) NOT NULL DEFAULT '',
    preview TEXT NOT NULL,
    -- cover_json: ["가","나"]. sections_json: [{"title":"...","text":"..."}].
    -- Text is plain text, not executable HTML.
    cover_json JSON NOT NULL,
    sections_json JSON NOT NULL,
    activity_path VARCHAR(300) DEFAULT NULL,
    activity_label VARCHAR(200) DEFAULT NULL,
    published_at DATETIME(6) DEFAULT NULL COMMENT 'UTC',
    status ENUM('DRAFT','PUBLISHED','HIDDEN') NOT NULL DEFAULT 'DRAFT',
    INDEX ix_blog_catalog (status,published_at,slug),
    CHECK (REGEXP_LIKE(slug,'^[A-Za-z0-9_-]{1,80}$','c')),
    CHECK (CHAR_LENGTH(TRIM(title)) > 0),
    CHECK (JSON_SCHEMA_VALID('{"type":"array","items":{"type":"string"}}',cover_json)),
    CHECK (JSON_SCHEMA_VALID('{"type":"array","items":{"type":"object","required":["title","text"],"properties":{"title":{"type":"string"},"text":{"type":"string"}}}}',sections_json)),
    CHECK (status <> 'PUBLISHED' OR JSON_LENGTH(sections_json) > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE IF NOT EXISTS tutor_profiles (
    code VARCHAR(80) NOT NULL PRIMARY KEY,
    display_name VARCHAR(100) NOT NULL,
    initials VARCHAR(8) NOT NULL DEFAULT '',
    credential VARCHAR(200) NOT NULL DEFAULT '',
    -- Public directory records only; application drafts remain in the browser.
    locations_json JSON NOT NULL,
    subjects_json JSON NOT NULL,
    class_title VARCHAR(200) NOT NULL,
    class_description TEXT NOT NULL,
    class_format VARCHAR(200) NOT NULL,
    display_order INT UNSIGNED NOT NULL DEFAULT 0,
    status ENUM('DRAFT','PUBLISHED','HIDDEN') NOT NULL DEFAULT 'DRAFT',
    INDEX ix_tutor_catalog (status,display_order,code),
    CHECK (REGEXP_LIKE(code,'^[A-Za-z0-9_-]{1,80}$','c')),
    CHECK (CHAR_LENGTH(TRIM(display_name)) > 0),
    CHECK (CHAR_LENGTH(TRIM(class_title)) > 0),
    CHECK (JSON_SCHEMA_VALID('{"type":"array","items":{"type":"string","maxLength":80}}',locations_json)),
    CHECK (JSON_SCHEMA_VALID('{"type":"array","items":{"type":"string","maxLength":80}}',subjects_json))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
