-- Run once on korean_learning_v2 before using the revised journal page.
USE korean_learning_v2;

ALTER TABLE journal_entries
    ADD COLUMN mood VARCHAR(20) NULL AFTER content,
    ADD COLUMN korean_text TEXT NULL AFTER mood;

-- Check the new columns.
SHOW COLUMNS FROM journal_entries;
