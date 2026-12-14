USE korean_learning_v2;

CREATE TABLE IF NOT EXISTS extended_content_management (
  kind VARCHAR(40) NOT NULL,
  code VARCHAR(80) NOT NULL,
  revision BIGINT UNSIGNED NOT NULL DEFAULT 0,
  draft_json JSON NULL,
  updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (kind, code),
  CONSTRAINT chk_extended_kind CHECK (kind IN ('grammar','sounds','pronunciation','reading','library','books','podcasts','blog','tutors'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO extended_content_management(kind, code, revision)
VALUES ('grammar','',0),('sounds','',0),('pronunciation','',0),('reading','',0),('library','',0),('books','',0),('podcasts','',0),('blog','',0),('tutors','',0)
ON DUPLICATE KEY UPDATE revision=revision;
