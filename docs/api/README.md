> Vị trí code hiện hành: `features/`, `platform/`, `shared/`. Quyền danh mục theo vai trò Manager/Admin; API module-grants chỉ lưu/đọc cấu hình. Chi tiết: [README](../../README.md).

# API Korean Learning

## Controller cho các màn học tập bổ sung

Nhận diện, ngữ pháp độc lập, phát âm, góc học, nhật ký và hành trình đã có Controller
và Service/Impl trong module tương ứng. Hợp đồng của 28 thao tác mở rộng được đánh dấu
implemented để phản ánh code hiện có. Trạng thái này không xác nhận đã kiểm thử HTTP
trên database triển khai.

Backend hiện dùng schema 18 bảng của `korean_learning_v2`. Flyway được tắt vì schema
đã tạo thủ công. Các file migration cũ không được chạy vào DB v2.
Danh sách mới trả rỗng khi chưa nhập nội dung published; phiên nhận diện trả 409
nếu chưa đủ câu hỏi. Không đưa dữ liệu demo của FE vào DB tự động.

Nội dung đọc từ `learning_items`, `lessons`, `lesson_items`, `writing_templates`,
`questions`, `question_options`, `learning_collections`, `rewards`. Dữ liệu cá nhân
lưu ở `journal_entries`, `item_progress`, `lesson_progress`, `learning_attempts`,
`learning_events`, `user_rewards`. Không còn truy vấn ba bảng JSON cũ.

Đăng ký, đăng nhập và hồ sơ dùng `users`; quyền theo module dùng `module_grants`.
Đăng ký hiện tạo tài khoản ACTIVE, chưa triển khai xác minh email. Đăng nhập lưu
Spring Security session bằng cookie JSESSIONID, các thao tác ghi yêu cầu CSRF.
FE bật API mặc định; chỉ đặt VITE_LEARNING_CATALOG_API=false khi muốn dùng bản demo.

Đã kiểm tra HTTP: đăng ký/đăng nhập, các danh mục học liệu, ngữ pháp, phát âm,
góc học, nhật ký, hành trình; CRUD nhật ký và lưu nháp/công bố Hangul. Dữ liệu kiểm
tra tạm đã được dọn. Chưa có kiểm thử toàn bộ luồng với nội dung thực tế đầy đủ.

Nhận diện và phát âm ghi sự kiện hoàn tất có khóa duy nhất theo người dùng và phiên.
Tổng XP và streak đọc từ sự kiện lưu trong DB. Các cấu hình roadmap, điều kiện huy
hiệu và mở khóa collectible còn cần dữ liệu chính sách; chưa có pipeline tự động
trao thưởng theo toàn bộ module học cũ. Nội dung Góc học hiện đọc bộ sưu tập đã công bố;
chưa đồng bộ tiến độ với toàn bộ workflow cũ.

API Hangul, Video và TOPIK mới có Controller theo module; các đường catalog cũ vẫn
được giữ để tương thích. FE catalog đã chuyển sang các đường resource mới.

Hợp đồng [OpenAPI 3.0](openapi.json) được dựng từ [spec tổng quan bốn workflow](../../../specs/000-korean-learning/overview.md) và [danh mục 84 UC](../../../specs/000-korean-learning/tong-hop-luong-va-use-case.md).

Khi backend chạy, Swagger UI đọc hợp đồng tại `http://localhost:8080/swagger-ui.html`. Trường `x-implementation-status` cho biết trạng thái từng thao tác.

## API danh mục học liệu

Tiền tố `/api/v1/learning-catalog` dùng cho ba danh mục `hangul`, `shadowing` và `topik`.

| Phương thức và đường dẫn | Quyền |
| --- | --- |
| `GET /session`, `POST /login`, `POST /logout` | Phiên cookie Spring Security và CSRF |
| `GET /published/{kind}` | Công khai, chỉ trả bản đã công bố |
| `GET /staff/{kind}` | Admin hoặc Manager |
| `PUT /staff/{kind}/{id}` | Admin hoặc Manager, lần lượt dùng `draft`, `publish` hoặc `archive` |
| `GET /admin/manager-grants`, `PUT /admin/manager-grants` | Admin xem và cập nhật quyền của Manager cấu hình cho danh mục |
| `POST /published/topik/{id}/result` | Chấm bài luyện TOPIK trên máy chủ theo phiên bản đề đã phát hành |

