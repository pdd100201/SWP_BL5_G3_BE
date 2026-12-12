# Quy tắc backend SWP391_BL5_G3 theo Use Case và SOLID

## Đọc trước khi sửa

1. Đọc `AGENTS.md`, file này, `docs/use-case-list.md` và `docs/use-case-decisions.md`.
2. Đọc `.specify/memory/constitution.md`, spec liên quan, code/caller, cấu hình, OpenAPI và test bị ảnh hưởng.
3. Xác định mã UC, tác nhân, nguồn dữ liệu và chế độ API/demo/cục bộ; ghi rõ những gì chưa có ở checkout.
4. Khi nguồn mâu thuẫn, áp dụng thứ tự ở dưới và hỏi lại điểm chưa được quyết định; tiếp tục phần độc lập đã rõ.

## Nguồn nghiệp vụ và cách áp dụng

- Nguồn cho phạm vi công việc mới là [Use Case List](docs/use-case-list.md), tài liệu người dùng cung cấp ngày 12/12/2026, và [quyết định làm rõ](docs/use-case-decisions.md).
- Giữ nguyên hệ mã `UC-01` đến `UC-68`, tên Use Case và Feature bằng tiếng Anh, mô tả bằng tiếng Việt. Không đổi thành `UC01`–`UC84` hoặc gộp với hệ mã của đặc tả dự kiến.
- Có **55 UC giao diện, 9 UC API-only, 4 UC demo**. Đây là kiểm kê theo mốc mã nguồn trong tài liệu, không phải cam kết toàn bộ đã triển khai hoặc đã chạy được ở checkout hiện tại.
- Nghiệp vụ là nền tảng học tiếng Hàn: **Hangul, TOPIK**. Không lấy Hanzi/HSK, hệ thống phòng khám hoặc đề xuất AI trước đây làm yêu cầu của repo.
- Trong PR/báo cáo, ghi UC, Feature, nguồn và quyết định liên quan. Chỉ ghi mã MF khi công việc thật sự tham chiếu một luồng đã được xác nhận; danh sách mới không định nghĩa MF nên không bắt buộc gán vào 7 MF cũ.
- Đối với phạm vi nghiệp vụ giao nhau, ưu tiên quyết định mới của người dùng, rồi danh sách UC này. Constitution tiếp tục áp dụng cho kiến trúc, SOLID và kiểm tra. Đặc tả/lược đồ cũ được dùng làm bối cảnh; phần mâu thuẫn phải nêu rõ, không tự dùng để thay đổi quyền hoặc hành vi đã chốt.
- Danh sách UC chưa có đầy đủ tiền/hậu điều kiện và mã lỗi. Đọc code, OpenAPI và spec liên quan; hỏi lại trước khi triển khai nếu còn mơ hồ về quyền, dữ liệu, hoàn thành, chuyển trạng thái hoặc kết quả. Tiếp tục các phần độc lập đã rõ.
- Bảo toàn cấu trúc feature FE/module BE hiện có. Yêu cầu ngày 12/12/2026 đã cho phép áp dụng feature-based; dùng đường dẫn theo constitution 2.0.0 và docs/feature-based-architecture.md.

## Ma trận phạm vi use case

| Feature | Mã UC | Phạm vi ghi nhận |
|---|---|---|
| Authentication | UC-01, UC-02, UC-03 | Giao diện |
| Profile Management | UC-04, UC-05, UC-50 | Giao diện |
| Learning Settings | UC-06, UC-07 | Giao diện |
| Hangul Writing | UC-08, UC-09, UC-54 | Giao diện |
| Hangul Recognition | UC-10 | Giao diện |
| Pronunciation | UC-11, UC-12, UC-13 | Giao diện |
| Reading Comprehension | UC-14 | Giao diện |
| Grammar | UC-15, UC-16, UC-44, UC-57 | Giao diện |
| Study Room | UC-17, UC-18 | Giao diện |
| TOPIK | UC-19, UC-20 | Giao diện |
| Video Shadowing | UC-21, UC-22, UC-23, UC-43, UC-55 | Giao diện |
| Learning Progress | UC-24 | Giao diện |
| Achievements | UC-25 | Giao diện |
| Collectibles | UC-26 | Giao diện |
| Writing Journal | UC-27, UC-28, UC-29 | Giao diện |
| Learning Resources | UC-30 | Giao diện |
| Books | UC-31 | Giao diện |
| Podcasts | UC-32, UC-46 | Giao diện |
| Blog | UC-33, UC-47 | Giao diện |
| Tutor Directory | UC-34, UC-35, UC-56 | Giao diện |
| Content Management | UC-36, UC-37, UC-38, UC-39, UC-40 | Giao diện |
| Study Dashboard | UC-42 | Giao diện |
| Language Settings | UC-48 | Giao diện |
| Dashboard Personalization | UC-49 | Giao diện |
| Account Administration | UC-51, UC-52, UC-53 | Giao diện |
| Administration | UC-41, UC-45 | API-only |
| Writing Journal | UC-58, UC-59, UC-60 | API-only |
| Profile Management | UC-61, UC-62 | API-only |
| Grammar | UC-63 | API-only |
| Hangul Recognition | UC-64 | API-only |
| Content Review | UC-65, UC-66, UC-67, UC-68 | Demo |

