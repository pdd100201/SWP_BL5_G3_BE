-- Dữ liệu nội dung tiếng Hàn thật cho DB đang trống.
-- Không tạo user, không tạo dữ liệu demo, không sửa cấu trúc bảng.
-- Chạy sau khi đã có schema korean_learning_v2.
USE korean_learning_v2;
SET NAMES utf8mb4;
START TRANSACTION;

-- 1. Học Hangul và mẫu nét viết.
INSERT INTO learning_items
  (code, revision, item_type, korean_text, meaning_vi, romanization, category, explanation, examples_json, status)
VALUES
 ('hangul-a',1,'HANGUL','ㅏ','Nguyên âm a','a','Vowel','Âm a.','["아기","사과"]','PUBLISHED'),
 ('hangul-eo',1,'HANGUL','ㅓ','Nguyên âm eo','eo','Vowel','Âm eo.','["어머니","어디"]','PUBLISHED'),
 ('hangul-o',1,'HANGUL','ㅗ','Nguyên âm o','o','Vowel','Âm o.','["오이","오늘"]','PUBLISHED'),
 ('hangul-u',1,'HANGUL','ㅜ','Nguyên âm u','u','Vowel','Âm u.','["우유","우리"]','PUBLISHED'),
 ('hangul-eu',1,'HANGUL','ㅡ','Nguyên âm eu','eu','Vowel','Âm eu.','["으뜸","음악"]','PUBLISHED'),
 ('hangul-i',1,'HANGUL','ㅣ','Nguyên âm i','i','Vowel','Âm i.','["이름","이것"]','PUBLISHED'),
 ('hangul-g',1,'HANGUL','ㄱ','Phụ âm g/k','g/k','Consonant','Âm đầu g hoặc k tùy vị trí.','["가방","고기"]','PUBLISHED'),
 ('hangul-n',1,'HANGUL','ㄴ','Phụ âm n','n','Consonant','Âm n.','["나무","누나"]','PUBLISHED'),
 ('hangul-d',1,'HANGUL','ㄷ','Phụ âm d/t','d/t','Consonant','Âm đầu d hoặc t tùy vị trí.','["다리","도서관"]','PUBLISHED'),
 ('hangul-r',1,'HANGUL','ㄹ','Phụ âm r/l','r/l','Consonant','Âm r ở đầu và l ở cuối âm tiết.','["라면","물"]','PUBLISHED'),
 ('hangul-m',1,'HANGUL','ㅁ','Phụ âm m','m','Consonant','Âm m.','["마음","미국"]','PUBLISHED'),
 ('hangul-b',1,'HANGUL','ㅂ','Phụ âm b/p','b/p','Consonant','Âm đầu b hoặc p tùy vị trí.','["바다","비빔밥"]','PUBLISHED'),
 ('hangul-s',1,'HANGUL','ㅅ','Phụ âm s','s','Consonant','Âm s.','["사람","수업"]','PUBLISHED'),
 ('hangul-j',1,'HANGUL','ㅈ','Phụ âm j','j','Consonant','Âm j.','["자전거","지하철"]','PUBLISHED')
ON DUPLICATE KEY UPDATE status='PUBLISHED';

INSERT INTO writing_templates (item_id, canvas_width, canvas_height, strokes_json)
SELECT id, 300, 300,
  CASE code
    WHEN 'hangul-a' THEN JSON_ARRAY('M130 55 L130 245','M130 150 L205 150')
    WHEN 'hangul-eo' THEN JSON_ARRAY('M95 150 L170 150','M170 55 L170 245')
    WHEN 'hangul-o' THEN JSON_ARRAY('M150 70 L150 180','M55 180 L245 180')
    WHEN 'hangul-u' THEN JSON_ARRAY('M55 120 L245 120','M150 120 L150 230')
    WHEN 'hangul-eu' THEN JSON_ARRAY('M55 110 L245 110','M55 190 L245 190')
    WHEN 'hangul-i' THEN JSON_ARRAY('M150 55 L150 245')
    WHEN 'hangul-g' THEN JSON_ARRAY('M70 80 L230 80 L230 220 L70 220')
    WHEN 'hangul-n' THEN JSON_ARRAY('M70 70 L70 220 L230 220')
    WHEN 'hangul-d' THEN JSON_ARRAY('M70 80 L230 80','M150 80 L150 220','M70 220 L230 220')
    WHEN 'hangul-r' THEN JSON_ARRAY('M70 80 L230 80','M70 80 L70 150 L210 150','M210 150 L210 220 L70 220')
    WHEN 'hangul-m' THEN JSON_ARRAY('M70 80 L230 80 L230 220 L70 220 L70 80')
    WHEN 'hangul-b' THEN JSON_ARRAY('M70 80 L150 80 L150 220','M150 80 L230 80 L230 220','M70 150 L230 150')
    WHEN 'hangul-s' THEN JSON_ARRAY('M70 80 L150 220 L230 80','M150 220 L150 245')
    ELSE JSON_ARRAY('M70 80 L230 80','M150 80 L150 220','M70 220 L230 220')
  END
FROM learning_items WHERE item_type='HANGUL' AND revision=1
ON DUPLICATE KEY UPDATE strokes_json=VALUES(strokes_json);

-- 2. Từ vựng và ngữ pháp TOPIK 1.
INSERT INTO learning_items
  (code,revision,item_type,korean_text,meaning_vi,romanization,category,topik_band,pattern_text,explanation,examples_json,status)
