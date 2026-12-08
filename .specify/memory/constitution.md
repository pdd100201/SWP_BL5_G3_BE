<!--
Sync Impact Report
- Phiên bản: 1.0.0 → 1.1.0 (MINOR)
- Mục mới: Executable Specification theo Chương 5 của LinhNDM.
- Mục bổ sung: kiểm tra trước khi hoàn tất có đối chiếu spec và tiêu chí nghiệm thu.
- Nguyên tắc kiến trúc giữ nguyên. Không có placeholder hoãn.
- Tài liệu dự án cập nhật trong lần này: constitution.
-->

# SWP_OL (Korean Learning Platform) Constitution

## Core Principles

### I. Backend tổ chức theo module nghiệp vụ

- Mỗi nghiệp vụ nằm tại `SWP_OL_BE/src/main/java/com/koreanlearning/api/modules/<module>/`.
  Các module gồm `auth`, `account`, `hangul`, `vocabulary`, `practice`, `review` và các
  module khác của dự án.
- `controller/` nhận HTTP request, validate dữ liệu đầu vào và gọi service.
  `dto/` tách Request DTO và Response DTO. API không trả trực tiếp JPA entity.
- `service/` chứa interface. `service/impl/` chứa class triển khai, quy tắc nghiệp vụ
  và ranh giới transaction. Khi cần nghiệp vụ của module khác, gọi service của module đó.
- Module lưu dữ liệu đặt JPA entity tại `entity/` và truy vấn tại `repository/`.
  Package được thêm khi module có trách nhiệm tương ứng. Ví dụ cấu trúc đích của
  `practice` gồm `controller/PracticeController.java`, `dto/StartPracticeRequest.java`,
  `dto/PracticeAttemptResponse.java`, `service/PracticeService.java`,
  `service/impl/PracticeServiceImpl.java`, `entity/PracticeAttempt.java` và
  `repository/PracticeAttemptRepository.java`.
- Từ package gốc, đặt cấu hình bảo mật tại `config/SecurityConfiguration.java` và xử lý
  ngoại lệ dùng chung tại `common/exception/`.

### II. Frontend tổ chức theo tính năng

- Mỗi tính năng nằm tại `SWP_OL_FE/src/features/<feature>/`. Các feature gồm `home`,
  `auth` và các feature học như `hangul`, `vocabulary`, `practice`, `review` khi triển khai.
- Dùng `api/` cho hàm gọi BE như `hangulApi.js`, `screens/` cho màn hình `.jsx` và
  CSS riêng, `components/` cho component `.jsx` nội bộ. Tạo thư mục theo nhu cầu.
- Layout và UI dùng chung lần lượt ở `src/shared/components/layout/` và
  `src/shared/components/ui/`. Định tuyến ở `src/routes/AppRoutes.jsx`. Dùng `public/`
  cho file cần URL cố định và `src/assets/` cho tài nguyên import vào source.
- Feature gọi backend qua API layer và `src/shared/services/apiClient.js`. API client
  dùng `fetch`, xử lý lỗi HTTP và cấu hình chung. Component dùng API layer đã có.
  Màn hình gọi API phải hiển thị trạng thái tải và lỗi HTTP.

### III. Hợp đồng API và thay đổi dữ liệu

- Cập nhật `SWP_OL_BE/docs/api/openapi.json` cùng thay đổi về endpoint, tham số,
  request, response, quyền hoặc mã lỗi. Đối chiếu request và response của FE với hợp đồng đó.
- Đặt migration Flyway tại `SWP_OL_BE/src/main/resources/db/migration/`. Khi đưa
  thay đổi schema vào dự án, thêm migration có version và cập nhật tài liệu schema.
  Giữ nguyên migration đã áp dụng. Bật Flyway và kiểm tra migration trước khi
  dùng cơ chế này cho thay đổi schema đầu tiên.

### IV. Bảo mật và đặt tên

