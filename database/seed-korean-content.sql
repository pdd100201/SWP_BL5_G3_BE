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
 ('pronunciation-basic','pronunciation','Lộ trình phát âm tiếng Hàn','Luyện phân biệt nguyên âm và phụ âm.',1,2,'PUBLISHED'),
 ('reading-topik-1','reading','Đọc hiểu TOPIK I','Đoạn đọc ngắn và câu hỏi trắc nghiệm.',1,3,'PUBLISHED'),
 ('topik-1-practice','topik','Luyện thi TOPIK I','Bài luyện nghe và đọc cấp độ TOPIK I.',1,4,'PUBLISHED')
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

SET @pron_lesson = (SELECT id FROM lessons WHERE code='pron-vowels-1' AND revision=1);
SET @reading_lesson = (SELECT id FROM lessons WHERE code='reading-greeting-1' AND revision=1);
SET @topik_lesson = (SELECT id FROM lessons WHERE code='topik-1-set-1' AND revision=1);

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

-- 6. Tài nguyên học tiếng Hàn.
INSERT INTO resource_links
 (code,resource_type,title,description,category,source_url,details_json,published_at,display_order,status)
VALUES
 ('library-korean-pronunciation','LIBRARY','Tài liệu phát âm tiếng Hàn','Bảng nguyên âm và phụ âm Hangul cơ bản.','Phát âm','/pronunciation',JSON_OBJECT('path','/pronunciation'),UTC_TIMESTAMP(),1,'PUBLISHED'),
 ('book-korean-basic-1','BOOK','Giáo trình tiếng Hàn tổng hợp 1','Tài liệu nhập môn dành cho người mới học.','TOPIK I','https://nuri.iksi.or.kr/',JSON_OBJECT('publisher','Đại học Quốc gia Seoul','seller','Nền tảng Nuri King Sejong'),UTC_TIMESTAMP(),1,'PUBLISHED'),
 ('podcast-korean-beginner-1','PODCAST','Hội thoại tiếng Hàn cho người mới','Luyện nghe câu chào hỏi và tự giới thiệu.','Nghe','https://talktomeinkorean.com/',JSON_OBJECT('channel','Talk To Me In Korean','platform','Website','videoId',''),UTC_TIMESTAMP(),1,'PUBLISHED')
ON DUPLICATE KEY UPDATE status='PUBLISHED',title=VALUES(title),description=VALUES(description);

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