VALUES
 ('vocab-annyeonghaseyo',1,'VOCABULARY','안녕하세요','Xin chào','annyeonghaseyo','Giao tiếp',1,NULL,'Lời chào lịch sự.','["안녕하세요? 저는 민수예요."]','PUBLISHED'),
 ('vocab-gamsahamnida',1,'VOCABULARY','감사합니다','Cảm ơn','gamsahamnida','Giao tiếp',1,NULL,'Cách nói cảm ơn trang trọng.','["도와주셔서 감사합니다."]','PUBLISHED'),
 ('vocab-haksaeng',1,'VOCABULARY','학생','Học sinh, sinh viên','haksaeng','Con người',1,NULL,'Danh từ chỉ học sinh hoặc sinh viên.','["저는 학생입니다."]','PUBLISHED'),
 ('vocab-hakgyo',1,'VOCABULARY','학교','Trường học','hakgyo','Địa điểm',1,NULL,'Nơi học tập.','["학교에 가요."]','PUBLISHED'),
 ('vocab-chingu',1,'VOCABULARY','친구','Bạn bè','chingu','Con người',1,NULL,'Người có quan hệ bạn bè.','["친구를 만나요."]','PUBLISHED'),
 ('grammar-imnida',1,'GRAMMAR','입니다','Là, thì là','imnida','Đuôi câu',1,'Danh từ + 입니다','Đuôi câu trang trọng dùng sau danh từ.','[{"korean":"저는 학생입니다.","translation":"Tôi là học sinh."}]','PUBLISHED'),
 ('grammar-eun-neun',1,'GRAMMAR','은/는','Trợ từ chủ đề','eun/neun','Trợ từ',1,'Danh từ + 은/는','Dùng 은 sau phụ âm và 는 sau nguyên âm để nêu chủ đề.','[{"korean":"저는 베트남 사람입니다.","translation":"Tôi là người Việt Nam."}]','PUBLISHED'),
 ('grammar-i-ga',1,'GRAMMAR','이/가','Trợ từ chủ ngữ','i/ga','Trợ từ',1,'Danh từ + 이/가','Dùng 이 sau phụ âm và 가 sau nguyên âm.','[{"korean":"친구가 와요.","translation":"Bạn đến."}]','PUBLISHED'),
 ('grammar-eul-reul',1,'GRAMMAR','을/를','Trợ từ tân ngữ','eul/reul','Trợ từ',1,'Danh từ + 을/를','Đánh dấu tân ngữ của động từ.','[{"korean":"한국어를 공부해요.","translation":"Tôi học tiếng Hàn."}]','PUBLISHED')
ON DUPLICATE KEY UPDATE status='PUBLISHED';

-- 3. Bảng âm phục vụ nhận diện và luyện phát âm.
INSERT INTO learning_items
  (code,revision,item_type,korean_text,meaning_vi,romanization,category,explanation,audio_url,status)
VALUES
 ('sound-vowel-a',1,'SOUND','ㅏ','Nguyên âm a','a','Nguyên âm','Miệng mở rộng, âm a.',NULL,'PUBLISHED'),
 ('sound-vowel-eo',1,'SOUND','ㅓ','Nguyên âm eo','eo','Nguyên âm','Âm eo, miệng mở tự nhiên.',NULL,'PUBLISHED'),
 ('sound-vowel-o',1,'SOUND','ㅗ','Nguyên âm o','o','Nguyên âm','Âm o tròn môi.',NULL,'PUBLISHED'),
 ('sound-vowel-u',1,'SOUND','ㅜ','Nguyên âm u','u','Nguyên âm','Âm u tròn môi.',NULL,'PUBLISHED'),
 ('sound-consonant-g',1,'SOUND','ㄱ','Âm g/k','g/k','Phụ âm','Âm bật nhẹ ở đầu âm tiết.',NULL,'PUBLISHED'),
 ('sound-consonant-n',1,'SOUND','ㄴ','Âm n','n','Phụ âm','Đầu lưỡi chạm lợi trên.',NULL,'PUBLISHED'),
 ('sound-consonant-m',1,'SOUND','ㅁ','Âm m','m','Phụ âm','Hai môi khép lại.',NULL,'PUBLISHED'),
 ('sound-consonant-s',1,'SOUND','ㅅ','Âm s','s','Phụ âm','Luồng hơi đi qua khe hẹp.',NULL,'PUBLISHED')
ON DUPLICATE KEY UPDATE status='PUBLISHED';

-- 4. Bộ học và bài học đã công bố.
INSERT INTO learning_collections (code,module_code,title,description,topik_band,display_order,status)
VALUES
 ('hangul-basic','hangul','Hangul căn bản','Nguyên âm và phụ âm nền tảng.',1,1,'PUBLISHED'),
 ('pronunciation-basic','pronunciation','Nguyên âm đơn','Luyện phát âm ㅏ, ㅓ, ㅗ, ㅜ.',1,2,'PUBLISHED'),
 ('pronunciation-compound','pronunciation','Nguyên âm ghép','Luyện các âm ghép và khẩu hình.',1,3,'PUBLISHED'),
 ('pronunciation-basic-consonants','pronunciation','Phụ âm cơ bản','Luyện nhóm phụ âm nền tảng.',1,4,'PUBLISHED'),
 ('pronunciation-aspirated','pronunciation','Phụ âm bật hơi','Phân biệt âm thường, âm bật hơi và âm căng.',1,5,'PUBLISHED'),
 ('pronunciation-final','pronunciation','Âm cuối Batchim','Luyện các quy tắc phát âm âm cuối.',1,6,'PUBLISHED'),
 ('pronunciation-linking','pronunciation','Quy tắc nối âm','Luyện nối âm trong câu tiếng Hàn.',1,7,'PUBLISHED'),
 ('reading-topik-1','reading','Đọc hiểu TOPIK I','Đoạn đọc ngắn và câu hỏi trắc nghiệm.',1,8,'PUBLISHED'),
 ('topik-1-practice','topik','Luyện thi TOPIK I','Bài luyện nghe và đọc cấp độ TOPIK I.',1,9,'PUBLISHED')