- Đọc secret và credential từ biến môi trường hoặc cấu hình local được loại khỏi
  Git. Không hardcode trong mã nguồn hay cấu hình đưa lên Git.
- Java dùng `PascalCase` cho class/interface và `camelCase` cho biến/method.
  Tên package module dùng chữ thường cho một từ như `practice`. Với tên ghép,
  dùng `camelCase` theo quy ước module của dự án.
- React dùng `PascalCase.jsx` cho component/screen và `camelCase.js` cho API/service.
  CSS dùng `kebab-case.css` hoặc giữ quy ước sẵn có của feature, ví dụ `Home.css`.

### V. Kiểm thử nghiệp vụ và validate đầu vào

- Viết unit test cho logic nghiệp vụ chính ở tầng Service. Đặt test song song với
  package được kiểm thử tại
  `SWP_OL_BE/src/test/java/com/koreanlearning/api/modules/<module>/service/impl/`,
  ví dụ `PracticeServiceImplTest.java`.
- Test luồng hợp lệ, đầu vào sai và các điều kiện biên có ảnh hưởng đến nghiệp vụ.
  BE phải validate dữ liệu đầu vào trước khi xử lý hoặc ghi DB. FE hiển thị lỗi
  validation cho người dùng khi màn hình có nhập liệu.

## Tech Stack

- **SWP_OL_BE** dùng Java 21, Spring Boot, Maven (`pom.xml`), Spring Security,
  Spring Data JPA và MySQL. Package gốc là `com.koreanlearning.api`. Cấu hình ứng
  dụng đặt tại `src/main/resources/application.yaml`. Flyway là chuẩn migration
  của dự án.
- **SWP_OL_FE** dùng React, JavaScript (`.jsx`, `.js`), CSS thuần và Vite.
  `vite.config.js` proxy `/api` sang Spring Boot khi dev. Địa chỉ mặc định là
  `http://127.0.0.1:8080`, có thể đổi qua `API_PROXY_TARGET`.

## Executable Specification

Mỗi thay đổi nghiệp vụ có feature spec Markdown mô tả hành vi quan sát được.
Dùng phần thiết kế hoặc plan cho quyết định triển khai. Các ràng buộc bắt buộc
của dự án và hành vi có thể quan sát qua API vẫn phải thể hiện trong spec.

### Nội dung feature spec

| Mục | Nội dung cần xác định |
| --- | --- |
| Bối cảnh và mục tiêu | Vấn đề người dùng gặp, kết quả mong muốn và cách đo nếu có. |
| Tác nhân và quyền | Ai được thực hiện từng thao tác và trong điều kiện nào. |
| Yêu cầu chức năng | Mỗi yêu cầu có mã `FR-xx`, điều kiện và kết quả quan sát được. |
| Yêu cầu phi chức năng | Ngưỡng đo và điều kiện đo cho yêu cầu áp dụng. Giữ câu hỏi mở khi chưa chốt ngưỡng. |
| Mô hình dữ liệu | Dữ liệu vào/ra, ràng buộc và trạng thái liên quan. Đối chiếu với OpenAPI và schema hiện có. |
| Xử lý lỗi | Với từng lỗi áp dụng, ghi điều kiện, kết quả, mã HTTP nếu qua API và thay đổi dữ liệu nếu có. |
| Tiêu chí nghiệm thu | Mã `AC-xx`, viết theo Given–When–Then. Liên kết tới yêu cầu và ca kiểm thử. |
| Ngoài phạm vi | Những hành vi hoặc tình huống mà tính năng này chưa xử lý. |

### Cách diễn đạt yêu cầu

Dùng EARS để xác định một hành vi kiểm thử được trong mỗi câu. Chọn mẫu theo
điều kiện cần diễn tả.

| Trường hợp | Từ khóa EARS |
| --- | --- |
| Quy tắc luôn áp dụng | `SHALL` |
| Phản hồi một sự kiện | `WHEN … SHALL …` |
| Quy tắc trong một trạng thái | `WHILE … SHALL …` |
| Năng lực phụ thuộc tính năng tùy chọn | `WHERE … SHALL …` |
| Phản hồi tình huống lỗi hoặc bất thường | `IF … THEN … SHALL …` |

