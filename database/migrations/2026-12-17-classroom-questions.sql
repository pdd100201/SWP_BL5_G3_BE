CREATE TABLE IF NOT EXISTS classroom_match_questions (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  kind ENUM('meaning','listen','sentence') NOT NULL,
  prompt VARCHAR(500) NOT NULL,
  choice_a VARCHAR(300) NOT NULL,
  choice_b VARCHAR(300) NOT NULL,
  choice_c VARCHAR(300) NOT NULL,
  choice_d VARCHAR(300) NOT NULL,
  correct CHAR(1) NOT NULL,
  explanation VARCHAR(500) NOT NULL DEFAULT '',
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  CONSTRAINT chk_classroom_match_correct CHECK (correct IN ('a','b','c','d'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
