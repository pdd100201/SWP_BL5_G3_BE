-- Repair the local/demo Hangul B record that was published with an incomplete template.
-- The WHERE clause is intentionally limited to this known record and does not touch custom letters.
SET NAMES utf8mb4;

UPDATE writing_templates AS template
JOIN learning_items AS item ON item.id = template.item_id
SET template.strokes_json = JSON_ARRAY(
  'M85 70 V225',
  'M215 70 V225',
  'M85 145 H215',
  'M85 225 H215'
)
WHERE item.code = 'hangul-b'
  AND item.item_type = 'HANGUL'
  AND item.status = 'PUBLISHED'
  AND JSON_LENGTH(template.strokes_json) = 3;