Lấy token và tên header từ `GET /session` trước thao tác ghi hoặc đăng nhập. Lấy lại token sau đăng nhập hoặc đăng xuất. Gửi `version` trả về từ màn quản lý khi ghi học liệu. Nếu có thay đổi đồng thời, API trả HTTP 409 để người dùng tải dữ liệu mới.

### Cấu hình chạy

1. Cấu hình MySQL theo [README hiện hành](../../README.md). Phần mô tả V1/V2 bên dưới là lịch sử trước schema v2; không bật/chạy migration cũ lên database v2. Cấu hình bằng `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` và `SPRING_DATASOURCE_PASSWORD`. Flyway tạo bảng `learning_catalog` và dữ liệu mẫu trong V1, sau đó tạo bảng `learning_catalog_manager_grants` trong V2. Với cơ sở dữ liệu đang dùng và chưa có lịch sử Flyway, rà soát schema trước khi áp dụng migration.
2. Đặt `DAMI_CATALOG_STAFF_ENABLED=true`, `DAMI_CATALOG_MANAGER_EMAIL`, `DAMI_CATALOG_ADMIN_EMAIL`, `DAMI_CATALOG_MANAGER_PASSWORD_HASH` và `DAMI_CATALOG_ADMIN_PASSWORD_HASH`. Mật khẩu cấu hình có dạng hash với tiền tố `{bcrypt}`. `DAMI_CATALOG_MANAGER_MODULES` là danh sách quyền ban đầu phân cách bằng dấu phẩy, ví dụ `hangul,shadowing,topik`. Sau khi Admin lưu quyền, danh sách trong MySQL được dùng cho từng yêu cầu.
3. Đặt `VITE_LEARNING_CATALOG_API=true` khi chạy hoặc build frontend. Vite chuyển `/api` sang backend theo `API_PROXY_TARGET`. Khi triển khai, phục vụ frontend và proxy API cùng origin để dùng cookie phiên. Khi biến frontend tắt, vẫn có luồng dữ liệu mẫu.

Chế độ TOPIK của danh mục phục vụ luyện tập. Trình duyệt hiển thị đồng hồ, máy chủ chấm theo bản đề và chỉ trả đáp án trong kết quả nộp bài. Kết quả luyện và hạn giờ chưa có lịch sử lượt thi phía máy chủ. Đăng ký tài khoản và quản lý tài khoản chung thuộc hợp đồng Foundation riêng.

## Bổ sung cho giao diện học tập

Các thao tác có `x-origin: frontend-extension` mở rộng phạm vi 84 UC ban đầu theo các màn FE mới. Các tính năng trong bảng dưới vẫn theo hợp đồng dự kiến.

| Feature | API bổ sung |
| --- | --- |
| Nhận diện | `GET /api/v1/writing/recognition/config`; `POST /api/v1/writing/recognition/sessions`; `GET /api/v1/writing/recognition/sessions/{sessionId}`; `PUT /api/v1/writing/recognition/sessions/{sessionId}/submission`; `GET /api/v1/writing/recognition/sessions/{sessionId}/result` |
| Ngữ pháp | `GET /api/v1/reading/grammar-topics`; `GET /api/v1/reading/grammar-topics/{code}`; `GET /api/v1/reading/me/grammar-summary`; `PUT /api/v1/reading/me/grammar-topics/{code}/state` |
| Phát âm | `GET /api/v1/pronunciation/stages`; `GET /api/v1/pronunciation/sounds`; `GET /api/v1/pronunciation/stages/{code}/lessons`; `GET /api/v1/pronunciation/lessons/{code}`; `POST /api/v1/pronunciation/sessions`; `GET /api/v1/pronunciation/sessions/{sessionId}`; `PUT /api/v1/pronunciation/sessions/{sessionId}/submission` |
| Góc học | `GET /api/v1/study-room/collections`; `GET /api/v1/study-room/collections/{code}/lessons` |
| Nhật ký | `GET /api/v1/journal/me/postcards`; `GET /api/v1/journal/me/stickers`; `GET, POST /api/v1/journal/me/entries`; `GET, PUT, DELETE /api/v1/journal/me/entries/{entryId}` |
| Hành trình | `GET /api/v1/achievements/me/summary`; `GET /api/v1/achievements/me/journey`; `GET /api/v1/achievements/me/badges` |

Khu vườn tiếp tục dùng `GET /api/v1/writing/me/garden`. TOPIK và video dùng các
luồng hiện có bên dưới. Không tạo một API mới cho mỗi tab hoặc nút giao diện.

