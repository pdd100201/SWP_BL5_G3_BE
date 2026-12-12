# Làm rõ Use Case và chênh lệch mã nguồn

Ngày chốt: 12/12/2026. Áp dụng chung frontend và backend.

## Nguồn và thứ tự áp dụng

- [use-case-list.md](use-case-list.md) là bản sao nguyên văn tài liệu người dùng cung cấp: 68 UC, gồm 55 UC giao diện, 9 UC API-only và 4 UC demo. Danh sách dựa trên đối chiếu tĩnh, không chứng minh đã kiểm thử runtime.
- Người dùng yêu cầu dùng danh sách này để cập nhật rule hai repo tại `D:/SWP_FALL/SWP_BL5_G3_FE` và `D:/SWP_FALL/SWP_BL5_G3_BE`, đồng thời ghi rõ chênh lệch với code.
- Các quyết định bên dưới bổ sung hoặc làm rõ hành vi của UC tương ứng. Với nghiệp vụ trùng phạm vi, áp dụng quyết định mới này trước mô tả cũ. Constitution tiếp tục điều chỉnh kiến trúc và quy trình; thay đổi rule lần này không phê duyệt tái cấu trúc source.
- Các liên kết và commit trong bản sao use-case-list.md được giữ nguyên để lưu nguồn; đường dẫn tương đối có thể thuộc vị trí tài liệu ban đầu. Truy vết code phải dùng đường dẫn thực tế trong repo, không mặc định các liên kết lịch sử còn đúng.

## D-01 — Giữ phiên bản công bố khi chỉnh sửa (UC-38, UC-39)

Người dùng xác nhận: “Có, giữ bản đang công bố đến khi công bố bản mới”.

- Lưu bản sửa chỉ thay đổi bản nháp. Học viên tiếp tục nhận phiên bản đã công bố trước đó.
- Chỉ sau khi công bố bản nháp hợp lệ thành công, danh mục học viên mới nhận phiên bản mới.
- Nếu lưu nháp hoặc công bố thất bại, không làm mất phiên bản đã công bố.
- UC-40 ngừng công bố là thao tác riêng: gỡ khỏi danh mục học viên và giữ bản nháp để chỉnh sửa.

Nghiệm thu: Given nội dung A đã công bố, When lưu bản sửa B, Then học viên vẫn nhận A; When công bố B thành công, Then học viên nhận B. Khi ngừng công bố, nội dung không còn trong danh mục công khai.

## D-02 — Khóa tài khoản tác động tới phiên đang hoạt động (UC-53)

Người dùng xác nhận: “Thu hồi hoặc từ chối cả phiên đang hoạt động”. Đây là phần mở rộng so với mô tả ban đầu chỉ nêu chặn đăng nhập mới.

- Từ chối thao tác Admin tự khóa tài khoản đang đăng nhập.
- Sau khi khóa thành công, chặn đăng nhập mới và thu hồi hoặc từ chối sử dụng mọi phiên đã xác thực của tài khoản bị khóa, bao gồm các thiết bị khác.
- Request bảo vệ tiếp theo từ phiên cũ phải bị backend từ chối. Frontend xóa trạng thái phiên và hiển thị thông báo phù hợp khi nhận kết quả đó; API công khai vẫn giữ chính sách truy cập công khai.
- Mở khóa cho phép đăng nhập mới; không khôi phục các phiên đã bị thu hồi. Cơ chế thực thi và hợp đồng lỗi cần xác định theo session/security hiện có trước khi sửa code.

Nghiệm thu: Given tài khoản có hai phiên hoạt động, When Admin khác khóa tài khoản, Then đăng nhập mới và request bảo vệ tiếp theo của cả hai phiên đều bị từ chối; Admin tự khóa bị từ chối và trạng thái không đổi.

## D-03 — Dùng đúng repo, ghi rõ chênh lệch

Người dùng xác nhận cập nhật rule hai repo tại `D:/SWP_FALL` theo danh sách mới và ghi rõ chênh lệch code.

| Mục | Mốc trong danh sách UC | Workspace trước sửa rule |
|---|---|---|
| Frontend | `6e48de4` | HEAD `bfaa56d`, có thay đổi local |
| Backend | `1fa6fb9` | HEAD `6297928`, có thay đổi local |

Các chênh lệch xác định bằng đọc mã nguồn/tài liệu, chưa kiểm thử runtime:

1. `modules/learningcontent/service/ModuleContentAccess.java` và `LearningContentController.java` ở BE còn kiểm tra danh sách mô-đun Manager; Admin có thể đọc nhưng không mặc định có quyền ghi. UC-36–40 mô tả Manager hoặc Admin quản lý nội dung; UC-41/45 mô tả API quyền mô-đun không phải cơ chế cấp quyền danh mục hiện tại của mốc mới. Rule mới theo danh sách UC; không mô tả code cũ là đã đáp ứng.
2. `.specify/specs/learning-catalog/spec.md` ở BE còn FR-03/AC-02 yêu cầu quyền Manager theo mô-đun. Đây là mô tả lịch sử cần đồng bộ trong công việc triển khai tương ứng, không dùng để ghi đè phạm vi UC mới.
3. `src/routes/AppRoutes.jsx` ở FE còn `expert`, `managerModules` và nhánh quyền cũ; `.specify/specs/001-frontend-foundation/spec.md` còn Expert gửi/Manager duyệt và cấm tự duyệt. UC-65–68 dùng Manager ở cả hai bước demo; không tự thêm vai trò Expert hoặc bắt buộc hai người duyệt vào phạm vi mới.
4. Một số đường dẫn nguồn trong use-case-list.md chưa tồn tại ở workspace này, ví dụ BE `modules/admin/service/AccountManagementService.java`. Không khẳng định UC-50–53 hoặc chức năng API khác đã có ở workspace chỉ vì danh sách tại mốc khác ghi nhận có.
5. D-02 là yêu cầu vừa chốt; cần đối chiếu và triển khai riêng nếu cơ chế hiện tại chưa vô hiệu phiên khi khóa tài khoản.

Thay đổi lần này chỉ cập nhật rule, chỉ dẫn đọc rule và tài liệu tham chiếu. Không sửa application code, API, database hoặc các đặc tả lịch sử; không đưa API-only/demo thành chức năng production.

## Cập nhật khi đưa base feature-based lên GitHub

Đã tích hợp upstream BE `1fa6fb9` và FE `6e48de4`:
UC-50–53 có code đổi mật khẩu/quản trị tài khoản; danh mục cho phép Manager/Admin;
demo dùng Manager gửi và duyệt. Những nhận xét D-03 về thiếu code/vai trò cũ là
kiểm kê tại thời điểm trước tích hợp. D-02 vẫn là yêu cầu cần triển khai riêng.
Đường dẫn hiện hành nằm tại [kiến trúc feature-based](feature-based-architecture.md).