ON DUPLICATE KEY UPDATE status='PUBLISHED',title=VALUES(title),description=VALUES(description);

SET @pron_collection = (SELECT id FROM learning_collections WHERE code='pronunciation-basic');
SET @reading_collection = (SELECT id FROM learning_collections WHERE code='reading-topik-1');
SET @topik_collection = (SELECT id FROM learning_collections WHERE code='topik-1-practice');

INSERT INTO lessons
 (code,revision,collection_id,lesson_type,title,description,korean_text,translation_text,content_json,duration_seconds,display_order,status)
VALUES
 ('pron-vowels-1',1,@pron_collection,'PRONUNCIATION','Nguyên âm cơ bản','Nghe và phân biệt ㅏ, ㅓ, ㅗ, ㅜ.',NULL,NULL,JSON_OBJECT('soundCodes',JSON_ARRAY('sound-vowel-a','sound-vowel-eo','sound-vowel-o','sound-vowel-u')),300,1,'PUBLISHED'),
 ('reading-greeting-1',1,@reading_collection,'READING','Tự giới thiệu','Đọc đoạn văn giới thiệu bản thân.','안녕하세요. 저는 민수입니다. 베트남에서 왔습니다. 한국어를 공부합니다.','Xin chào. Tôi là Minsu. Tôi đến từ Việt Nam. Tôi học tiếng Hàn.',JSON_OBJECT('level','TOPIK I'),300,1,'PUBLISHED'),
 ('topik-1-set-1',1,@topik_collection,'TOPIK','Đề luyện TOPIK I số 1','Bài luyện tổng hợp nghe và đọc.',NULL,NULL,JSON_OBJECT('level','TOPIK I'),1200,1,'PUBLISHED')
ON DUPLICATE KEY UPDATE status='PUBLISHED',title=VALUES(title),description=VALUES(description),content_json=VALUES(content_json);

INSERT INTO lessons
 (code,revision,collection_id,lesson_type,title,description,content_json,duration_seconds,display_order,status)
SELECT v.code,1,c.id,'PRONUNCIATION',v.title,v.description,JSON_OBJECT('soundCodes',JSON_ARRAY()),300,1,'PUBLISHED'
FROM (SELECT 'pron-compound-1' code,'Nguyên âm ghép cơ bản' title,'Làm quen với các nguyên âm ghép.' description,'pronunciation-compound' collection_code UNION ALL
 SELECT 'pron-basic-consonants-1','Phụ âm cơ bản','Luyện nhóm phụ âm cơ bản.','pronunciation-basic-consonants' UNION ALL
 SELECT 'pron-aspirated-1','Phụ âm bật hơi','Phân biệt âm bật hơi trong tiếng Hàn.','pronunciation-aspirated' UNION ALL
 SELECT 'pron-final-1','Âm cuối Batchim','Luyện các âm cuối thường gặp.','pronunciation-final' UNION ALL
 SELECT 'pron-linking-1','Quy tắc nối âm','Luyện nối âm qua từ và câu ngắn.','pronunciation-linking') v
JOIN learning_collections c ON c.code=v.collection_code
ON DUPLICATE KEY UPDATE status='PUBLISHED',title=VALUES(title),description=VALUES(description);

SET @pron_lesson = (SELECT id FROM lessons WHERE code='pron-vowels-1' AND revision=1);
SET @reading_lesson = (SELECT id FROM lessons WHERE code='reading-greeting-1' AND revision=1);
SET @topik_lesson = (SELECT id FROM lessons WHERE code='topik-1-set-1' AND revision=1);

INSERT INTO lesson_items (lesson_id,item_id,display_order,required)
SELECT l.id,i.id,v.ord,TRUE
FROM (SELECT 'pron-compound-1' lesson_code,'sound-vowel-a' item_code,0 ord UNION ALL SELECT 'pron-compound-1','sound-vowel-eo',1 UNION ALL
 SELECT 'pron-basic-consonants-1','sound-consonant-g',0 UNION ALL SELECT 'pron-basic-consonants-1','sound-consonant-n',1 UNION ALL
 SELECT 'pron-basic-consonants-1','sound-consonant-m',2 UNION ALL SELECT 'pron-aspirated-1','sound-consonant-s',0 UNION ALL
 SELECT 'pron-final-1','sound-consonant-g',0 UNION ALL SELECT 'pron-final-1','sound-consonant-n',1 UNION ALL
 SELECT 'pron-linking-1','sound-vowel-o',0 UNION ALL SELECT 'pron-linking-1','sound-vowel-u',1) v
JOIN lessons l ON l.code=v.lesson_code AND l.revision=1
JOIN learning_items i ON i.code=v.item_code AND i.revision=1 AND i.item_type='SOUND'
ON DUPLICATE KEY UPDATE display_order=VALUES(display_order);

