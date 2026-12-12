# SWP_BL5_G3_BE — Hướng dẫn khi code

## Đọc trước khi sửa

- Bắt buộc đọc `USE_CASE_SOLID_RULES.md` trước khi viết, sửa hoặc review code.
- Đọc `docs/use-case-list.md` (68 UC) và `docs/use-case-decisions.md` trước khi sửa nghiệp vụ; áp dụng quy tắc SOLID trong file rule.
- Theo quyết định ngày 12/12/2026: giữ bản công bố khi sửa nháp; khóa tài khoản phải thu hồi hoặc từ chối phiên đang hoạt động.
- Phân biệt 55 UC giao diện, 9 UC API-only, 4 UC demo; ghi rõ chênh lệch checkout. Không tự gán 7 MF hoặc vai trò Expert từ tài liệu cũ.
- Đọc `.specify/memory/constitution.md` và đặc tả tính năng liên quan nếu có.
- Nếu sửa hợp đồng API, đối chiếu `docs/api/openapi.json` khi đang ở repo này;
  từ thư mục cha dùng `SWP_BL5_G3_BE/docs/api/openapi.json`.

## Ponytail

Áp dụng các quy tắc này mỗi khi viết, sửa hoặc review code trong project.

- Đọc luồng hiện tại, các nơi gọi, cấu hình và test liên quan trước khi sửa.
- Ưu tiên tái sử dụng component, service hoặc helper của repo. Nếu chưa có, dùng
  khả năng có sẵn của Java, Spring Boot, React, trình duyệt hoặc dependency hiện tại.
- Chọn thay đổi nhỏ nhất đáp ứng đầy đủ yêu cầu. Chỉ thêm dependency, lớp trung gian
  hoặc cấu hình khi bài toán cần. Giữ cấu trúc module BE và feature FE.
- Sửa lỗi tại nguyên nhân gốc. Kiểm tra các nơi gọi và trường hợp biên bị ảnh hưởng.
- Giữ validation, phân quyền, xử lý lỗi, toàn vẹn dữ liệu và khả năng tiếp cận.
  Chạy kiểm tra liên quan và bổ sung test cho nghiệp vụ chính hoặc hồi quy có rủi ro.
- Báo rõ kết quả kiểm tra và giới hạn còn lại nếu có.

Nguồn: [Ponytail](https://github.com/DietrichGebert/ponytail).
