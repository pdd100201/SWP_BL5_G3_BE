import { writeFileSync } from 'node:fs'
import { practiceLetters } from '../../../SWP_BL5_G3_FE/src/features/hangul/writing/practiceLetters.js'
import { demoStages } from '../../../SWP_BL5_G3_FE/src/features/pronunciation/pronunciationDemo.js'
import { lesson as shadowing } from '../../../SWP_BL5_G3_FE/src/features/shadowing/lesson.js'

const q = value => "'" + String(value).replaceAll("'", "''") + "'"
const json = value => `CAST(${q(JSON.stringify(value))} AS JSON)`
const lines = [
  '-- Demo learning content for the DB_v3.sql schema. Run after correct-hangul-yu.sql.',
  '-- Stable demo codes make this script repeatable. Existing content and learner data are kept.',
  'SET NAMES utf8mb4;',
  'START TRANSACTION;',
]
const add = statement => lines.push(statement + ';')
const collection = (code, module, title, description, order, level = 'NULL') => add(`INSERT INTO learning_collections (code,module_code,title,description,topik_band,display_order,status) VALUES (${q(code)},${q(module)},${q(title)},${q(description)},${level},${order},'PUBLISHED') ON DUPLICATE KEY UPDATE code=code`)
const item = ({code, type, text, meaning = '', romanization = '', category = '', level = 'NULL', pattern = '', explanation = '', examples = []}) => add(`INSERT INTO learning_items (code,revision,item_type,korean_text,meaning_vi,romanization,category,topik_band,pattern_text,explanation,examples_json,status) VALUES (${q(code)},1,${q(type)},${q(text)},${q(meaning)},${q(romanization)},${q(category)},${level},${q(pattern)},${q(explanation)},${json(examples)},'PUBLISHED') ON DUPLICATE KEY UPDATE code=code`)
const lesson = ({code, collectionCode, type, title, description = '', korean = '', translation = '', content = {}, video = '', examGroup = 'NULL', duration = 'NULL', order = 0}) => add(`INSERT INTO lessons (code,revision,collection_id,lesson_type,title,description,korean_text,translation_text,video_url,content_json,exam_group,duration_seconds,display_order,status) SELECT ${q(code)},1,c.id,${q(type)},${q(title)},${q(description)},${q(korean)},${q(translation)},${q(video)},${json(content)},${examGroup},${duration},${order},'PUBLISHED' FROM learning_collections c WHERE c.code=${q(collectionCode)} AND NOT EXISTS (SELECT 1 FROM lessons existing WHERE existing.code=${q(code)} AND existing.revision=1)`)
const link = (lessonCode, itemCode, order) => add(`INSERT INTO lesson_items (lesson_id,item_id,display_order) SELECT l.id,i.id,${order} FROM lessons l JOIN learning_items i ON i.code=${q(itemCode)} AND i.revision=1 WHERE l.code=${q(lessonCode)} AND l.revision=1 ON DUPLICATE KEY UPDATE lesson_id=lesson_id`)
const question = ({code, lessonCode = null, targetCode = null, type, section, prompt, korean = '', explanation = '', order = 0, choices, correct}) => {
  const lessonId = lessonCode ? `(SELECT id FROM lessons WHERE code=${q(lessonCode)} AND revision=1)` : 'NULL'
  const targetId = targetCode ? `(SELECT id FROM learning_items WHERE code=${q(targetCode)} AND revision=1)` : 'NULL'
  add(`INSERT INTO questions (code,revision,lesson_id,target_item_id,question_type,section_code,prompt,korean_text,explanation,display_order,status) VALUES (${q(code)},1,${lessonId},${targetId},${q(type)},${q(section)},${q(prompt)},${q(korean)},${q(explanation)},${order},'PUBLISHED') ON DUPLICATE KEY UPDATE code=code`)
  choices.forEach((choice, index) => add(`INSERT INTO question_options (question_id,option_text,display_order,is_correct) SELECT id,${q(choice)},${index},${index === correct ? 1 : 0} FROM questions WHERE code=${q(code)} AND revision=1 ON DUPLICATE KEY UPDATE question_id=question_id`))
}

