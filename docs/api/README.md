# Hợp đồng API Korean Learning

Đặc tả dựa trên 80 use case trong `phan-tich-nghiep-vu-luyen-tieng-han (2).md` và schema MySQL Korean Learning. [OpenAPI JSON](openapi.json) mô tả request, response, tham số và quyền cho từng endpoint. Hiện `GET /api/health` đã chạy. Các endpoint `/api/v1` ở trạng thái thiết kế.

## Swagger UI

Khi backend chạy, mở [Swagger UI](http://localhost:8080/swagger-ui.html). Swagger UI tải đặc tả từ [/docs/openapi.json](http://localhost:8080/docs/openapi.json). Dùng **Try it out** với **GET /api/health** để kiểm tra.

## Quy ước

- FE gọi URL tương đối qua proxy Vite. Backend dev dùng cổng `8080`, frontend dev dùng cổng `5173`.
- Học liệu dùng `code` ổn định. Lượt học dùng UUID. ID MySQL kiểu BIGINT được biểu diễn bằng chuỗi trong JSON.
- Danh sách dùng `page` bắt đầu từ 0 và `size` mặc định 20, tối đa 100. Response có `items`, `page`, `size`, `hasNext`.
- Lỗi có `code`, `message` và `fieldErrors` khi có lỗi trường. Dùng 400 cho đầu vào sai, 401 cho phiên thiếu/hết hạn, 403 cho sai quyền hoặc CSRF, 404 cho tài nguyên không khả dụng hoặc lượt không thuộc người gọi và 409 cho xung đột.
- Tài khoản bản sau dùng cookie phiên `KL_SESSION` HttpOnly, SameSite=Lax và Secure trên HTTPS. Hàm đăng nhập và `GET /me` trả CSRF token qua header. FE gửi `X-CSRF-Token` khi ghi dữ liệu bằng phiên. API đăng nhập chỉ nhận request JSON cùng origin. Quyền AUTHOR và ADMIN kiểm tra ở BE. Quyền truy cập dữ liệu cá nhân dựa trên phiên.
- Bản đầu dùng học liệu đóng gói hoặc GET danh mục công khai khi có backend. Tiến độ Guest ở IndexedDB. Bộ câu hỏi khách đóng gói sẵn đáp án để chấm cục bộ. Endpoint chấm có tài khoản dùng bằng chứng và đáp án phía server.

## Quy tắc xử lý

- Danh mục chỉ trả học liệu đã xuất bản. Chuẩn hóa Hangul về NFC khi ghi và khi tìm. Lọc nghĩa tiếng Việt theo collation đã chọn. Audio được trả cùng mục học.
- Luyện viết ghim phiên bản và thứ tự mẫu nét. Kiểm tra từng nét, tăng lỗi khi sai, chỉ ghi hoàn thành khi đủ nét. `revision` ngăn request cũ từ trước lần viết lại. Cùng `operationId` và payload trả kết quả cũ. Payload khác dùng lại mã trả 409.
- Bài luyện thường chấm ngay sau khi trả lời. Đáp án được chốt một lần cho từng vị trí. Khi nộp, yêu cầu ít nhất một câu đã trả lời, đánh dấu các câu còn lại là bỏ qua và lưu một kết quả. Thoát bài dở chuyển sang ABANDONED. Làm lại tạo lượt mới.
- TOPIK I lấy thời lượng từ bộ đề. Backend dùng thời gian server để khóa việc sửa câu trả lời sau hạn. Công bố điểm theo phần và đáp án sau khi chốt. Trước khi chốt chỉ trả đề và xác nhận đã lưu câu trả lời.
- Lần đầu hoàn thành hoặc thêm mục thủ công đặt lịch ôn sau 1 ngày. Các lượt đúng đến hạn liên tiếp dời lịch sau 3, 7, rồi 14 ngày. Sai đặt lại chuỗi và đến hạn ngay. Bỏ qua giữ lịch. Các cuộc gọi ôn trên server khóa bản ghi theo người học và mục, kiểm tra phiên bản lịch và bằng chứng của chính lượt đó. Hai tab gửi cùng phiên bản chỉ áp dụng một lần.
- Nộp bài và ghi kết quả dùng transaction. Streak lấy ngày địa phương từ các lượt hoàn thành hợp lệ và đếm mỗi ngày một lần.
- Nhập dữ liệu khách cần xác nhận. Giữ lịch trên server khi trùng hồ sơ ôn, nhập lịch sử hợp lệ theo UUID và ghim phiên bản gốc. Dùng lại batch ID với dữ liệu khác trả 409. Cách xử lý xung đột này là đề xuất triển khai.
- Sửa câu hỏi tạo phiên bản nháp. Chỉ chuyển phiên bản dùng cho lượt mới khi xuất bản. Câu chọn đáp án cần ít nhất hai phương án và đúng một đáp án. Câu nghe cần audio. Dạng điền và xếp câu dùng danh sách đáp án được chấp nhận.
- Khóa tài khoản phải thu hồi phiên và ghi nhật ký cùng transaction. Khi mở khóa, tài khoản chưa xác minh trở lại trạng thái chờ xác minh.

## Đối chiếu schema trước khi triển khai

| Nghiệp vụ | Thay đổi hoặc lựa chọn cần chốt |
|---|---|
| Phiên đăng nhập | Tái sử dụng `user_sessions`. Quyết định định dạng lưu hash của token cookie và cách phát/hết hạn CSRF token. |
| Nội dung nhập môn | Chọn một `content_items.stable_code` đã xuất bản trong cấu hình. |
| Viết trực tuyến | Bổ sung trạng thái theo vị trí, revision, deadline và khóa chống lặp operation ID để triển khai API kiểm tra từng nét. Schema hiện có đủ chỗ lưu tổng lượt viết. |
| Ôn trực tuyến | Lưu danh sách mục đã chọn của phiên và con trỏ hiện tại. Chốt cách nối nhiệm vụ ôn với đúng attempt và item. |
| Xuất bản câu hỏi | Bổ sung tham chiếu phiên bản đang công bố hoặc quy tắc chọn một version công bố duy nhất. |
| Import khách | Phiên bản nội dung trong bộ dữ liệu Guest phải đối chiếu được với server. Giới hạn kích thước batch và kiểm tra timestamp trong triển khai. |

## Ánh xạ 80 use case

Đường dẫn trong bảng bỏ tiền tố `/api/v1`. Cột xử lý bổ sung ghi rõ phần chạy ở trình duyệt hoặc hành vi dùng chung.

| UC | API | Xử lý bổ sung |
|---|---|---|
| UC01 | `POST /auth/register` |  |
| UC02 | `POST /auth/email/verify` |  |
| UC03 | `POST /auth/email/resend` |  |
| UC04 | `POST /auth/login` |  |
| UC05 | `POST /auth/logout` |  |
| UC06 | `POST /auth/password/forgot` |  |
| UC07 | `POST /auth/password/reset` |  |
| UC08 | `PUT /me/password` |  |
| UC09 | `GET /me` |  |
| UC10 | `PATCH /me` |  |
| UC11 | `GET /catalog/intro` |  |
| UC12 | `GET /me/last-item`, `PUT /me/last-item` | Guest MVP: Đọc mục gần nhất từ IndexedDB. |
| UC13 | `GET /me/suggestion` |  |
| UC14 | `GET /catalog/hangul` |  |
| UC15 | `GET /catalog/hangul` |  |
| UC16 | `GET /catalog/vocabulary` |  |
| UC17 | `GET /catalog/vocabulary`, `GET /catalog/topics` |  |
| UC18 | `GET /catalog/search` |  |
| UC19 | `GET /catalog/search` |  |
| UC20 | `GET /catalog/hangul/{code}` |  |
| UC21 | `GET /catalog/hangul/{code}/strokes` |  |
| UC22 | `POST /writing/sessions`, `PUT /writing/sessions/{sessionId}/items/{position}/strokes/{strokeNo}`, `PUT /writing/sessions/{sessionId}/submission` | Guest MVP: Kiểm tra nét theo mẫu và lưu lượt hoàn thành trong IndexedDB. |
| UC23 | `POST /writing/sessions`, `PUT /writing/sessions/{sessionId}/items/{position}/strokes/{strokeNo}`, `PUT /writing/sessions/{sessionId}/submission` | Guest MVP: Kiểm tra nét ở chế độ tự viết trong IndexedDB. |
| UC24 | `GET /catalog/hangul/{code}/strokes` | Nút gợi ý phát lại dữ liệu từ API mẫu nét. Gợi ý là thao tác FE. |
| UC25 | `POST /writing/sessions/{sessionId}/items/{position}/reset` | Guest MVP: Đặt lại nét của lượt đang làm. |
| UC26 | `PUT /writing/sessions/{sessionId}/items/{position}/skip` | Guest MVP: Chuyển mục và giữ lịch sử hoàn thành như cũ. |
| UC27 | `POST /writing/sessions`, `PUT /writing/sessions/{sessionId}/items/{position}/strokes/{strokeNo}`, `PUT /writing/sessions/{sessionId}/submission` |  |
| UC28 | `POST /writing/sessions`, `PUT /writing/sessions/{sessionId}/submission` |  |
| UC29 | `GET /catalog/vocabulary/{code}` |  |
| UC30 | `GET /catalog/hangul/{code}` | FE phát audioUrl của Hangul. |
| UC31 | `GET /catalog/vocabulary/{code}` | FE phát audioUrl của từ vựng. |
| UC32 | `GET /catalog/vocabulary/{code}` | Câu ví dụ nằm trong Vocabulary.examples. |
| UC33 | `GET /catalog/vocabulary/{code}` | FE phát audioUrl của câu ví dụ. |
| UC34 | `PUT /me/favorites/{code}` |  |
| UC35 | `DELETE /me/favorites/{code}` |  |
| UC36 | `GET /me/favorites` |  |
| UC37 | `POST /practice/attempts`, `GET /catalog/topics` | Guest MVP: Mở lượt từ bộ câu hỏi đi kèm dữ liệu bản đầu. |
| UC38 | `PUT /practice/attempts/{attemptId}/answers/{position}` | Guest MVP: Chấm câu chọn nghĩa cục bộ. |
| UC39 | `PUT /practice/attempts/{attemptId}/answers/{position}` | Guest MVP: Chấm câu nghe chọn từ cục bộ. |
| UC40 | `PUT /practice/attempts/{attemptId}/answers/{position}` | Guest MVP: Đánh dấu bỏ qua. |
| UC41 | `PUT /practice/attempts/{attemptId}/submission` | Guest MVP: Chốt một kết quả cho mỗi mã lượt. |
| UC42 | `PUT /practice/attempts/{attemptId}/abandonment` | Guest MVP: Đóng lượt chưa nộp. |
| UC43 | `GET /practice/attempts/{attemptId}/result` | Guest MVP: Đọc kết quả đã lưu. |
| UC44 | `GET /practice/attempts/{attemptId}/result/incorrect-answers` | Guest MVP: Đọc lời giải từ phiên bản câu hỏi đã ghim. |
| UC45 | `POST /practice/attempts/{attemptId}/retries` | Guest MVP: Tạo lượt mới cho cùng bộ câu. |
| UC46 | `PUT /me/review-items/{code}` | Guest MVP: Tạo hồ sơ ôn cục bộ. |
| UC47 | `GET /me/review-items` | Guest MVP: Lọc lịch đến hạn. |
| UC48 | `POST /review/sessions` | Guest MVP: Mở phiên ôn cục bộ. |
| UC49 | `PUT /review/sessions/{sessionId}/items/{code}/submission` | Guest MVP: Chấm và cập nhật lịch trong IndexedDB. |
| UC50 | `PUT /review/sessions/{sessionId}/items/{code}/skip` | Guest MVP: Chuyển mục, giữ lịch ôn. |
| UC51 | `GET /me/review-items` | Guest MVP: Lọc mục yếu. |
| UC52 | `GET /me/learning-history` | Guest MVP: Đọc nhật ký theo ngày địa phương. |
| UC53 | `GET /me/streak` | Guest MVP: Tính chuỗi từ các ngày có hoạt động hợp lệ. |
| UC54 | `GET /me/review-items` | Guest MVP: Lọc mục có ít nhất ba lượt ôn đúng đến hạn liên tiếp. |
| UC55 | `PUT /me/guest-imports/{batchId}` |  |
| UC56 | `GET /catalog/grammar`, `GET /catalog/topics` |  |
| UC57 | `GET /catalog/grammar/{code}` |  |
| UC58 | `POST /practice/attempts`, `PUT /practice/attempts/{attemptId}/answers/{position}` |  |
| UC59 | `POST /practice/attempts`, `PUT /practice/attempts/{attemptId}/answers/{position}` |  |
| UC60 | `GET /topik-i/tests` |  |
| UC61 | `POST /topik-i/tests/{code}/attempts`, `PUT /topik-i/attempts/{attemptId}/answers/{position}` |  |
| UC62 | `PUT /topik-i/attempts/{attemptId}/submission` | Backend tự chốt khi hết giờ, kể cả khi FE không gọi nộp. |
| UC63 | `GET /topik-i/attempts/{attemptId}/result` |  |
| UC64 | `POST /author/hangul` |  |
| UC65 | `PUT /author/hangul/{code}` |  |
| UC66 | `POST /author/vocabulary` |  |
| UC67 | `PUT /author/vocabulary/{code}` |  |
| UC68 | `PUT /author/content/{code}/audio` |  |
| UC69 | `POST /author/questions` |  |
| UC70 | `POST /author/questions/{code}/versions` |  |
| UC71 | `PUT /author/content/{code}/visibility`, `PUT /author/questions/{code}/visibility` |  |
| UC72 | `PUT /author/content/{code}/visibility`, `PUT /author/questions/{code}/visibility` |  |
| UC73 | `POST /author/grammar` |  |
| UC74 | `PUT /author/grammar/{code}` |  |
| UC75 | `GET /admin/users` |  |
| UC76 | `GET /admin/users` |  |
| UC77 | `PUT /admin/users/{userId}/role` |  |
| UC78 | `PUT /admin/users/{userId}/lock` |  |
| UC79 | `DELETE /admin/users/{userId}/lock` |  |
| UC80 | `GET /admin/audit-logs` |  |

## Nguồn

- [OpenAPI 3.0.3](https://spec.openapis.org/oas/v3.0.3.html)
