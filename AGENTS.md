# SWP_OL — Hướng dẫn khi code

## Đọc trước khi sửa

- Bắt buộc đọc `USE_CASE_SOLID_RULES.md` trước khi viết, sửa hoặc review code.
- Đối chiếu Use Case Description đã chốt và áp dụng các quy tắc SOLID trong file đó cho yêu cầu hiện tại.
- Đọc `.specify/memory/constitution.md` và đặc tả tính năng liên quan nếu có.
- Nếu sửa hợp đồng API, đối chiếu `SWP_OL_BE/docs/api/openapi.json` từ thư mục cha
  hoặc `docs/api/openapi.json` khi đang ở repo BE.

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
