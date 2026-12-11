# Quy tắc backend Dami theo Use Case và SOLID

## Phạm vi và tài liệu phải đọc

Áp dụng cho mọi thành viên và AI khi viết, sửa hoặc review code trong repo này.

1. Đọc file này và `AGENTS.md` trước khi sửa.
2. Đọc `.specify/memory/constitution.md`, feature spec liên quan và Use Case Description đã được nhóm chốt cho yêu cầu.
3. Đọc đường đi hiện tại trong code, nơi gọi, API, cấu hình và test bị ảnh hưởng.
4. Trong phần mô tả công việc hoặc PR, ghi mã MF, mã UC và nguồn đặc tả cụ thể. Ghi tên file và phiên bản nếu có. Dùng chính mã của nguồn đã chốt vì các tài liệu cũ có thể đánh số khác nhau.

Chỉ dẫn rõ ràng mới nhất của người dùng có thể cập nhật phạm vi. Khi yêu cầu thay đổi nghiệp vụ đã rõ, cập nhật phần đặc tả liên quan cùng thay đổi code. Nếu các nguồn mâu thuẫn về quyền, trạng thái hoặc kết quả nghiệp vụ và yêu cầu chưa giải quyết được, nêu đúng điểm cần nhóm chốt. Tiếp tục các phần độc lập đã rõ.

Tài liệu tham khảo trong workspace gồm `../outputs/Dami-7-Luong-Chinh-VI.md` và `../outputs/Dami-SRS-Use-Cases-VI.docx`. Kiểm tra chúng có tồn tại và đúng bản nhóm đang dùng. Khi thiếu nguồn cần thiết, tìm trong repo và yêu cầu bổ sung đúng phần còn thiếu. Bản tài liệu do AI tạo chỉ trở thành chuẩn nghiệp vụ khi nhóm xác nhận.

## Bảy luồng nghiệp vụ

| Mã | Luồng |
|---|---|
| MF01 | Truy cập Dami và thiết lập không gian học |
| MF02 | Học Hangul, từ vựng và phát âm |
| MF03 | Đọc hiểu, ôn ngữ pháp và luyện Shadowing |
| MF04 | Luyện thi TOPIK và xem kết quả |
| MF05 | Theo dõi tiến độ, viết nhật ký và tìm học liệu |
| MF06 | Tổ chức hoạt động và theo dõi lớp học |
| MF07 | Phân quyền và công bố học liệu |

Mỗi thay đổi phải bám tác nhân, tiền điều kiện, hậu điều kiện, thứ tự bước, nhánh thay thế và nhánh lỗi của UC tương ứng. Quyền theo mô-đun, điều kiện hoàn thành và chuyển trạng thái phải nhất quán giữa FE và BE.

## Bảo toàn hệ thống hiện tại

- Giữ cấu trúc repo, kiến trúc hiện có và hành vi của các nơi gọi ngoài phạm vi yêu cầu.
- Sửa đúng phạm vi cần thiết. Việc đổi kiến trúc, đổi framework, di chuyển hàng loạt file, đổi tên hàng loạt hoặc viết lại mô-đun cần nằm trong yêu cầu được giao.
- Tái sử dụng component, service và helper phù hợp. Refactor cục bộ chỉ khi cần để hoàn thành yêu cầu hoặc sửa nguyên nhân lỗi.
- Giữ chỉnh sửa local của thành viên khác. Kiểm tra Git diff trước và sau khi làm việc.
- Dữ liệu mẫu, trạng thái browser và dữ liệu máy chủ phải có nguồn rõ ràng. Giữ quyền truy cập khi mở màn mẫu và khi gọi API.
- Mọi thay đổi endpoint, DTO, quyền, mã lỗi hoặc schema phải được đối chiếu với cả hai repo và hợp đồng OpenAPI.
- Giữ secret trong cấu hình local hoặc biến môi trường.

## Đối chiếu Use Case Description

Trước khi sửa, xác định các mục sau trong phạm vi UC đang làm.

