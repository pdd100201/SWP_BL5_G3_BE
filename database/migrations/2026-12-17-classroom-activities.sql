CREATE TABLE IF NOT EXISTS classroom_activities (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  owner_id BIGINT UNSIGNED NOT NULL,
  class_id BIGINT UNSIGNED NULL,
  activity_type ENUM('MATCH','TEST') NOT NULL,
  title VARCHAR(200) NOT NULL,
  details_json JSON NOT NULL,
  created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  CONSTRAINT fk_classroom_activity_owner FOREIGN KEY (owner_id) REFERENCES users(id),
  CONSTRAINT fk_classroom_activity_class FOREIGN KEY (class_id) REFERENCES classroom_classes(id) ON DELETE SET NULL,
  INDEX ix_classroom_activity_owner (owner_id, created_at DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
