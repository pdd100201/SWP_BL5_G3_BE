USE korean_learning_v2;

CREATE TABLE IF NOT EXISTS community_shadowing_submissions (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    owner_id BIGINT UNSIGNED NOT NULL,
    title VARCHAR(200) NOT NULL,
    video_url VARCHAR(1000) NOT NULL,
    cues_json JSON NOT NULL,
    status ENUM('PENDING_REVIEW','PUBLISHED','REJECTED') NOT NULL DEFAULT 'PENDING_REVIEW',
    review_note VARCHAR(500) NOT NULL DEFAULT '',
    reviewed_by BIGINT UNSIGNED NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    reviewed_at DATETIME(6) NULL,
    CONSTRAINT fk_community_shadowing_owner FOREIGN KEY (owner_id) REFERENCES users(id),
    CONSTRAINT fk_community_shadowing_reviewer FOREIGN KEY (reviewed_by) REFERENCES users(id),
    INDEX ix_community_shadowing_public (status, created_at),
    INDEX ix_community_shadowing_owner (owner_id, created_at),
    CHECK (CHAR_LENGTH(TRIM(title)) > 0),
    CHECK (video_url REGEXP '^https?://'),
    CHECK (JSON_TYPE(cues_json) = 'ARRAY')
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