| Mục | Điều cần thực hiện |
|---|---|
| Tác nhân chính và phụ | Xác định ai khởi tạo, ai được thao tác và dịch vụ ngoài nào tham gia |
| Tiền điều kiện | Kiểm tra phiên, quyền, dữ liệu và trạng thái cần có |
| Luồng chính | Truy vết từ bước người dùng tới xử lý và kết quả |
| Luồng thay thế và lỗi | Gắn từng nhánh với đúng bước phát sinh, phản hồi và khả năng thử lại |
| Hậu điều kiện | Xác định dữ liệu, trạng thái và màn hình sau khi thành công hoặc thất bại |
| Chuyển tiếp | Kiểm tra liên kết với UC và MF tiếp theo |
| Tiêu chí nghiệm thu | Có bước xác minh hoặc test phù hợp cho hành vi đã thay đổi |

Các nhánh chưa có triển khai phải được báo rõ khi hoàn tất. Với nghiệp vụ cần ghi dữ liệu, kiểm tra cả việc thử lại, nộp lặp và thất bại giữa chừng khi chúng ảnh hưởng tính nhất quán.

## Áp dụng SOLID trong Spring Boot

| Nguyên tắc | Cách áp dụng trong repo BE |
|---|---|
| S — Single Responsibility | Controller tiếp nhận HTTP và chuyển DTO. Service xử lý nghiệp vụ. Repository xử lý dữ liệu. Mỗi lớp có trách nhiệm rõ trong mô-đun |
| O — Open/Closed | Mở rộng hành vi ở service hoặc thành phần đúng trách nhiệm, bảo toàn hợp đồng của các nơi gọi hiện có |
| L — Liskov Substitution | Implementation của service giữ tiền điều kiện, hậu điều kiện, kết quả và lỗi theo hợp đồng interface |
| I — Interface Segregation | Interface theo nghiệp vụ, chỉ cung cấp các thao tác cần thiết cho caller |
| D — Dependency Inversion | Controller dùng service interface theo constitution. Dùng constructor injection và tái sử dụng thành phần truy cập dữ liệu đang có |

Chọn thay đổi nhỏ nhất giải quyết đầy đủ yêu cầu. Các interface hoặc abstraction mới phải có trách nhiệm cụ thể và có nơi gọi sử dụng.

## Cấu trúc và luồng backend

- Giữ mô-đun tại `src/main/java/com/koreanlearning/api/modules/<module>/`.
- Giữ Controller, DTO, service, implementation và repository theo constitution.
- Kiểm tra quyền và quyền sở hữu dữ liệu phía server cho các thao tác yêu cầu xác thực.
- Service chịu trách nhiệm chuyển trạng thái, quy tắc chấm, điều kiện hoàn thành và ranh giới transaction.
- Repository hoặc lớp persistence hiện có chịu trách nhiệm SQL. Tái sử dụng JDBC đang dùng khi phù hợp. Việc chuyển cơ chế lưu trữ phải nằm trong phạm vi yêu cầu.
- Khi gọi nghiệp vụ của mô-đun khác, gọi service mô-đun đó theo constitution.
- Cập nhật `docs/api/openapi.json` cùng thay đổi API và kiểm tra nơi gọi ở `../SWP_BL5_G3_FE`.
- Khi thay đổi schema, thêm migration có version theo quy tắc Flyway và giữ nguyên migration đã áp dụng.
- Duy trì xử lý exception và mã lỗi nhất quán. Thất bại không được để lại dữ liệu dở dang trái với hậu điều kiện UC.
- Kiểm tra cạnh tranh cập nhật và nộp lặp với các nghiệp vụ công bố, chấm điểm hoặc lưu nhiều bước khi có rủi ro thực tế.

## Kiểm tra và bàn giao

- Dùng Maven Wrapper, chạy test service và kiểm tra liên quan. Với thay đổi nghiệp vụ, có test cho luồng chính, dữ liệu sai và điều kiện biên theo constitution.
- Khi sửa controller hoặc security, kiểm tra request hợp lệ, sai dữ liệu, chưa xác thực và thiếu quyền theo UC.
- Khi sửa persistence hoặc migration, kiểm tra trên database kiểm thử phù hợp. Báo đúng giới hạn nếu môi trường thiếu DB.
- Kiểm tra biên dịch và test liên quan qua `./mvnw test` hoặc `mvnw.cmd test` trên Windows.
- PR hoặc báo cáo hoàn thành cần ghi UC đã xử lý, file thay đổi, kết quả kiểm tra và giới hạn còn lại.
