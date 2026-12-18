-- Run against the application's MySQL database before starting the updated backend.
-- Preserve existing cover_json decorations and published articles.
SET @sql = IF(
  EXISTS(SELECT 1 FROM information_schema.columns WHERE table_schema = DATABASE()
    AND table_name = 'blog_articles' AND column_name = 'cover_image_url'),
  'SELECT 1',
  'ALTER TABLE blog_articles ADD COLUMN cover_image_url VARCHAR(1000) NULL'
);
PREPARE statement FROM @sql;
EXECUTE statement;
DEALLOCATE PREPARE statement;