“Giao diện” là nhóm của tài liệu, không mặc định mọi thao tác đều có API hoặc lưu trên máy chủ.

## Quy tắc nghiệp vụ chung cho FE và BE

### Tài khoản và tác nhân

- Dùng tác nhân Khách, Learner, Manager, Admin theo từng UC. Không tự tạo vai trò Expert cho UC-65–68; không suy ra mọi Manager/Admin được dùng API riêng của Learner.
- UC-01–03: đăng ký học viên bằng tên hiển thị/email/mật khẩu, xác thực email/mật khẩu của tài khoản hoạt động, đăng xuất kết thúc phiên và về Trang chính học tập. Google login và đặt lại mật khẩu qua liên kết không nằm trong 68 UC.
- UC-04/05: phân biệt tên hiển thị tài khoản trên máy chủ với tên gọi/avatar lời chào cục bộ của UC-49. Không dùng tùy chỉnh dashboard để sửa hồ sơ tài khoản ngầm.
- UC-50: xác minh mật khẩu hiện tại, kiểm tra mật khẩu mới và xác nhận, lưu bản băm; không lưu/log mật khẩu thuần. Chính sách cụ thể dùng hợp đồng đã chốt.
- UC-51–53: Admin tìm tài khoản theo email/tên có phân trang; đổi vai trò Learner/Manager/Admin; từ chối tự hạ quyền và tự khóa. Không thay quy tắc tự hạ quyền bằng quy tắc “chỉ chặn Admin cuối cùng”.
- **D-02 / UC-53:** khóa tài khoản phải chặn đăng nhập mới và thu hồi hoặc từ chối cả các phiên đang hoạt động. Chi tiết và nghiệm thu ở `docs/use-case-decisions.md`. Đây là yêu cầu đích mới, không khẳng định code hiện đã đáp ứng.
- UC-41/45 chỉ là API đọc/ghi quyền mô-đun của tài khoản Manager được cấu hình. Không tự diễn giải thành quản trị nhiều Manager theo từng mô-đun. Theo danh sách mới, quyền danh mục UC-36–40 dựa trên vai trò Manager hoặc Admin; kiểm tra mô-đun còn trong code là chênh lệch phải xử lý riêng khi triển khai.

### Nguồn dữ liệu và mức lưu trữ

- UC-06/07, UC-48/49: tùy chọn học/cá nhân hóa dashboard/ngôn ngữ landing ở trình duyệt; xuất JSON gồm cài đặt và tiến độ bài mẫu, không tuyên bố là bản sao toàn bộ tài khoản máy chủ.
- UC-61/62 là API tùy chọn tài khoản trên máy chủ cho người đã đăng nhập. Không tự đồng bộ hai chiều hoặc ghi đè tùy chọn cục bộ UC-06 khi chưa có quy tắc hợp nhất.
- UC-14, UC-23/24, UC-35, UC-54/55 và UC-65–68 nêu phạm vi phiên trình duyệt/demo. Không quảng bá dữ liệu này là lưu lâu dài hoặc đồng bộ đa thiết bị.
- UC-10/13 có khác biệt API/dữ liệu mẫu; ghi đúng nguồn và cách lưu cho từng chế độ. UC-25/26 chỉ quy định thông tin hiển thị, không mặc định mọi chỉ số/huy hiệu đều tính từ dữ liệu máy chủ.
- Lỗi API không được biến thành thành công dữ liệu mẫu. Lưu trữ trình duyệt thất bại phải có phản hồi phù hợp; không lưu password hoặc session credential vào dữ liệu xuất.