collection('demo-hangul', 'hangul', 'Bảng chữ cái Hangul', 'Luyện viết và nhận diện các phụ âm, nguyên âm cơ bản.', 1)
for (const [index, letter] of practiceLetters.entries()) {
  // DB_v3.sql already contains this published letter. The repair script fixes its paths.
  if (letter.text === 'ㅠ') continue
  const code = `demo-hangul-${index + 1}`
  item({code, type: 'HANGUL', text: letter.text, meaning: letter.meaning, explanation: letter.note, examples: {word: letter.word, sound: letter.sound}})
  add(`INSERT INTO writing_templates (item_id,canvas_width,canvas_height,strokes_json) SELECT id,300,300,${json(letter.paths)} FROM learning_items WHERE code=${q(code)} AND revision=1 ON DUPLICATE KEY UPDATE item_id=item_id`)
}
lesson({code: 'demo-hangul-basics', collectionCode: 'demo-hangul', type: 'WRITING', title: 'Viết chữ Hangul cơ bản', description: 'Luyện thứ tự nét của 24 chữ cái cơ bản.', order: 1})
practiceLetters.forEach((letter, index) => link('demo-hangul-basics', letter.text === 'ㅠ' ? 'b82df2ed-e83a-40da-befd-8dd9b9374781' : `demo-hangul-${index + 1}`, index))
for (const [index, letter] of practiceLetters.slice(0, 5).entries()) {
  question({code: `demo-recognition-${index + 1}`, targetCode: `demo-hangul-${index + 1}`, type: 'MEANING_CHOICE', section: 'GENERAL', prompt: `Chọn âm đọc đúng của chữ ${letter.text}.`, korean: letter.text, explanation: `${letter.text} đọc là ${letter.sound}.`, order: index, choices: [letter.sound, practiceLetters[(index + 1) % 5].sound, practiceLetters[(index + 2) % 5].sound], correct: 0})
}

for (const [stageIndex, stage] of demoStages.entries()) {
  const stageCode = `demo-pronunciation-stage-${stageIndex + 1}`
  const lessonCode = `demo-pronunciation-lesson-${stageIndex + 1}`
  collection(stageCode, 'pronunciation', stage.title, stage.description, 10 + stageIndex)
  lesson({code: lessonCode, collectionCode: stageCode, type: 'PRONUNCIATION', title: stage.title, description: stage.description, order: stageIndex + 1})
  stage.lessons[0].sounds.forEach((sound, soundIndex) => {
    const code = `${lessonCode}-sound-${soundIndex + 1}`
    item({code, type: 'SOUND', text: sound.hangul, category: stage.title, explanation: sound.guidance})
    link(lessonCode, code, soundIndex)
  })
}

