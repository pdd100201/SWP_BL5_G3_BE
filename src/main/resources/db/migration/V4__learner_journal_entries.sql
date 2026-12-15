CREATE TABLE learner_journal_entry (
    id CHAR(36) NOT NULL PRIMARY KEY,
    learner_id CHAR(36) NOT NULL,
    title VARCHAR(150) NOT NULL,
    content TEXT NOT NULL,
    entry_date DATE NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_journal_learner FOREIGN KEY (learner_id) REFERENCES learner_account(id) ON DELETE CASCADE,
    INDEX idx_journal_learner_date (learner_id, entry_date, updated_at, id)
) CHARACTER SET utf8mb4;