INSERT INTO lesson_items (lesson_id,item_id,display_order,required)
SELECT @pron_lesson,id,display_order,TRUE FROM (
 SELECT id,0 AS display_order FROM learning_items WHERE code='sound-vowel-a' AND revision=1 UNION ALL
 SELECT id,1 FROM learning_items WHERE code='sound-vowel-eo' AND revision=1 UNION ALL
 SELECT id,2 FROM learning_items WHERE code='sound-vowel-o' AND revision=1 UNION ALL
 SELECT id,3 FROM learning_items WHERE code='sound-vowel-u' AND revision=1
) x
ON DUPLICATE KEY UPDATE display_order=VALUES(display_order);

-- 5. Câu hỏi nhận diện, đọc hiểu và TOPIK.
INSERT INTO questions
 (code,revision,lesson_id,target_item_id,question_type,section_code,prompt,korean_text,explanation,display_order,status)
VALUES
 ('recognize-hangul-a',1,NULL,(SELECT id FROM learning_items WHERE code='hangul-a' AND revision=1),'MEANING_CHOICE','GENERAL','Chữ nào phát âm là a?','ㅏ','ㅏ phát âm là a.',1,'PUBLISHED'),
 ('reading-greeting-q1',1,@reading_lesson,NULL,'READING_CHOICE','READING','민수는 어디에서 왔습니까?','민수는 베트남에서 왔습니다.','Đoạn văn nói Minsu đến từ Việt Nam.',1,'PUBLISHED'),
 ('reading-greeting-q2',1,@reading_lesson,NULL,'READING_CHOICE','READING','민수는 무엇을 공부합니까?','민수는 한국어를 공부합니다.','Minsu học tiếng Hàn.',2,'PUBLISHED'),
 ('topik-1-q1',1,@topik_lesson,NULL,'MEANING_CHOICE','READING','다음 중 맞는 문장을 고르십시오.','저는 학생입니다.','Câu đúng là 저는 학생입니다.',1,'PUBLISHED'),
 ('topik-1-q2',1,@topik_lesson,NULL,'MEANING_CHOICE','READING','"감사합니다"의 뜻은 무엇입니까?','감사합니다','감사합니다 nghĩa là cảm ơn.',2,'PUBLISHED')
ON DUPLICATE KEY UPDATE status='PUBLISHED',prompt=VALUES(prompt),korean_text=VALUES(korean_text),explanation=VALUES(explanation);

INSERT INTO question_options (question_id,option_text,display_order,is_correct)
SELECT q.id, v.option_text, v.display_order, v.is_correct
FROM questions q JOIN (
 SELECT 'recognize-hangul-a' code,'ㅏ' option_text,0 display_order,1 is_correct UNION ALL SELECT 'recognize-hangul-a','ㅓ',1,0 UNION ALL SELECT 'recognize-hangul-a','ㅗ',2,0
 UNION ALL SELECT 'reading-greeting-q1','베트남',0,1 UNION ALL SELECT 'reading-greeting-q1','한국',1,0 UNION ALL SELECT 'reading-greeting-q1','미국',2,0
 UNION ALL SELECT 'reading-greeting-q2','한국어',0,1 UNION ALL SELECT 'reading-greeting-q2','영어',1,0 UNION ALL SELECT 'reading-greeting-q2','중국어',2,0
 UNION ALL SELECT 'topik-1-q1','저는 학생입니다.',0,1 UNION ALL SELECT 'topik-1-q1','저는 학교입니다.',1,0 UNION ALL SELECT 'topik-1-q1','저는 친구입니다.',2,0
 UNION ALL SELECT 'topik-1-q2','Cảm ơn',0,1 UNION ALL SELECT 'topik-1-q2','Xin chào',1,0 UNION ALL SELECT 'topik-1-q2','Xin lỗi',2,0
) v ON v.code=q.code
ON DUPLICATE KEY UPDATE option_text=VALUES(option_text),is_correct=VALUES(is_correct);

-- Thêm đủ 20 câu nhìn chữ để các lựa chọn 5, 10 và 20 câu đều hoạt động.
INSERT INTO questions
 (code,revision,lesson_id,target_item_id,question_type,section_code,prompt,explanation,display_order,status)