### Học tập và điều kiện hoàn thành

- UC-08/09/54: duyệt chữ đã công bố có phân trang; luyện theo mẫu/nhớ; ghi nhận chữ đã luyện và trạng thái Đang học khi phù hợp. Chỉ thao tác xác nhận đã luyện của UC-54 mới đặt bài mẫu Đã hoàn thành theo luồng đã mô tả; không tự thêm chấm đúng nét, thử thách tính giờ hoặc SRS.
- UC-10/64: nộp bài nhận diện để chấm và xem giải thích; kết quả API lưu theo phiên và chỉ trả lại kết quả thuộc học viên tương ứng. Không coi chọn đáp án chưa nộp là hoàn thành.
- UC-11–13: tách xem lộ trình, tra bảng âm và hoàn thành bài; kết quả hoàn thành lưu API hoặc trạng thái màn hình theo chế độ.
- UC-15/16/44/57 và UC-63: tìm/xem chủ điểm, đánh dấu Đã thuộc, xem tổng hợp và đặt Cần ôn qua API. Không tự thêm lịch ôn hay phiên ôn ngữ pháp chưa có trong danh sách.
- UC-17/18: góc học gồm bộ học đã công bố, bài và số mục đã học. Không suy ra thêm cơ chế đăng ký khóa học hoặc lớp học có giáo viên.
- UC-19/20: TOPIK I/II, chế độ luyện tập hoặc tính giờ; nộp bài/hết giờ để chấm và hiển thị điểm từng phần, đáp án. Kiểm tra nộp lặp/timeout đồng thời khi sửa luồng này. Không tự thêm lịch sử thi, phân tích chất lượng đề hoặc luyện theo dạng.
- UC-21–23/43/55: danh mục video công bố, phụ đề theo thời gian, phát lại câu, tải script, xác nhận hoàn thành và tiếp tục từ mốc câu đã lưu trong cùng phiên. Không suy ra ghi âm, nghe chép hoặc ghi chú theo đoạn.

### Nhật ký, tài nguyên và gia sư

- UC-27–29 và UC-58–60: truy cập danh sách/tìm/chi tiết/tạo/sửa/xóa nhật ký trong phạm vi tài khoản sở hữu. Xóa từ giao diện cần xác nhận; tìm kiếm API trả kết quả có phân trang. Không biến UC-58–60 thành UI đã có.
- UC-30–34/46/47/56: tìm học liệu/sách/podcast/gia sư, đọc blog/giới thiệu lớp và mở liên kết nguồn; copy podcast có phương án sao chép thủ công. Không tự thêm mua bán, thanh toán hoặc đăng ký lớp.
- UC-35 chỉ lưu nháp hồ sơ gia sư trong phiên; không suy ra đã nộp, duyệt hoặc công khai hồ sơ lên máy chủ.
- UC-26 chỉ xem vật phẩm và điều kiện mở khóa; không suy ra tạo/xuất bưu thiếp hoặc giao dịch sticker.

### Quản lý và công bố nội dung

- UC-36–40 chỉ áp dụng quản lý danh mục **Hangul, Shadowing, TOPIK** bởi Manager hoặc Admin. Không tự mở CRUD quản trị cho ngữ pháp, sách, podcast hay gia sư.
- **D-01 / UC-38/39:** lưu bản sửa thành nháp vẫn giữ phiên bản công bố cũ cho học viên; công bố thành công mới thay phiên bản. UC-40 ngừng công bố gỡ nội dung khỏi danh mục và giữ nháp. Lỗi thao tác không được làm mất bản đang công bố.
- UC-65–68 chỉ chạy demo ở `#/workspace`, `#/review` khi Vite dev và `VITE_LEARNING_CATALOG_API=false`. Manager dùng cả bước gửi và xử lý duyệt; không tự thêm yêu cầu hai người độc lập hoặc vai trò Expert từ spec cũ.
- Demo: bản nháp có tên/nội dung → Chờ duyệt; từ Chờ duyệt được duyệt thành Đã công bố hoặc trả thành Yêu cầu chỉnh sửa kèm lý do. Các hành động ngoài chuyển trạng thái đã mô tả cần được xác định trước khi mở rộng.
- API-only UC-41/45, UC-58–64 không tự trở thành màn hình. Demo UC-65–68 không tự trở thành API, pipeline kiểm duyệt production hay cơ chế bảo mật.

