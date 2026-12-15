# Tài khoản, nhật ký và danh mục cộng đồng

- FR-01 — WHEN người dùng đăng ký email hợp lệ, backend SHALL lưu duy nhất một tài khoản Learner với mật khẩu đã băm. Phản hồi HTTP 202 giống nhau với email đã có.
- FR-02 — WHEN người dùng đăng nhập thành công, backend SHALL tạo phiên xác thực và đổi CSRF token. Sau đăng xuất, phiên bị hủy. IF sai thông tin, backend SHALL trả HTTP 401.
- FR-03 — WHEN Learner cập nhật hồ sơ hoặc tùy chọn, backend SHALL chỉ thay đổi tài khoản trong phiên. Tùy chọn ngôn ngữ gồm vi và en, múi giờ là tên IANA.
- FR-04 — WHEN Learner xem, tạo, sửa hoặc xóa nhật ký, backend SHALL giới hạn thao tác trong dữ liệu của tài khoản đó. IF ID không tồn tại hoặc thuộc người khác, backend SHALL trả HTTP 404.
- FR-05 — WHEN người dùng mở danh mục cộng đồng, backend SHALL đọc danh mục thư viện, podcast, sách, blog hoặc gia sư tương ứng.
- AC-01 — Given người dùng chưa có phiên, When đăng nhập bằng thông tin hợp lệ và gọi API hồ sơ, Then trả hồ sơ. After đăng xuất, phiên không dùng lại được. Kiểm tra với AccountAuthControllerTest.
- AC-02 — Given hai người học, When một người dùng ID nhật ký của người kia, Then backend trả 404. Kiểm tra với JournalEntryServiceTest.
- AC-03 — Given ứng dụng bật API, When mở thư viện hoặc blog, Then frontend dùng dữ liệu từ máy chủ và báo lỗi tải có thể thử lại.

Luồng quản trị toàn bộ tài khoản, khôi phục mật khẩu qua email và ghi danh gia sư cần các bước nghiệp vụ riêng. Các danh mục cộng đồng cho phép đọc dữ liệu, chưa có trình biên tập phía máy chủ.
