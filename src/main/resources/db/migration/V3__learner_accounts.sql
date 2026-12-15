CREATE TABLE learner_account (
    id CHAR(36) NOT NULL PRIMARY KEY,
    email VARCHAR(254) COLLATE utf8mb4_bin NOT NULL UNIQUE,
    display_name VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    language VARCHAR(12) NOT NULL DEFAULT 'vi',
    time_zone VARCHAR(80) NOT NULL DEFAULT 'Asia/Ho_Chi_Minh'
) CHARACTER SET utf8mb4;