## Chênh lệch checkout và tài liệu lịch sử

- Mốc tài liệu: FE `6e48de4`, BE `1fa6fb9`. Mốc HEAD trước lần cập nhật rule này: FE `bfaa56d`, BE `6297928`; cả hai có thay đổi local của người dùng.
- Đọc `docs/use-case-decisions.md` mục D-03 trước khi triển khai quyền Manager/Admin, quản trị tài khoản hoặc demo duyệt. Không ghi các UC là đã triển khai chỉ dựa vào tài liệu của mốc khác.
- Đặc tả 84 mã UC, 7 MF, vai trò Expert hoặc phần lớp học trong tài liệu cũ không tự mở rộng phạm vi 68 UC. Không xóa tính năng/code sẵn có chỉ vì nó ngoài phạm vi; tách khỏi phạm vi nghiệm thu và hỏi lại khi yêu cầu chạm tới nó.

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
| Chuyển tiếp | Kiểm tra liên kết với UC tiếp theo và MF đã được xác nhận nếu có |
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

- Giữ mô-đun tại `src/main/java/com/koreanlearning/api/features/<feature>/`.
- Giữ Controller, DTO, service, implementation và repository theo constitution.
- Kiểm tra quyền và quyền sở hữu dữ liệu phía server cho các thao tác yêu cầu xác thực.
- UC-53 phải được thực thi phía server đối với mọi phiên đang hoạt động sau khi khóa; không chỉ ẩn UI hoặc chặn biểu mẫu đăng nhập. Cơ chế cụ thể và mã lỗi theo hợp đồng API được chốt khi triển khai.
- Lưu nháp/công bố theo D-01 phải giữ bản công bố độc lập; chỉ đổi bản công khai sau khi thao tác công bố thành công.
- Service chịu trách nhiệm chuyển trạng thái, quy tắc chấm, điều kiện hoàn thành và ranh giới transaction.
- Repository hoặc lớp persistence hiện có chịu trách nhiệm SQL. Tái sử dụng JDBC đang dùng khi phù hợp. Việc chuyển cơ chế lưu trữ phải nằm trong phạm vi yêu cầu.
- Khi gọi nghiệp vụ của mô-đun khác, gọi service mô-đun đó theo constitution.
- Cập nhật `docs/api/openapi.json` cùng thay đổi API và kiểm tra nơi gọi ở `../SWP_BL5_G3_FE`.
- Khi thay đổi schema, thêm migration có version theo quy tắc Flyway và giữ nguyên migration đã áp dụng.
- Duy trì xử lý exception và mã lỗi nhất quán. Thất bại không được để lại dữ liệu dở dang trái với hậu điều kiện UC.
- Kiểm tra cạnh tranh cập nhật và nộp lặp với các nghiệp vụ công bố, chấm điểm hoặc lưu nhiều bước khi có rủi ro thực tế.

## Kiểm tra và bàn giao

- Với thay đổi chỉ Markdown/quy tắc, kiểm tra diff, đường dẫn, đủ mã UC và tính nhất quán tài liệu; không bắt buộc chạy test ứng dụng.
- Khi thay đổi code, dùng Maven Wrapper, chạy test service và kiểm tra liên quan. Với thay đổi nghiệp vụ, có test cho luồng chính, dữ liệu sai và điều kiện biên theo constitution.
- Khi sửa controller hoặc security, kiểm tra request hợp lệ, sai dữ liệu, chưa xác thực và thiếu quyền theo UC.
- Khi sửa persistence hoặc migration, kiểm tra trên database kiểm thử phù hợp. Báo đúng giới hạn nếu môi trường thiếu DB.
- Khi thay đổi code BE, kiểm tra biên dịch và test liên quan qua `./mvnw test` hoặc `mvnw.cmd test` trên Windows.
- PR hoặc báo cáo hoàn thành cần ghi UC đã xử lý, file thay đổi, kết quả kiểm tra và giới hạn còn lại.
