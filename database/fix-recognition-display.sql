-- Sửa câu nhận diện đang hiển thị câu hướng dẫn thay vì ký tự Hangul.
USE korean_learning_v2;
SET NAMES utf8mb4;

UPDATE questions q
JOIN learning_items i ON i.id=q.target_item_id
SET q.prompt=i.korean_text
WHERE (q.code LIKE 'recognize-%' OR q.code='recognize-hangul-a')
  AND i.item_type='HANGUL'
  AND i.status='PUBLISHED'
  AND i.revision=(SELECT MAX(x.revision) FROM learning_items x WHERE x.code=i.code AND x.item_type='HANGUL' AND x.status='PUBLISHED');
