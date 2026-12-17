-- Chạy một lần trên korean_learning_v2 trước khi dùng form đăng ký mở rộng.
ALTER TABLE tutor_applications
  ADD COLUMN initials VARCHAR(8) NOT NULL DEFAULT '',
  ADD COLUMN credential VARCHAR(200) NOT NULL DEFAULT '',
  ADD COLUMN class_title VARCHAR(200) NOT NULL DEFAULT '',
  ADD COLUMN class_format VARCHAR(200) NOT NULL DEFAULT '',
  ADD COLUMN locations_json JSON NULL,
  ADD COLUMN subjects_json JSON NULL;

UPDATE tutor_applications
SET initials = UPPER(LEFT(display_name, 2)),
    credential = subject,
    class_title = CONCAT('Lớp ', subject),
    class_format = location,
    locations_json = JSON_ARRAY(location),
    subjects_json = JSON_ARRAY(subject);