SELECT v.code,1,NULL,i.id,'MEANING_CHOICE','GENERAL',v.prompt,v.explanation,v.ord,'PUBLISHED'
FROM (SELECT 'recognize-a-1' code,'Chọn chữ phát âm là a.' prompt,'ㅏ phát âm là a.' explanation,1 ord,'hangul-a' item_code UNION ALL
 SELECT 'recognize-eo-1','Chọn chữ phát âm là eo.','ㅓ phát âm là eo.',2,'hangul-eo' UNION ALL
 SELECT 'recognize-o-1','Chọn chữ phát âm là o.','ㅗ phát âm là o.',3,'hangul-o' UNION ALL
 SELECT 'recognize-u-1','Chọn chữ phát âm là u.','ㅜ phát âm là u.',4,'hangul-u' UNION ALL
 SELECT 'recognize-eu-1','Chọn chữ phát âm là eu.','ㅡ phát âm là eu.',5,'hangul-eu' UNION ALL
 SELECT 'recognize-i-1','Chọn chữ phát âm là i.','ㅣ phát âm là i.',6,'hangul-i' UNION ALL
 SELECT 'recognize-g-1','Chọn phụ âm g/k.','ㄱ là phụ âm g/k.',7,'hangul-g' UNION ALL
 SELECT 'recognize-n-1','Chọn phụ âm n.','ㄴ là phụ âm n.',8,'hangul-n' UNION ALL
 SELECT 'recognize-d-1','Chọn phụ âm d/t.','ㄷ là phụ âm d/t.',9,'hangul-d' UNION ALL
 SELECT 'recognize-r-1','Chọn phụ âm r/l.','ㄹ là phụ âm r/l.',10,'hangul-r' UNION ALL
 SELECT 'recognize-m-1','Chọn phụ âm m.','ㅁ là phụ âm m.',11,'hangul-m' UNION ALL
 SELECT 'recognize-b-1','Chọn phụ âm b/p.','ㅂ là phụ âm b/p.',12,'hangul-b' UNION ALL
 SELECT 'recognize-s-1','Chọn phụ âm s.','ㅅ là phụ âm s.',13,'hangul-s' UNION ALL
 SELECT 'recognize-j-1','Chọn phụ âm j.','ㅈ là phụ âm j.',14,'hangul-j' UNION ALL
 SELECT 'recognize-a-2','Trong các chữ sau, đâu là a?','ㅏ là a.',15,'hangul-a' UNION ALL
 SELECT 'recognize-eo-2','Trong các chữ sau, đâu là eo?','ㅓ là eo.',16,'hangul-eo' UNION ALL
 SELECT 'recognize-o-2','Trong các chữ sau, đâu là o?','ㅗ là o.',17,'hangul-o' UNION ALL
 SELECT 'recognize-u-2','Trong các chữ sau, đâu là u?','ㅜ là u.',18,'hangul-u' UNION ALL
 SELECT 'recognize-g-2','Trong các chữ sau, đâu là g/k?','ㄱ là g/k.',19,'hangul-g' UNION ALL
 SELECT 'recognize-n-2','Trong các chữ sau, đâu là n?','ㄴ là n.',20,'hangul-n') v
 JOIN learning_items i ON i.code=v.item_code AND i.item_type='HANGUL' AND i.revision=1
ON DUPLICATE KEY UPDATE status='PUBLISHED',prompt=VALUES(prompt),explanation=VALUES(explanation);

INSERT INTO question_options (question_id,option_text,display_order,is_correct)
SELECT q.id, v.option_text, v.display_order, v.is_correct
FROM questions q JOIN (
 SELECT 'recognize-a-1' code,'ㅏ' option_text,0 display_order,1 is_correct UNION ALL SELECT 'recognize-a-1','ㅓ',1,0 UNION ALL SELECT 'recognize-a-1','ㅗ',2,0
 UNION ALL SELECT 'recognize-eo-1','ㅓ',0,1 UNION ALL SELECT 'recognize-eo-1','ㅏ',1,0 UNION ALL SELECT 'recognize-eo-1','ㅜ',2,0
 UNION ALL SELECT 'recognize-o-1','ㅗ',0,1 UNION ALL SELECT 'recognize-o-1','ㅜ',1,0 UNION ALL SELECT 'recognize-o-1','ㅡ',2,0
 UNION ALL SELECT 'recognize-u-1','ㅜ',0,1 UNION ALL SELECT 'recognize-u-1','ㅗ',1,0 UNION ALL SELECT 'recognize-u-1','ㅓ',2,0
 UNION ALL SELECT 'recognize-eu-1','ㅡ',0,1 UNION ALL SELECT 'recognize-eu-1','ㅣ',1,0 UNION ALL SELECT 'recognize-eu-1','ㅏ',2,0
 UNION ALL SELECT 'recognize-i-1','ㅣ',0,1 UNION ALL SELECT 'recognize-i-1','ㅡ',1,0 UNION ALL SELECT 'recognize-i-1','ㅏ',2,0
 UNION ALL SELECT 'recognize-g-1','ㄱ',0,1 UNION ALL SELECT 'recognize-g-1','ㄴ',1,0 UNION ALL SELECT 'recognize-g-1','ㄷ',2,0
 UNION ALL SELECT 'recognize-n-1','ㄴ',0,1 UNION ALL SELECT 'recognize-n-1','ㄱ',1,0 UNION ALL SELECT 'recognize-n-1','ㅁ',2,0
 UNION ALL SELECT 'recognize-d-1','ㄷ',0,1 UNION ALL SELECT 'recognize-d-1','ㄱ',1,0 UNION ALL SELECT 'recognize-d-1','ㄴ',2,0
 UNION ALL SELECT 'recognize-r-1','ㄹ',0,1 UNION ALL SELECT 'recognize-r-1','ㅂ',1,0 UNION ALL SELECT 'recognize-r-1','ㅅ',2,0
 UNION ALL SELECT 'recognize-m-1','ㅁ',0,1 UNION ALL SELECT 'recognize-m-1','ㄴ',1,0 UNION ALL SELECT 'recognize-m-1','ㅂ',2,0
 UNION ALL SELECT 'recognize-b-1','ㅂ',0,1 UNION ALL SELECT 'recognize-b-1','ㅁ',1,0 UNION ALL SELECT 'recognize-b-1','ㅅ',2,0
 UNION ALL SELECT 'recognize-s-1','ㅅ',0,1 UNION ALL SELECT 'recognize-s-1','ㅈ',1,0 UNION ALL SELECT 'recognize-s-1','ㄹ',2,0
 UNION ALL SELECT 'recognize-j-1','ㅈ',0,1 UNION ALL SELECT 'recognize-j-1','ㅅ',1,0 UNION ALL SELECT 'recognize-j-1','ㄱ',2,0
 UNION ALL SELECT 'recognize-a-2','ㅏ',0,1 UNION ALL SELECT 'recognize-a-2','ㅓ',1,0 UNION ALL SELECT 'recognize-a-2','ㅣ',2,0
 UNION ALL SELECT 'recognize-eo-2','ㅓ',0,1 UNION ALL SELECT 'recognize-eo-2','ㅗ',1,0 UNION ALL SELECT 'recognize-eo-2','ㅡ',2,0
 UNION ALL SELECT 'recognize-o-2','ㅗ',0,1 UNION ALL SELECT 'recognize-o-2','ㅜ',1,0 UNION ALL SELECT 'recognize-o-2','ㅏ',2,0
 UNION ALL SELECT 'recognize-u-2','ㅜ',0,1 UNION ALL SELECT 'recognize-u-2','ㅗ',1,0 UNION ALL SELECT 'recognize-u-2','ㅓ',2,0
 UNION ALL SELECT 'recognize-g-2','ㄱ',0,1 UNION ALL SELECT 'recognize-g-2','ㄷ',1,0 UNION ALL SELECT 'recognize-g-2','ㅁ',2,0
 UNION ALL SELECT 'recognize-n-2','ㄴ',0,1 UNION ALL SELECT 'recognize-n-2','ㄹ',1,0 UNION ALL SELECT 'recognize-n-2','ㅂ',2,0
) v ON v.code=q.code
ON DUPLICATE KEY UPDATE option_text=VALUES(option_text),is_correct=VALUES(is_correct);

