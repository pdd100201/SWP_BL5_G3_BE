-- Run once on korean_learning_v2 before using the revised reward editor.
-- Existing rows keep their current published behavior.
USE korean_learning_v2;

ALTER TABLE rewards
  ADD COLUMN korean_quote VARCHAR(150) NULL AFTER title,
  ADD COLUMN available_month DATE NULL AFTER condition_json,
  ADD COLUMN is_draft TINYINT(1) NOT NULL DEFAULT 0 AFTER enabled;

-- Verify the added columns after applying the script.
SHOW COLUMNS FROM rewards;
