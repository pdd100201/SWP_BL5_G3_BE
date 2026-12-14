-- Apply after importing DB_v3.sql. Its published ㅠ row contains a single
-- vertical stroke copied from another letter; ㅠ requires three strokes.
-- The predicates keep this repair safe to run again and preserve old revisions.
START TRANSACTION;

UPDATE writing_templates AS template
JOIN learning_items AS item ON item.id = template.item_id
SET template.strokes_json = JSON_ARRAY(
  'M55 120 L245 120',
  'M115 120 L115 215',
  'M185 120 L185 215'
)
WHERE item.code = 'b82df2ed-e83a-40da-befd-8dd9b9374781'
  AND item.item_type = 'HANGUL'
  AND item.korean_text = 'ㅠ'
  AND item.status = 'PUBLISHED'
  AND JSON_LENGTH(template.strokes_json) = 1
  AND JSON_UNQUOTE(JSON_EXTRACT(template.strokes_json, '$[0]')) = 'm130 55 l130 245';

UPDATE learning_items AS item
SET item.explanation = 'Viết nét ngang trước, rồi hai nét dọc ngắn từ trái sang phải.'
WHERE item.code = 'b82df2ed-e83a-40da-befd-8dd9b9374781'
  AND item.item_type = 'HANGUL'
  AND item.korean_text = 'ㅠ'
  AND item.status = 'PUBLISHED'
  AND item.explanation = 'm130 55 l130 245';

COMMIT;