-- Recognition UI hiển thị prompt bằng cỡ chữ Hangul lớn; prompt phải là ký tự,
-- không phải câu hướng dẫn. Lấy đúng ký tự từ learning_items.
UPDATE questions q
JOIN learning_items i ON i.id=q.target_item_id AND i.item_type='HANGUL' AND i.revision=1
SET q.prompt=i.korean_text
WHERE q.code LIKE 'recognize-%' OR q.code='recognize-hangul-a';

-- 20 câu nghe. Khi chưa có file audio, FE đọc prompt từ DB bằng giọng ko-KR.
INSERT INTO questions
 (code,revision,question_type,section_code,prompt,explanation,display_order,status)
VALUES
 ('listen-a-1',1,'LISTENING_CHOICE','GENERAL','아','Âm nghe là 아.',1,'PUBLISHED'),
 ('listen-eo-1',1,'LISTENING_CHOICE','GENERAL','어','Âm nghe là 어.',2,'PUBLISHED'),
 ('listen-o-1',1,'LISTENING_CHOICE','GENERAL','오','Âm nghe là 오.',3,'PUBLISHED'),
 ('listen-u-1',1,'LISTENING_CHOICE','GENERAL','우','Âm nghe là 우.',4,'PUBLISHED'),
 ('listen-ga-1',1,'LISTENING_CHOICE','GENERAL','가','Âm nghe là 가.',5,'PUBLISHED'),
 ('listen-na-1',1,'LISTENING_CHOICE','GENERAL','나','Âm nghe là 나.',6,'PUBLISHED'),
 ('listen-da-1',1,'LISTENING_CHOICE','GENERAL','다','Âm nghe là 다.',7,'PUBLISHED'),
 ('listen-ra-1',1,'LISTENING_CHOICE','GENERAL','라','Âm nghe là 라.',8,'PUBLISHED'),
 ('listen-ma-1',1,'LISTENING_CHOICE','GENERAL','마','Âm nghe là 마.',9,'PUBLISHED'),
 ('listen-ba-1',1,'LISTENING_CHOICE','GENERAL','바','Âm nghe là 바.',10,'PUBLISHED'),
 ('listen-sa-1',1,'LISTENING_CHOICE','GENERAL','사','Âm nghe là 사.',11,'PUBLISHED'),
 ('listen-ja-1',1,'LISTENING_CHOICE','GENERAL','자','Âm nghe là 자.',12,'PUBLISHED'),
 ('listen-annyeong-1',1,'LISTENING_CHOICE','GENERAL','안녕','Âm nghe là 안녕.',13,'PUBLISHED'),
 ('listen-hakgyo-1',1,'LISTENING_CHOICE','GENERAL','학교','Âm nghe là 학교.',14,'PUBLISHED'),
 ('listen-haksaeng-1',1,'LISTENING_CHOICE','GENERAL','학생','Âm nghe là 학생.',15,'PUBLISHED'),
 ('listen-chingu-1',1,'LISTENING_CHOICE','GENERAL','친구','Âm nghe là 친구.',16,'PUBLISHED'),
 ('listen-hangugeo-1',1,'LISTENING_CHOICE','GENERAL','한국어','Âm nghe là 한국어.',17,'PUBLISHED'),
 ('listen-gamsahamnida-1',1,'LISTENING_CHOICE','GENERAL','감사합니다','Âm nghe là 감사합니다.',18,'PUBLISHED'),
 ('listen-annyeonghaseyo-1',1,'LISTENING_CHOICE','GENERAL','안녕하세요','Âm nghe là 안녕하세요.',19,'PUBLISHED'),
 ('listen-uyu-1',1,'LISTENING_CHOICE','GENERAL','우유','Âm nghe là 우유.',20,'PUBLISHED')