### Ràng buộc triển khai

- Các thao tác mới yêu cầu phiên LEARNER; thao tác ghi yêu cầu `X-CSRF-Token`.
  Lịch sử, nhật ký và phiên học chỉ thuộc người gọi; trả 404 khi không thuộc quyền sở hữu.
- Danh sách dùng `page` từ 0 và `size` từ 1 đến 100. Từ khóa tối đa 200 ký tự.
- Ngữ pháp lọc theo level 1–6, category, q và trạng thái cá nhân. Level là nhóm
  nội dung ôn TOPIK của ứng dụng, không tuyên bố danh mục ngữ pháp chính thức.
- Nhận diện hỗ trợ MEANING/LISTENING và 5/10/20 câu. Thiếu câu hỏi trả 409;
  không âm thầm giảm số câu. Không lộ đáp án trước khi nộp; server kiểm tra đáp án.
- Hoàn tất phiên phải idempotent; chỉ cộng XP một lần. Client không được ghi trực tiếp
  streak, XP, huy hiệu hoặc trạng thái mở khóa. Streak tính theo múi giờ tài khoản.
- Phát âm hiện là luyện nghe và tự xác nhận đã luyện; không tuyên bố chấm giọng tự động.
- Góc học tổng hợp dữ liệu của module sở hữu. Không tạo bản sao kết quả hay tự thay đổi
  tiến độ module. Chuyển tab vẫn ở trong Góc học.
- Nhật ký viết giới hạn tiêu đề 150 ký tự, nội dung 10.000 ký tự; ngày theo ISO date.
  Postcard và sticker được mở khóa từ kết quả học hợp lệ.

## Đối chiếu và quyết định thiết kế

| Phần | Điều chỉnh theo spec |
| --- | --- |
| Nền tảng | UC01–UC08 được ánh xạ lại. Chọn `EXPERT` làm mã kỹ thuật cho Expert, thay `AUTHOR` trong hợp đồng cũ. Cấp `EXPERT` và `MANAGER` theo module; `ADMIN` quản lý tài khoản và quyền. |
| Duyệt | Mỗi module có gửi, rút, hàng chờ, chi tiết, trả sửa, duyệt đồng thời công bố và ẩn. Dùng revision với `If-Match`. Người duyệt khác người soạn. |
| Writing | Bài học ghim phiên bản và hoàn tất khi đủ mục bắt buộc. Tạo lịch ôn sau học. UC24, UC25 vẫn có API dù nằm ngoài số transaction của workflow chính. |
| Reading | Bài đọc, chú giải, ngữ pháp, bài tập và kết quả thuộc module Reading. Điểm thấp vẫn có thể hoàn thành bài khi đã nộp đủ bài tập bắt buộc. |
| TOPIK | Mở lượt có hoặc không tính giờ. Nộp và hết giờ chốt một kết quả. Luyện theo dạng mở độc lập. |
| Video | Phụ đề theo timestamp, lưu vị trí, nghe chép và shadowing. Hỗ trợ bản thu hoặc tự xác nhận. Chỉ đủ mục bắt buộc mới Completed. |
| Tương thích FE | Giữ `GET /api/health`, `GET /api/v1/catalog/hangul` và `GET /api/v1/catalog/hangul/{code}/strokes`. Hai đường Hangul vẫn cần controller. |

Mỗi module dùng dữ liệu, tài nguyên và báo cáo riêng. Phân quyền và định danh dùng chung. Các API danh sách phân trang từ 0. Xác thực bằng cookie phiên, kèm CSRF token khi ghi dữ liệu qua phiên. Dữ liệu nháp, lịch sử cá nhân và đáp án áp dụng kiểm tra quyền ở BE. Trạng thái 409 dùng khi xung đột revision hoặc trạng thái.

Các số **57 / 65 / 61 / 63** trong spec là transaction theo quy ước của nhóm. Một API có thể phục vụ nhiều tương tác UI, và một UC có thể cần nhiều API. Bảng dưới liệt kê hợp đồng theo UC.