const tests = [
  {code: 'demo-topik-i', level: 'TOPIK I', title: 'TOPIK I · Sinh hoạt hằng ngày', duration: 10, questions: [
    {section: 'Nghe', audio: '학교에 가요.', prompt: 'Người nói đi đâu?', options: ['Trường học', 'Bệnh viện', 'Siêu thị'], correct: 0},
    {section: 'Nghe', audio: '물을 마셔요.', prompt: 'Người nói uống gì?', options: ['Cà phê', 'Nước', 'Sữa'], correct: 1},
    {section: 'Đọc', korean: '저는 책을 읽어요.', prompt: 'Người nói đang làm gì?', options: ['Đọc sách', 'Mua sách', 'Viết thư'], correct: 0},
    {section: 'Đọc', korean: '오늘은 월요일입니다.', prompt: 'Hôm nay là thứ mấy?', options: ['Thứ Hai', 'Thứ Ba', 'Chủ nhật'], correct: 0},
  ]},
  {code: 'demo-topik-ii', level: 'TOPIK II', title: 'TOPIK II · Thông báo và kế hoạch', duration: 15, questions: [
    {section: 'Nghe', audio: '비가 와서 등산을 취소했어요.', prompt: 'Vì sao chuyến leo núi bị hủy?', options: ['Trời mưa', 'Không đủ người', 'Đường xa'], correct: 0},
    {section: 'Nghe', audio: '회의는 세 시에 시작합니다.', prompt: 'Cuộc họp bắt đầu lúc mấy giờ?', options: ['Hai giờ', 'Ba giờ', 'Bốn giờ'], correct: 1},
    {section: 'Đọc', korean: '도서관은 다음 주부터 한 시간 일찍 문을 닫습니다.', prompt: 'Thư viện thay đổi điều gì?', options: ['Mở sớm hơn', 'Đóng sớm hơn', 'Nghỉ cả tuần'], correct: 1},
    {section: 'Đọc', korean: '예약을 변경하려면 하루 전에 연락해 주세요.', prompt: 'Cần liên hệ trước bao lâu để đổi lịch?', options: ['Một giờ', 'Một ngày', 'Một tuần'], correct: 1},
  ]},
]
collection('managed-topik', 'topik', 'Đề thi TOPIK', 'Bộ đề luyện nghe và đọc.', 30)
for (const [testIndex, test] of tests.entries()) {
  lesson({code: test.code, collectionCode: 'managed-topik', type: 'TOPIK', title: test.title, description: 'Đề mẫu có đáp án và giải thích sau khi nộp.', content: test, examGroup: q(test.level === 'TOPIK I' ? 'TOPIK_I' : 'TOPIK_II'), duration: test.duration * 60, order: testIndex + 1})
  test.questions.forEach((entry, index) => question({code: `${test.code}-q${index + 1}`, lessonCode: test.code, type: entry.section === 'Nghe' ? 'LISTENING_CHOICE' : 'READING_CHOICE', section: entry.section === 'Nghe' ? 'LISTENING' : 'READING', prompt: entry.prompt, korean: entry.korean ?? entry.audio, explanation: `Đáp án: ${entry.options[entry.correct]}.`, order: index, choices: entry.options, correct: entry.correct}))
}

collection('managed-shadowing', 'shadowing', 'Video Shadowing', 'Luyện nghe và nhắc lại theo video.', 31)
lesson({code: 'demo-shadowing-greetings', collectionCode: 'managed-shadowing', type: 'SHADOWING', title: shadowing.title, description: 'Hội thoại chào hỏi cơ bản.', video: `https://www.youtube.com/watch?v=${shadowing.videoId}`, content: shadowing, duration: shadowing.end, order: 1})

collection('demo-grammar', 'grammar', 'Ngữ pháp sơ cấp', 'Các cấu trúc thông dụng trong hội thoại.', 40, 1)
const grammar = [
  {code: 'demo-grammar-eun-neun', title: '은/는', meaning: 'Tiểu từ chủ đề', pattern: 'Danh từ + 은/는', explanation: '은 dùng sau phụ âm cuối; 는 dùng sau nguyên âm.', examples: [{korean: '저는 학생이에요.', meaning: 'Tôi là học sinh.'}]},
  {code: 'demo-grammar-i-ga', title: '이/가', meaning: 'Tiểu từ chủ ngữ', pattern: 'Danh từ + 이/가', explanation: '이 dùng sau phụ âm cuối; 가 dùng sau nguyên âm.', examples: [{korean: '친구가 와요.', meaning: 'Bạn đến.'}]},
  {code: 'demo-grammar-eoyo', title: '아요/어요', meaning: 'Đuôi câu lịch sự', pattern: 'Động từ + 아요/어요', explanation: 'Kết thúc câu ở mức lịch sự thân mật.', examples: [{korean: '책을 읽어요.', meaning: 'Tôi đọc sách.'}]},
]
lesson({code: 'demo-grammar-basics', collectionCode: 'demo-grammar', type: 'GRAMMAR', title: 'Ngữ pháp nền tảng', order: 1})
grammar.forEach((entry, index) => {
  item({code: entry.code, type: 'GRAMMAR', text: entry.title, meaning: entry.meaning, category: 'Sơ cấp', level: 1, pattern: entry.pattern, explanation: entry.explanation, examples: entry.examples})
  link('demo-grammar-basics', entry.code, index)
})

