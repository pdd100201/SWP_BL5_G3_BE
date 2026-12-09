CREATE TABLE learning_resources (
 resource_type VARCHAR(40) NOT NULL, code VARCHAR(80) NOT NULL,
 payload JSON NOT NULL, published BOOLEAN NOT NULL DEFAULT FALSE,
 PRIMARY KEY(resource_type, code)
) CHARACTER SET utf8mb4;
CREATE TABLE learner_activity (
 owner_name VARCHAR(254) NOT NULL, source_type VARCHAR(40) NOT NULL,
 source_id VARCHAR(80) NOT NULL, completed_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
 xp INT UNSIGNED NOT NULL, learned_count INT UNSIGNED NOT NULL DEFAULT 0,
 PRIMARY KEY(owner_name,source_type,source_id)
) CHARACTER SET utf8mb4;
CREATE TABLE learner_documents (
 owner_name VARCHAR(254) NOT NULL, document_type VARCHAR(40) NOT NULL,
 code VARCHAR(80) NOT NULL, payload JSON NOT NULL,
 updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
 PRIMARY KEY(owner_name, document_type, code)
) CHARACTER SET utf8mb4;
