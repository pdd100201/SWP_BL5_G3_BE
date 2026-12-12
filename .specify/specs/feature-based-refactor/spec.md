# Tái cấu trúc feature-based — 12/12/2026

## Mục tiêu và phạm vi

Theo yêu cầu trực tiếp của người dùng, áp dụng cấu trúc feature-based cho mã hiện có.
Không thay đổi hành vi UC-01–68, quyền, API contract, URL, schema hoặc nguồn dữ liệu.
Các UC chưa có ở checkout tiếp tục là giới hạn đã ghi tại docs/use-case-decisions.md.
Thiết kế và quyết định chuyển đổi nằm tại docs/feature-based-architecture.md.

## Yêu cầu

- FR-01: Backend SHALL đặt nghiệp vụ trong features, hạ tầng trong platform và helper dùng chung trong shared.
- FR-02: WHEN feature cần dữ liệu/nghiệp vụ của feature khác, backend SHALL dùng hợp đồng service công khai, giữ quyền sở hữu và transaction hiện có.
- FR-03: Backend SHALL giữ nguyên các HTTP mapping, validation, role, CSRF, lỗi và dữ liệu trả về hiện có.
- FR-04: Frontend SHALL lắp ghép router/provider/layout trong app và truy cập feature qua public entry.
- FR-05: Frontend SHALL giữ nguyên dữ liệu browser/API/demo, URL, storage key và các tương tác học tập.
- FR-06: Shared SHALL không phụ thuộc feature; các feature SHALL không tạo phụ thuộc vòng.

## Nghiệm thu

- AC-01 (FR-01/02/06): Given source sau refactor, When chạy FeatureArchitectureTest,
  Then không import repository/implementation xuyên feature hoặc có vòng phụ thuộc.
- AC-02 (FR-03): Given Spring và MySQL hiện có, When chạy mvnw.cmd test,
  Then context, CSRF/quyền danh mục, giữ bản công bố và chấm TOPIK tiếp tục qua.
- AC-03 (FR-02/03): Given nhật ký và phiên nhận diện, When gọi service với dữ liệu sai,
  owner khác hoặc nộp lặp, Then giữ lỗi/quyền sở hữu/ẩn đáp án và không ghi XP lần hai.
  Kiểm tra JournalServiceImplTest và RecognitionServiceImplTest.
- AC-04 (FR-04/05/06): Given frontend mới, When chạy npm test/lint/build,
  Then import được resolve, feature dùng public entry, không có cycle và các test cũ tiếp tục qua.

## Ngoài phạm vi

Triển khai chức năng mới; sửa chênh lệch quyền Manager/Admin/Expert; đổi cơ chế persistence;
thêm dependency, entity JPA, cơ chế sự kiện hoặc mock server.

## Tích hợp upstream khi xuất bản base

Bản xuất bản tích hợp BE 1fa6fb9 và FE 6e48de4, giữ hành vi upstream cho đổi mật khẩu,
quản trị tài khoản, quyền danh mục theo vai trò và Manager gửi/duyệt demo.
API mới từ upstream giữ nguyên trong OpenAPI; các test được chuyển/cập nhật, không bỏ.
Không thêm hành vi thu hồi phiên khi khóa ngoài phạm vi D-02.
