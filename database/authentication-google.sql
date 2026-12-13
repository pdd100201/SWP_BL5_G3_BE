-- Run manually before enabling GOOGLE_CLIENT_ID. Existing users remain unchanged.
USE korean_learning_v2;

CREATE TABLE IF NOT EXISTS account_identities (
    provider ENUM('GOOGLE') NOT NULL,
    subject VARCHAR(255) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    user_id BIGINT UNSIGNED NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (provider,subject),
    UNIQUE KEY uq_identity_user (provider,user_id),
    CONSTRAINT fk_identity_user FOREIGN KEY (user_id) REFERENCES users(id),
    CHECK (CHAR_LENGTH(subject) > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