`SHALL` là bắt buộc, `SHOULD` là khuyến nghị có lý do, `MAY` là tùy chọn.
Với `SHALL NOT`, nêu rõ hành vi bị cấm và cách kiểm tra khi áp dụng.

Ví dụ từ API đang chạy. **FR-01** — `WHEN` backend đang chạy và client gửi
`GET /api/health`, backend `SHALL` trả HTTP 200 với JSON `{"status":"UP"}`.
**AC-01** — Given backend đang chạy, When gọi endpoint, Then nhận HTTP 200
và trường `status` bằng `UP`. Kiểm tra bằng một HTTP request và hai assertion.

### Mức chi tiết và cách duyệt

- **Sketch** cho thay đổi nhỏ, ít rủi ro. Ghi đủ thông tin áp dụng ở dạng ngắn.
- **Detailed** khi thay đổi nhiều bước, có phân quyền, ghi dữ liệu hoặc cần
  đồng bộ BE/FE. Liệt kê luồng chính, lỗi và điều kiện biên liên quan.
- **Formal** khi rủi ro hoặc độ phức tạp cao. Mô tả các trạng thái, chuyển trạng
  thái hợp lệ và bất hợp lệ bằng bảng hoặc sơ đồ khi hành vi phụ thuộc trạng thái.

Người phụ trách phác thảo mục tiêu, tác nhân, luồng chính và ranh giới. Trong lần
review đặc tả, kiểm tra lỗ hổng logic, yêu cầu mâu thuẫn, tình huống biên và từ ngữ
mơ hồ. Người phụ trách chốt các điểm ảnh hưởng hành vi trước khi triển khai.
Viết code và test từ bản đặc tả đã chốt. Mỗi tiêu chí nghiệm thu phải có ca kiểm
thử hoặc bước xác minh tương ứng. Đối chiếu thay đổi với phạm vi đã định.

Tham chiếu [Chương 5 — Executable Specification](https://linhndm.io.vn/5/index.html).

## Kiểm tra trước khi hoàn tất

1. Đối chiếu file mới với module hoặc feature sở hữu chức năng. Kiểm tra controller,
   service, DTO và repository thực hiện đúng trách nhiệm.
2. Nếu đổi API hoặc DB, kiểm tra hợp đồng OpenAPI, tài liệu schema, migration liên
   quan và chỗ FE gọi API trước khi duyệt thay đổi.
3. Chạy unit test service liên quan. Với thay đổi FE, kiểm tra tải, kết quả,
   lỗi HTTP và lỗi validation áp dụng cho màn hình.
4. Kiểm tra diff để bảo đảm phần thay đổi không chứa secret hoặc credential.
5. Đối chiếu thay đổi nghiệp vụ với bản spec đã chốt, phạm vi và các ca kiểm
   thử hoặc bước xác minh tương ứng với từng tiêu chí nghiệm thu.

## Governance

- Constitution áp dụng chung cho `SWP_OL_BE` và `SWP_OL_FE`. Khi review thay đổi,
  đối chiếu các nguyên tắc liên quan. Nếu cần thay đổi một nguyên tắc bắt buộc,
  cập nhật constitution và ghi rõ lý do, phạm vi ảnh hưởng, cách chuyển đổi nếu có.
- Dùng MAJOR khi bỏ hoặc thay nguyên tắc theo cách không tương thích, MINOR khi
  thêm nguyên tắc hoặc mở rộng quy tắc đáng kể, PATCH khi sửa cách diễn đạt mà
  giữ nguyên yêu cầu. Giữ ngày thông qua ban đầu và cập nhật ngày sửa đổi.

**Version**: 1.1.0 | **Ratified**: 2026-12-08 | **Last Amended**: 2026-12-08
