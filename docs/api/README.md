# API Korean Learning

Backend hiện có **94 thao tác API**: 92 controller và 2 endpoint đăng nhập/đăng xuất do Spring Security xử lý. [OpenAPI](openapi.json) và [danh mục API](dami-api-inventory.md) chỉ liệt kê các thao tác đang có handler.

Phạm vi theo [68 use case hiện hành](../use-case-list.md), [quyết định nghiệp vụ](../use-case-decisions.md) và yêu cầu bổ sung đăng nhập Google. Tính năng lưu trong trình duyệt hoặc demo không tự trở thành API máy chủ.

## Chạy backend

- Java 21, Maven Wrapper, MySQL 8. Chạy mvnw.cmd spring-boot:run.
- Cấu hình SPRING_DATASOURCE_URL, SPRING_DATASOURCE_USERNAME, SPRING_DATASOURCE_PASSWORD, hoặc dùng application-local.yaml đã được loại khỏi Git.
- Swagger: http://localhost:8080/swagger-ui.html.
- Flyway đang tắt. Không chạy migration lịch sử vào schema korean_learning_v2.
- [Script tài nguyên/cộng đồng](../../database/resources-community.sql) tạo 3 bảng bổ sung.
- [Script Google](../../database/authentication-google.sql) tạo bảng liên kết danh tính. Chạy trước khi cấu hình GOOGLE_CLIENT_ID. Luồng ID token không cần client secret.
- Script không tự nhập dữ liệu mẫu. Danh mục chưa có dữ liệu công bố trả danh sách rỗng.

## Phiên, quyền và lỗi

Lấy CSRF token bằng GET /api/v1/auth/session, gửi header được trả về cho request ghi, kể cả đăng nhập/đăng ký. Sau đăng nhập lấy token mới. Cookie JSESSIONID giữ phiên; đăng xuất hủy phiên.

Khóa tài khoản chặn đăng nhập mới và hủy phiên cũ ở request tiếp theo. Đổi vai trò có hiệu lực ở request tiếp theo. Manager/Admin đều quản lý Hangul, Shadowing, TOPIK; chỉ Admin quản lý tài khoản. API module-grants lưu cấu hình riêng, không giới hạn quyền danh mục theo vai trò.

Lỗi nghiệp vụ và validation trả code, message, fieldErrors; không đưa mật khẩu, ID token hoặc SQL vào phản hồi.

## Học liệu và tiến độ

- Lưu nháp giữ bản công bố. Công bố mới giữ bộ học, thứ tự, điều kiện tiên quyết và liên kết nội dung.
- Gửi version mới nhất khi ghi danh mục. Version tăng theo lịch sử; ghi bằng version cũ trả 409.
- Ngữ pháp đọc trạng thái đúng người dùng và phiên bản công bố. Phiên bản mới không kế thừa tiến độ cũ.
- Chi tiết bài đọc có contentVersion; bắt buộc gửi lại khi nộp để phát hiện sửa câu hỏi/đáp án.
- Nhận diện, phát âm, TOPIK lưu snapshot lượt làm, chặn truy cập lượt của người khác và không tạo thêm sự kiện khi nộp lặp.
- TOPIK tính giờ dùng hạn phía máy chủ; quá hạn chấm các đáp án đã lưu.
- Nhật ký cá nhân, XP và tiến độ máy chủ đọc từ DB. Các trạng thái trình duyệt giữ phạm vi trong UC.
- Vật phẩm/huy hiệu hiển thị điều kiện và bản ghi đã trao; không tự thêm cơ chế trao thưởng.

Đã kiểm tra HTTP trên DB tạm riêng. Google đã kiểm tra bằng JWT ký cục bộ; cần Client ID và kiểm tra Google thực tế khi tích hợp FE.