ON DUPLICATE KEY UPDATE prompt=VALUES(prompt),explanation=VALUES(explanation),status='PUBLISHED';

INSERT INTO question_options (question_id,option_text,display_order,is_correct)
SELECT q.id,v.option_text,v.display_order,v.is_correct FROM questions q JOIN (
 SELECT 'listen-a-1' code,'아' option_text,0 display_order,1 is_correct UNION ALL SELECT 'listen-a-1','어',1,0 UNION ALL SELECT 'listen-a-1','오',2,0
 UNION ALL SELECT 'listen-eo-1','어',0,1 UNION ALL SELECT 'listen-eo-1','아',1,0 UNION ALL SELECT 'listen-eo-1','우',2,0
 UNION ALL SELECT 'listen-o-1','오',0,1 UNION ALL SELECT 'listen-o-1','우',1,0 UNION ALL SELECT 'listen-o-1','어',2,0
 UNION ALL SELECT 'listen-u-1','우',0,1 UNION ALL SELECT 'listen-u-1','오',1,0 UNION ALL SELECT 'listen-u-1','아',2,0
 UNION ALL SELECT 'listen-ga-1','가',0,1 UNION ALL SELECT 'listen-ga-1','나',1,0 UNION ALL SELECT 'listen-ga-1','다',2,0
 UNION ALL SELECT 'listen-na-1','나',0,1 UNION ALL SELECT 'listen-na-1','가',1,0 UNION ALL SELECT 'listen-na-1','마',2,0
 UNION ALL SELECT 'listen-da-1','다',0,1 UNION ALL SELECT 'listen-da-1','가',1,0 UNION ALL SELECT 'listen-da-1','나',2,0
 UNION ALL SELECT 'listen-ra-1','라',0,1 UNION ALL SELECT 'listen-ra-1','마',1,0 UNION ALL SELECT 'listen-ra-1','바',2,0
 UNION ALL SELECT 'listen-ma-1','마',0,1 UNION ALL SELECT 'listen-ma-1','나',1,0 UNION ALL SELECT 'listen-ma-1','라',2,0
 UNION ALL SELECT 'listen-ba-1','바',0,1 UNION ALL SELECT 'listen-ba-1','마',1,0 UNION ALL SELECT 'listen-ba-1','사',2,0
 UNION ALL SELECT 'listen-sa-1','사',0,1 UNION ALL SELECT 'listen-sa-1','자',1,0 UNION ALL SELECT 'listen-sa-1','라',2,0
 UNION ALL SELECT 'listen-ja-1','자',0,1 UNION ALL SELECT 'listen-ja-1','사',1,0 UNION ALL SELECT 'listen-ja-1','가',2,0
 UNION ALL SELECT 'listen-annyeong-1','안녕',0,1 UNION ALL SELECT 'listen-annyeong-1','안녕하세요',1,0 UNION ALL SELECT 'listen-annyeong-1','감사합니다',2,0
 UNION ALL SELECT 'listen-hakgyo-1','학교',0,1 UNION ALL SELECT 'listen-hakgyo-1','학생',1,0 UNION ALL SELECT 'listen-hakgyo-1','친구',2,0
 UNION ALL SELECT 'listen-haksaeng-1','학생',0,1 UNION ALL SELECT 'listen-haksaeng-1','학교',1,0 UNION ALL SELECT 'listen-haksaeng-1','친구',2,0
 UNION ALL SELECT 'listen-chingu-1','친구',0,1 UNION ALL SELECT 'listen-chingu-1','학생',1,0 UNION ALL SELECT 'listen-chingu-1','학교',2,0
 UNION ALL SELECT 'listen-hangugeo-1','한국어',0,1 UNION ALL SELECT 'listen-hangugeo-1','한국',1,0 UNION ALL SELECT 'listen-hangugeo-1','한국인',2,0
 UNION ALL SELECT 'listen-gamsahamnida-1','감사합니다',0,1 UNION ALL SELECT 'listen-gamsahamnida-1','안녕하세요',1,0 UNION ALL SELECT 'listen-gamsahamnida-1','안녕',2,0
 UNION ALL SELECT 'listen-annyeonghaseyo-1','안녕하세요',0,1 UNION ALL SELECT 'listen-annyeonghaseyo-1','안녕',1,0 UNION ALL SELECT 'listen-annyeonghaseyo-1','감사합니다',2,0
 UNION ALL SELECT 'listen-uyu-1','우유',0,1 UNION ALL SELECT 'listen-uyu-1','오이',1,0 UNION ALL SELECT 'listen-uyu-1','오늘',2,0
) v ON v.code=q.code
ON DUPLICATE KEY UPDATE option_text=VALUES(option_text),is_correct=VALUES(is_correct);

-- 6. Video Shadowing tiếng Hàn.
INSERT INTO learning_collections
 (code,module_code,title,description,topik_band,display_order,status)
VALUES
 ('shadowing-korean-beginner','shadowing','Hội thoại chào hỏi tiếng Hàn','Luyện nghe và nhắc lại các câu chào hỏi cơ bản.',1,1,'PUBLISHED')
ON DUPLICATE KEY UPDATE status='PUBLISHED',title=VALUES(title),description=VALUES(description);

INSERT INTO lessons
 (code,revision,collection_id,lesson_type,title,description,korean_text,translation_text,video_url,content_json,exam_group,duration_seconds,display_order,status)