| UC | Use case | API |
| --- | --- | --- |
| UC01 | Đăng ký tài khoản | `POST /api/v1/auth/register` |
| UC02 | Đăng nhập | `POST /api/v1/auth/login` |
| UC03 | Đăng xuất | `DELETE /api/v1/auth/session` |
| UC04 | Yêu cầu đặt lại mật khẩu | `POST /api/v1/auth/password-recovery` |
| UC05 | Đặt lại mật khẩu | `POST /api/v1/auth/password-reset` |
| UC06 | Xem và cập nhật hồ sơ | `GET /api/v1/me`<br>`PATCH /api/v1/me` |
| UC07 | Thiết lập tùy chọn chung | `GET /api/v1/me/preferences`<br>`PUT /api/v1/me/preferences` |
| UC08 | Quản lý tài khoản và quyền theo mô-đun | `GET /api/v1/admin/accounts`<br>`GET /api/v1/admin/accounts/{userId}`<br>`PUT /api/v1/admin/accounts/{userId}/lock`<br>`DELETE /api/v1/admin/accounts/{userId}/lock`<br>`PUT /api/v1/admin/accounts/{userId}/module-grants` |
| UC09 | Quản lý chữ Hangul và mẫu nét | `GET /api/v1/writing/expert/lessons`<br>`POST /api/v1/writing/expert/lessons`<br>`GET /api/v1/writing/expert/lessons/{code}`<br>`PUT /api/v1/writing/expert/lessons/{code}`<br>`DELETE /api/v1/writing/expert/lessons/{code}`<br>`GET /api/v1/writing/expert/hangul`<br>`POST /api/v1/writing/expert/hangul`<br>`GET /api/v1/writing/expert/hangul/{code}`<br>`PUT /api/v1/writing/expert/hangul/{code}`<br>`DELETE /api/v1/writing/expert/hangul/{code}` |
| UC10 | Quản lý bộ từ luyện viết | `GET /api/v1/writing/expert/lessons`<br>`POST /api/v1/writing/expert/lessons`<br>`GET /api/v1/writing/expert/lessons/{code}`<br>`PUT /api/v1/writing/expert/lessons/{code}`<br>`DELETE /api/v1/writing/expert/lessons/{code}`<br>`GET /api/v1/writing/expert/vocabulary-decks`<br>`POST /api/v1/writing/expert/vocabulary-decks`<br>`GET /api/v1/writing/expert/vocabulary-decks/{code}`<br>`PUT /api/v1/writing/expert/vocabulary-decks/{code}`<br>`DELETE /api/v1/writing/expert/vocabulary-decks/{code}` |
| UC11 | Quản lý chính sách ôn nhớ | `GET /api/v1/writing/expert/review-policies`<br>`POST /api/v1/writing/expert/review-policies`<br>`GET /api/v1/writing/expert/review-policies/{code}`<br>`PUT /api/v1/writing/expert/review-policies/{code}`<br>`DELETE /api/v1/writing/expert/review-policies/{code}` |
| UC12 | Gắn và kiểm tra âm mẫu | `PUT /api/v1/writing/expert/hangul/{code}/audio`<br>`GET /api/v1/writing/expert/hangul/{code}/audio`<br>`PUT /api/v1/writing/expert/vocabulary-decks/{code}/words/{wordCode}/audio`<br>`GET /api/v1/writing/expert/vocabulary-decks/{code}/words/{wordCode}/audio` |
| UC13 | Xem trước và làm thử bộ học | `GET /api/v1/writing/expert/lessons`<br>`POST /api/v1/writing/expert/lessons`<br>`GET /api/v1/writing/expert/lessons/{code}`<br>`PUT /api/v1/writing/expert/lessons/{code}`<br>`DELETE /api/v1/writing/expert/lessons/{code}`<br>`POST /api/v1/writing/expert/lessons/{code}/versions/{versionId}/trial`<br>`GET /api/v1/writing/expert/lessons/{code}/versions/{versionId}/preview` |
| UC14 | Gửi duyệt, kiểm duyệt và phát hành bộ học | `PUT /api/v1/writing/expert/lessons/{code}/versions/{versionId}/review-request`<br>`DELETE /api/v1/writing/expert/lessons/{code}/versions/{versionId}/review-request`<br>`GET /api/v1/writing/manager/review-requests`<br>`GET /api/v1/writing/manager/review-requests/{versionId}`<br>`PUT /api/v1/writing/manager/review-requests/{versionId}/approval`<br>`PUT /api/v1/writing/manager/review-requests/{versionId}/changes-request`<br>`PUT /api/v1/writing/manager/versions/{versionId}/hidden`<br>`GET /api/v1/writing/expert/versions/{versionId}/review-history`<br>`GET /api/v1/writing/manager/versions/{versionId}/review-history` |
| UC15 | Tìm và chọn bộ học | `GET /api/v1/writing/lessons`<br>`GET /api/v1/writing/lessons/{code}` |
| UC16 | Tra cứu chữ hoặc từ trong bộ học | `GET /api/v1/writing/lessons/{code}`<br>`GET /api/v1/catalog/hangul`<br>`GET /api/v1/writing/lessons/{code}/items/{itemCode}` |
| UC17 | Luyện viết theo mẫu | `GET /api/v1/catalog/hangul`<br>`GET /api/v1/catalog/hangul/{code}/strokes`<br>`POST /api/v1/writing/lessons/{code}/attempts`<br>`PUT /api/v1/writing/attempts/{attemptId}/items/{itemCode}/stroke`<br>`GET /api/v1/writing/attempts/{attemptId}` |
| UC18 | Tự viết không có gợi ý | `POST /api/v1/writing/lessons/{code}/attempts`<br>`PUT /api/v1/writing/attempts/{attemptId}/items/{itemCode}/stroke`<br>`GET /api/v1/writing/attempts/{attemptId}` |
| UC19 | Thực hiện thử thách viết tính giờ | `POST /api/v1/writing/lessons/{code}/attempts`<br>`PUT /api/v1/writing/attempts/{attemptId}/items/{itemCode}/stroke`<br>`PUT /api/v1/writing/attempts/{attemptId}/submission` |
| UC20 | Luyện nhận diện chữ hoặc âm | `POST /api/v1/writing/lessons/{code}/attempts`<br>`PUT /api/v1/writing/attempts/{attemptId}/recognition` |
| UC21 | Xem kết quả phiên học | `PUT /api/v1/writing/attempts/{attemptId}/submission`<br>`GET /api/v1/writing/attempts/{attemptId}/result` |
| UC22 | Chọn mục đến hạn để ôn | `GET /api/v1/writing/review-items` |
| UC23 | Thực hiện phiên ôn và cập nhật lịch | `POST /api/v1/writing/review-sessions`<br>`PUT /api/v1/writing/review-sessions/{attemptId}/submission` |
| UC24 | Thiết lập mục tiêu học của mô-đun | `GET /api/v1/writing/me/goal`<br>`PUT /api/v1/writing/me/goal` |
| UC25 | Theo dõi khu vườn và mức thuộc | `GET /api/v1/writing/me/garden` |
| UC26 | Tra cứu lịch sử học và ôn | `PUT /api/v1/writing/attempts/{attemptId}/submission`<br>`GET /api/v1/writing/attempts`<br>`GET /api/v1/writing/attempts/{attemptId}` |
| UC27 | Theo dõi và xuất báo cáo học viết | `GET /api/v1/writing/manager/reports`<br>`GET /api/v1/writing/manager/reports/export` |
| UC28 | Quản lý bài đọc và chú giải | `GET /api/v1/reading/expert/lessons`<br>`POST /api/v1/reading/expert/lessons`<br>`GET /api/v1/reading/expert/lessons/{code}`<br>`PUT /api/v1/reading/expert/lessons/{code}`<br>`DELETE /api/v1/reading/expert/lessons/{code}` |
| UC29 | Quản lý chủ điểm ngữ pháp | `GET /api/v1/reading/expert/grammar-topics`<br>`POST /api/v1/reading/expert/grammar-topics`<br>`GET /api/v1/reading/expert/grammar-topics/{code}`<br>`PUT /api/v1/reading/expert/grammar-topics/{code}`<br>`DELETE /api/v1/reading/expert/grammar-topics/{code}` |
| UC30 | Quản lý bài tập đọc và ngữ pháp | `GET /api/v1/reading/expert/exercises`<br>`POST /api/v1/reading/expert/exercises`<br>`GET /api/v1/reading/expert/exercises/{code}`<br>`PUT /api/v1/reading/expert/exercises/{code}`<br>`DELETE /api/v1/reading/expert/exercises/{code}` |
| UC31 | Gắn và kiểm tra tài nguyên bài đọc | `PUT /api/v1/reading/expert/lessons/{code}/asset`<br>`GET /api/v1/reading/expert/lessons/{code}/asset` |
| UC32 | Liên kết ngữ pháp với bài đọc | `PUT /api/v1/reading/expert/lessons/{code}/grammar-links`<br>`GET /api/v1/reading/expert/lessons/{code}/grammar-links` |
| UC33 | Xem trước bài đọc và bài tập | `POST /api/v1/reading/expert/lessons/{code}/versions/{versionId}/trial`<br>`GET /api/v1/reading/expert/lessons/{code}/versions/{versionId}/preview` |
| UC34 | Gửi duyệt, kiểm duyệt và phát hành bài đọc | `PUT /api/v1/reading/expert/lessons/{code}/versions/{versionId}/review-request`<br>`DELETE /api/v1/reading/expert/lessons/{code}/versions/{versionId}/review-request`<br>`GET /api/v1/reading/manager/review-requests`<br>`GET /api/v1/reading/manager/review-requests/{versionId}`<br>`PUT /api/v1/reading/manager/review-requests/{versionId}/approval`<br>`PUT /api/v1/reading/manager/review-requests/{versionId}/changes-request`<br>`PUT /api/v1/reading/manager/versions/{versionId}/hidden`<br>`GET /api/v1/reading/expert/versions/{versionId}/review-history`<br>`GET /api/v1/reading/manager/versions/{versionId}/review-history` |
| UC35 | Tìm và chọn bài đọc theo trình độ | `GET /api/v1/reading/lessons`<br>`GET /api/v1/reading/lessons/{code}` |
| UC36 | Đọc bài với chú thích tùy chọn | `GET /api/v1/reading/lessons/{code}` |
| UC37 | Tra cứu nghĩa trong ngữ cảnh | `GET /api/v1/reading/lessons/{code}/annotations/{annotationCode}` |
| UC38 | Học chủ điểm ngữ pháp liên quan | `GET /api/v1/reading/lessons/{code}/grammar/{topicCode}` |
| UC39 | Làm bài tập ứng dụng ngữ pháp | `POST /api/v1/reading/lessons/{code}/attempts`<br>`PUT /api/v1/reading/attempts/{attemptId}/submission` |
| UC40 | Làm bài kiểm tra đọc hiểu | `POST /api/v1/reading/lessons/{code}/attempts`<br>`PUT /api/v1/reading/attempts/{attemptId}/submission` |
| UC41 | Xem kết quả và lời giải đọc hiểu | `PUT /api/v1/reading/attempts/{attemptId}/submission`<br>`GET /api/v1/reading/attempts/{attemptId}/result` |
| UC42 | Quản lý ghi chú bài đọc cá nhân | `GET /api/v1/reading/lessons/{code}/notes`<br>`POST /api/v1/reading/lessons/{code}/notes`<br>`GET /api/v1/reading/lessons/{code}/notes/{noteId}`<br>`PUT /api/v1/reading/lessons/{code}/notes/{noteId}`<br>`DELETE /api/v1/reading/lessons/{code}/notes/{noteId}` |
| UC43 | Đưa chủ điểm chưa vững vào lịch ôn | `PUT /api/v1/reading/me/review-items/{code}` |
| UC44 | Ôn ngữ pháp đến hạn | `GET /api/v1/reading/me/review-items`<br>`POST /api/v1/reading/review-sessions`<br>`PUT /api/v1/reading/review-sessions/{attemptId}/submission` |
| UC45 | Theo dõi tiến độ đọc và ngữ pháp | `GET /api/v1/reading/lessons/{code}/progress`<br>`GET /api/v1/reading/attempts` |
| UC46 | Phân tích hiệu quả bài đọc | `GET /api/v1/reading/manager/reports`<br>`GET /api/v1/reading/manager/reports/export` |
| UC47 | Quản lý câu hỏi thi TOPIK | `GET /api/v1/topik/expert/questions`<br>`POST /api/v1/topik/expert/questions`<br>`GET /api/v1/topik/expert/questions/{code}`<br>`PUT /api/v1/topik/expert/questions/{code}`<br>`DELETE /api/v1/topik/expert/questions/{code}` |
| UC48 | Quản lý đề thi và cấu trúc chấm | `GET /api/v1/topik/expert/tests`<br>`POST /api/v1/topik/expert/tests`<br>`GET /api/v1/topik/expert/tests/{code}`<br>`PUT /api/v1/topik/expert/tests/{code}`<br>`DELETE /api/v1/topik/expert/tests/{code}` |
| UC49 | Quản lý bộ luyện theo dạng | `GET /api/v1/topik/expert/practice-sets`<br>`POST /api/v1/topik/expert/practice-sets`<br>`GET /api/v1/topik/expert/practice-sets/{code}`<br>`PUT /api/v1/topik/expert/practice-sets/{code}`<br>`DELETE /api/v1/topik/expert/practice-sets/{code}` |
| UC50 | Nhập và kiểm tra câu hỏi hàng loạt | `GET /api/v1/topik/expert/question-imports/template`<br>`POST /api/v1/topik/expert/question-imports`<br>`PUT /api/v1/topik/expert/question-imports/{importId}/confirmation` |
| UC51 | Gắn và kiểm tra âm thanh đề thi | `PUT /api/v1/topik/expert/questions/{code}/audio`<br>`GET /api/v1/topik/expert/questions/{code}/audio` |
| UC52 | Làm thử đề trước khi công bố | `POST /api/v1/topik/expert/tests/{code}/versions/{versionId}/trial`<br>`GET /api/v1/topik/expert/tests/{code}/versions/{versionId}/preview` |
| UC53 | Gửi duyệt, kiểm duyệt và phát hành đề | `PUT /api/v1/topik/expert/tests/{code}/versions/{versionId}/review-request`<br>`DELETE /api/v1/topik/expert/tests/{code}/versions/{versionId}/review-request`<br>`GET /api/v1/topik/manager/review-requests`<br>`GET /api/v1/topik/manager/review-requests/{versionId}`<br>`PUT /api/v1/topik/manager/review-requests/{versionId}/approval`<br>`PUT /api/v1/topik/manager/review-requests/{versionId}/changes-request`<br>`PUT /api/v1/topik/manager/versions/{versionId}/hidden`<br>`GET /api/v1/topik/expert/versions/{versionId}/review-history`<br>`GET /api/v1/topik/manager/versions/{versionId}/review-history` |
| UC54 | Tìm và chọn đề TOPIK | `GET /api/v1/topik/tests`<br>`GET /api/v1/topik/tests/{code}` |
| UC55 | Chọn chế độ và bắt đầu lượt thi | `POST /api/v1/topik/tests/{code}/attempts` |
| UC56 | Làm phần nghe TOPIK | `GET /api/v1/topik/attempts/{attemptId}/sections/{sectionCode}`<br>`PUT /api/v1/topik/attempts/{attemptId}/sections/{sectionCode}/answers` |
| UC57 | Làm phần đọc TOPIK | `GET /api/v1/topik/attempts/{attemptId}/sections/{sectionCode}`<br>`PUT /api/v1/topik/attempts/{attemptId}/sections/{sectionCode}/answers` |
| UC58 | Rà soát bài trước khi nộp | `GET /api/v1/topik/attempts/{attemptId}/review`<br>`PUT /api/v1/topik/attempts/{attemptId}/flags` |
| UC59 | Nộp và chốt lượt thi | `PUT /api/v1/topik/attempts/{attemptId}/submission` |
| UC60 | Xem kết quả theo kỹ năng | `GET /api/v1/topik/attempts/{attemptId}/result` |
| UC61 | Xem lời giải câu thi | `GET /api/v1/topik/attempts/{attemptId}/explanations` |
| UC62 | Thiết lập phiên luyện theo dạng | `POST /api/v1/topik/practice-attempts` |
| UC63 | Hoàn thành phiên luyện theo dạng | `PUT /api/v1/topik/practice-attempts/{attemptId}/answers`<br>`PUT /api/v1/topik/practice-attempts/{attemptId}/submission`<br>`GET /api/v1/topik/practice-attempts/{attemptId}/result` |
| UC64 | Tra cứu và so sánh lịch sử thi | `GET /api/v1/topik/attempts`<br>`GET /api/v1/topik/attempt-comparisons` |
| UC65 | Phân tích chất lượng đề thi | `GET /api/v1/topik/manager/reports`<br>`GET /api/v1/topik/manager/reports/export` |
| UC66 | Quản lý bài học video | `GET /api/v1/video/expert/lessons`<br>`POST /api/v1/video/expert/lessons`<br>`GET /api/v1/video/expert/lessons/{code}`<br>`PUT /api/v1/video/expert/lessons/{code}`<br>`DELETE /api/v1/video/expert/lessons/{code}` |
| UC67 | Quản lý đoạn phụ đề có timestamp | `GET /api/v1/video/expert/subtitles`<br>`POST /api/v1/video/expert/subtitles`<br>`GET /api/v1/video/expert/subtitles/{code}`<br>`PUT /api/v1/video/expert/subtitles/{code}`<br>`DELETE /api/v1/video/expert/subtitles/{code}` |
| UC68 | Quản lý hướng dẫn luyện video | `GET /api/v1/video/expert/guides`<br>`POST /api/v1/video/expert/guides`<br>`GET /api/v1/video/expert/guides/{code}`<br>`PUT /api/v1/video/expert/guides/{code}`<br>`DELETE /api/v1/video/expert/guides/{code}` |
| UC69 | Nhập phụ đề từ văn bản hoặc tệp | `POST /api/v1/video/expert/lessons/{code}/subtitle-imports`<br>`PUT /api/v1/video/expert/lessons/{code}/subtitle-imports/{importId}/confirmation` |
| UC70 | Bổ sung bản dịch song ngữ | `PUT /api/v1/video/expert/subtitles/{code}/translation`<br>`GET /api/v1/video/expert/subtitles/{code}/translation` |
| UC71 | Kiểm tra đồng bộ video và phụ đề | `POST /api/v1/video/expert/lessons/{code}/versions/{versionId}/trial`<br>`GET /api/v1/video/expert/lessons/{code}/versions/{versionId}/preview` |
| UC72 | Gửi duyệt, kiểm duyệt và phát hành video | `PUT /api/v1/video/expert/lessons/{code}/versions/{versionId}/review-request`<br>`DELETE /api/v1/video/expert/lessons/{code}/versions/{versionId}/review-request`<br>`GET /api/v1/video/manager/review-requests`<br>`GET /api/v1/video/manager/review-requests/{versionId}`<br>`PUT /api/v1/video/manager/review-requests/{versionId}/approval`<br>`PUT /api/v1/video/manager/review-requests/{versionId}/changes-request`<br>`PUT /api/v1/video/manager/versions/{versionId}/hidden`<br>`GET /api/v1/video/expert/versions/{versionId}/review-history`<br>`GET /api/v1/video/manager/versions/{versionId}/review-history` |
| UC73 | Tìm và chọn bài video | `GET /api/v1/video/lessons`<br>`GET /api/v1/video/lessons/{code}` |
| UC74 | Xem hướng dẫn và bắt đầu phiên video | `GET /api/v1/video/lessons/{code}`<br>`POST /api/v1/video/lessons/{code}/sessions` |
| UC75 | Học video với phụ đề song ngữ | `GET /api/v1/video/sessions/{sessionId}/playback`<br>`PUT /api/v1/video/sessions/{sessionId}/position` |
| UC76 | Luyện nghe lặp theo đoạn | `PUT /api/v1/video/sessions/{sessionId}/segments/{segmentCode}/listening` |
| UC77 | Ghi âm và tự đối chiếu shadowing | `POST /api/v1/video/sessions/{sessionId}/segments/{segmentCode}/recordings`<br>`PUT /api/v1/video/sessions/{sessionId}/segments/{segmentCode}/shadowing` |
| UC78 | Nghe chép theo phụ đề | `GET /api/v1/video/sessions/{sessionId}/segments/{segmentCode}/dictation`<br>`PUT /api/v1/video/sessions/{sessionId}/segments/{segmentCode}/dictation` |
| UC79 | Đánh dấu và mở lại đoạn cần luyện | `PUT /api/v1/video/me/bookmarks/{segmentCode}`<br>`DELETE /api/v1/video/me/bookmarks/{segmentCode}`<br>`GET /api/v1/video/me/bookmarks` |
| UC80 | Ghi và sửa ghi chú theo đoạn | `GET /api/v1/video/sessions/{sessionId}/segments/{segmentCode}/note`<br>`PUT /api/v1/video/sessions/{sessionId}/segments/{segmentCode}/note` |
| UC81 | Tiếp tục bài video đang học | `PUT /api/v1/video/sessions/{sessionId}/position`<br>`GET /api/v1/video/sessions/{sessionId}` |
| UC82 | Hoàn thành phiên học video | `PUT /api/v1/video/sessions/{sessionId}/submission` |
| UC83 | Tra cứu tiến độ và bản thu cũ | `GET /api/v1/video/sessions/{sessionId}`<br>`GET /api/v1/video/sessions`<br>`GET /api/v1/video/sessions/{sessionId}/recordings` |
| UC84 | Phân tích hiệu quả bài video | `GET /api/v1/video/manager/reports`<br>`GET /api/v1/video/manager/reports/export` |
