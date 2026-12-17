CREATE TABLE IF NOT EXISTS classroom_classes (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  owner_id BIGINT UNSIGNED NOT NULL,
  name VARCHAR(120) NOT NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  CONSTRAINT fk_classroom_owner FOREIGN KEY (owner_id) REFERENCES users(id),
  INDEX ix_classroom_owner (owner_id, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS classroom_students (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  class_id BIGINT UNSIGNED NOT NULL,
  name VARCHAR(70) NOT NULL,
  score DECIMAL(3,1) NULL,
  paid BOOLEAN NOT NULL DEFAULT FALSE,
  notes VARCHAR(300) NOT NULL DEFAULT '',
  CONSTRAINT fk_classroom_student_class FOREIGN KEY (class_id) REFERENCES classroom_classes(id) ON DELETE CASCADE,
  CONSTRAINT chk_classroom_score CHECK (score IS NULL OR score BETWEEN 0 AND 10),
  INDEX ix_classroom_students_class (class_id, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