collection('demo-reading', 'reading', 'Đọc hiểu sơ cấp', 'Đoạn văn ngắn kèm câu hỏi.', 41, 1)
lesson({code: 'demo-reading-daily', collectionCode: 'demo-reading', type: 'READING', title: 'Một ngày ở thư viện', description: 'Đọc một đoạn văn ngắn và trả lời câu hỏi.', korean: '오늘은 토요일입니다. 저는 친구와 도서관에 갑니다. 도서관에서 한국어 책을 읽습니다.', translation: 'Hôm nay là thứ Bảy. Tôi đến thư viện cùng bạn. Tôi đọc sách tiếng Hàn ở thư viện.', order: 1})
question({code: 'demo-reading-daily-q1', lessonCode: 'demo-reading-daily', type: 'READING_CHOICE', section: 'READING', prompt: 'Người nói đi đâu?', explanation: 'Đoạn văn viết 도서관에 갑니다: đi đến thư viện.', choices: ['Thư viện', 'Trường học', 'Công viên'], correct: 0})
question({code: 'demo-reading-daily-q2', lessonCode: 'demo-reading-daily', type: 'READING_CHOICE', section: 'READING', prompt: 'Người nói đọc sách gì?', explanation: '한국어 책 nghĩa là sách tiếng Hàn.', order: 1, choices: ['Sách tiếng Hàn', 'Sách tiếng Anh', 'Truyện tranh'], correct: 0})

const resources = [
  ['demo-library-hangul','LIBRARY','Luyện viết Hangul','24 chữ cái cơ bản và thứ tự nét.','Hangul',null,{path:'/practise'}],
  ['demo-library-topik','LIBRARY','Luyện thi TOPIK','Đề nghe và đọc có chấm điểm.','TOPIK',null,{path:'/learn/topik'}],
  ['demo-book-reading','BOOK','Easy Korean Reading for Beginners','Sách luyện đọc tiếng Hàn cho người mới bắt đầu.','Sách','https://store.talktomeinkorean.com/products/easy-korean-reading-for-beginners',{publisher:'Talk To Me In Korean',seller:'TTMIK Books'}],
  ['demo-podcast-hangul','PODCAST','Học bảng chữ cái Hangul','Bài nghe giới thiệu cách đọc và ghép chữ Hangul.','Podcast','https://www.youtube.com/watch?v=s5aobqyEaMQ',{channel:'GO! Billy Korean',platform:'YouTube',videoId:'s5aobqyEaMQ'}],
]
resources.forEach(([code,type,title,description,category,url,details],index) => add(`INSERT INTO resource_links (code,resource_type,title,description,category,source_url,details_json,published_at,display_order,status) VALUES (${q(code)},${q(type)},${q(title)},${q(description)},${q(category)},${url ? q(url) : 'NULL'},${json(details)},UTC_TIMESTAMP(6),${index},'PUBLISHED') ON DUPLICATE KEY UPDATE code=code`))
add(`INSERT INTO blog_articles (slug,title,category,preview,cover_json,sections_json,activity_path,activity_label,published_at,status) VALUES ('demo-hangul-guide','Bắt đầu với bảng chữ Hangul','Hướng dẫn','Học các nét cơ bản rồi luyện nhận diện chữ.',JSON_ARRAY(),${json([{title:'Luyện từng nét',text:'Bắt đầu với các phụ âm và nguyên âm cơ bản. Viết theo đúng thứ tự nét và kiểm tra tiến độ sau mỗi chữ.'},{title:'Ôn lại',text:'Chuyển sang phần nhận diện sau khi đã quen với hình dạng chữ.'}])},'/practise','Luyện viết ngay',UTC_TIMESTAMP(6),'PUBLISHED') ON DUPLICATE KEY UPDATE slug=slug`)

lines.push('COMMIT;')
writeFileSync(new URL('./demo-content.sql', import.meta.url), lines.join('\n') + '\n', 'utf8')
