> Đặc tả lịch sử của nền tảng ban đầu. Bản base hiện hành đã tích hợp upstream ngày 12/12/2026; xem `docs/feature-based-architecture.md`, `docs/use-case-decisions.md` và README cho quyền/đường dẫn hiện tại.

# API danh mục học liệu

Manager quản lý học liệu Hangul, Shadowing và TOPIK theo mô-đun. Admin quản lý quyền của tài khoản Manager đã cấu hình. Student truy cập bản công bố.

- FR-01 — WHEN Manager có quyền lưu bản nháp, frontend và API SHALL giữ nguyên dữ liệu công bố hiện tại. WHEN công bố hoặc ngừng công bố, danh mục Student SHALL cập nhật theo trạng thái mới.
- FR-02 — IF dữ liệu hoặc ID không hợp lệ, API SHALL trả HTTP 400. IF phiên thiếu quyền, API SHALL trả HTTP 401 hoặc 403. IF lần ghi dùng phiên bản cũ, API SHALL trả HTTP 409 và giữ nguyên dữ liệu.
- FR-03 — WHEN Admin thay quyền Manager, API SHALL lưu quyền trong MySQL và áp dụng vào lần truy cập tiếp theo của Manager. WHILE Manager chưa có quyền mô-đun, API SHALL từ chối đọc bản nháp và thay đổi danh mục đó.
- FR-04 — WHEN Student mở bộ đề công bố, API SHALL gửi bản đề và mã phiên bản. WHEN Student nộp câu trả lời đúng cấu trúc cho phiên bản đó, API SHALL chấm theo đáp án máy chủ.
- AC-01 — Given một chữ đã công bố, When lưu bản sửa, Then Student nhận bản cũ cho tới lần công bố thành công. Kiểm tra trong `LearningCatalogServiceImplTest`.
- AC-02 — Given Manager có phiên đăng nhập, When đọc danh mục ngoài quyền hoặc ghi thiếu CSRF, Then máy chủ từ chối. Kiểm tra bằng `LearningCatalogControllerTest`.
- AC-03 — Given một bộ đề công bố, When đọc đề và nộp câu trả lời, Then đề công khai ẩn đáp án và API chấm đúng chỉ số. Kiểm tra trong `LearningCatalogServiceImplTest`.

Hai migration đầu lưu snapshot của từng danh mục và quyền Manager. Dữ liệu công bố hiện phục vụ luyện tập. Quản lý toàn bộ tài khoản, đăng ký và lịch sử lượt thi bền vững thuộc các luồng riêng.