SELECT
 'shadowing-korean-greetings',1,id,'SHADOWING','Chào hỏi và tự giới thiệu',
 'Luyện nghe, đọc phụ đề và nhắc lại các câu giao tiếp đầu tiên.',
 '안녕하세요. 저는 민수입니다. 만나서 반갑습니다.',
 'Xin chào. Tôi là Minsu. Rất vui được gặp bạn.',
 'https://www.youtube.com/watch?v=c3lzZkgKZYo',
 JSON_OBJECT(
   'title','Chào hỏi và tự giới thiệu',
   'author','Korean beginner conversation',
   'videoId','c3lzZkgKZYo',
   'cues',JSON_ARRAY(
     JSON_OBJECT('start',88,'korean','안녕하세요','romanization','annyeonghaseyo','meaning','Xin chào.'),
     JSON_OBJECT('start',116,'korean','저는 민수입니다','romanization','jeoneun Minsu-imnida','meaning','Tôi là Minsu.'),
     JSON_OBJECT('start',159,'korean','만나서 반갑습니다','romanization','mannaseo bangapseumnida','meaning','Rất vui được gặp bạn.'),
     JSON_OBJECT('start',212,'korean','잘 부탁드립니다','romanization','jal butakdeurimnida','meaning','Mong bạn giúp đỡ.'),
     JSON_OBJECT('start',243,'korean','감사합니다','romanization','gamsahamnida','meaning','Cảm ơn.')
   ),
   'end',270
 ),
 NULL,270,1,'PUBLISHED'
FROM learning_collections WHERE code='shadowing-korean-beginner'
ON DUPLICATE KEY UPDATE
 title=VALUES(title),description=VALUES(description),korean_text=VALUES(korean_text),
 translation_text=VALUES(translation_text),video_url=VALUES(video_url),content_json=VALUES(content_json),status='PUBLISHED';

-- 7. Tài nguyên học tiếng Hàn.
INSERT INTO resource_links
 (code,resource_type,title,description,category,source_url,details_json,published_at,display_order,status)
VALUES
 ('library-korean-drive','LIBRARY','Kho học liệu tiếng Hàn','Tài liệu học tiếng Hàn được quản lý trên Google Drive.','Google Drive','https://drive.google.com/drive/folders/1RriNxY7Wb-Zq1sxnw4bFIzlZcvp13NHI',JSON_OBJECT(),UTC_TIMESTAMP(),1,'PUBLISHED'),
 ('book-korean-basic-1','BOOK','Giáo trình tiếng Hàn tổng hợp 1','Tài liệu nhập môn dành cho người mới học.','TOPIK I','https://nuri.iksi.or.kr/',JSON_OBJECT('publisher','Đại học Quốc gia Seoul','seller','Nền tảng Nuri King Sejong'),UTC_TIMESTAMP(),1,'PUBLISHED'),
 ('podcast-korean-beginner-1','PODCAST','Hội thoại tiếng Hàn cho người mới','Luyện nghe câu chào hỏi và tự giới thiệu.','Nghe','https://talktomeinkorean.com/',JSON_OBJECT('channel','Talk To Me In Korean','platform','Website','videoId',''),UTC_TIMESTAMP(),1,'PUBLISHED')
ON DUPLICATE KEY UPDATE
 status='PUBLISHED',title=VALUES(title),description=VALUES(description),
 category=VALUES(category),source_url=VALUES(source_url),details_json=VALUES(details_json),
 published_at=VALUES(published_at),display_order=VALUES(display_order);

INSERT INTO blog_articles
 (slug,title,category,preview,cover_json,sections_json,published_at,status)
VALUES
 ('bat-dau-hoc-hangul','Bắt đầu học Hangul trong 7 ngày','Hangul','Lộ trình ngắn giúp người mới làm quen với nguyên âm, phụ âm và cách ghép âm tiết.',JSON_ARRAY('한','가'),JSON_ARRAY(JSON_OBJECT('title','Ngày 1: Nguyên âm','text','Học ㅏ, ㅓ, ㅗ, ㅜ và đọc thành tiếng.'),JSON_OBJECT('title','Ngày 2: Phụ âm','text','Luyện ㄱ, ㄴ, ㄷ, ㄹ, ㅁ, ㅂ, ㅅ, ㅈ.'),JSON_OBJECT('title','Ngày 3: Ghép âm tiết','text','Ghép phụ âm đầu, nguyên âm và phụ âm cuối thành một khối âm tiết.')),UTC_TIMESTAMP(),'PUBLISHED')
 ON DUPLICATE KEY UPDATE status='PUBLISHED',title=VALUES(title),preview=VALUES(preview),sections_json=VALUES(sections_json);

INSERT INTO tutor_profiles
 (code,display_name,initials,credential,locations_json,subjects_json,class_title,class_description,class_format,display_order,status)
VALUES
 ('tutor-korean-foundation','Nguyễn Minh Anh','MA','TOPIK 6, 4 năm hướng dẫn người Việt học tiếng Hàn',JSON_ARRAY('Hà Nội','Online'),JSON_ARRAY('Hangul','TOPIK I','Giao tiếp'), 'Lớp nền tảng Hangul và TOPIK I','Luyện đọc, phát âm và mẫu câu cơ bản theo lộ trình cá nhân.','Online · 60 phút',1,'PUBLISHED')
ON DUPLICATE KEY UPDATE status='PUBLISHED',display_name=VALUES(display_name),class_description=VALUES(class_description);

COMMIT;
