# Kiến trúc backend theo feature

Ngày áp dụng: 12/12/2026. Nguồn thiết kế: tài liệu người dùng cung cấp
`feature-based-architecture.md`; phạm vi lần này là tổ chức mã nguồn hiện có.

Giữ nguyên URL, API contract, database schema, storage key và hành vi nghiệp vụ.
Không thêm TypeScript, TanStack Query, React Hook Form, MSW, dependency hay feature trống.
Các ví dụ trong tài liệu thiết kế là cấu trúc mục tiêu; không coi chúng là chức năng đã có.

## Cấu trúc thực tế

`src/main/java/com/koreanlearning/api/`:

`KoreanLearningApiApplication.java` khởi động Spring; `platform` chứa hạ tầng;
`shared/api/ApiData.java` chứa helper dùng chung; `features` chứa nghiệp vụ.

| Trước | Sau | Trách nhiệm |
|---|---|---|
| modules/auth | features/authentication | HTTP session, đăng nhập/đăng xuất |
| modules/account | features/account | Hồ sơ, tùy chọn, tài khoản/credential |
| modules/admin | features/administration | Quyền mô-đun Manager hiện có |
| modules/learningcontent | features/contentmanagement | Aggregate danh mục bản nháp/công bố |
| modules/recognition | features/hangul/recognition | Phiên nhận diện, chấm, kết quả |
| modules/studyroom | features/studycollection | Bộ học và bài |
| modules/achievements | features/achievement | Tổng hợp hành trình và huy hiệu |
| modules/hangul, topik, shadowing, grammar, pronunciation, journal | features cùng nghiệp vụ | Giữ tên chức năng hiện có |
| common/persistence/LearningStore | repository của grammar, journal, recognition, pronunciation, studycollection, collectible, learningprogress + AccountAccess | Tách kho SQL tổng hợp theo trách nhiệm |
| config | platform/config, platform/security | Cấu hình chung và Spring Security |
| modules/health | platform/health | Health endpoint |

## Phụ thuộc và sở hữu dữ liệu

- Controller → service → repository; SQL nằm trong repository.
- Authentication gọi `AccountAccess` để nạp credential. Các feature lấy user ID/múi giờ
  qua hợp đồng này; không cập nhật trực tiếp hồ sơ ở feature khác.
- `StudyCollectionAccess` cung cấp bộ học/bài cho pronunciation và achievement.
- `LearningAttemptAccess` cung cấp snapshot lượt nhận diện/phát âm, khóa hàng và ghi sự kiện học.
  Transaction của các service chấm/hoàn thành vẫn bao trùm save và activity như trước.
- `CollectibleAccess` cung cấp postcards/stickers và trạng thái huy hiệu cho achievement.
  HTTP postcards/stickers vẫn ở `/api/v1/journal/me/...`, nhưng controller đã thuộc collectible.
- `platform/persistence/JsonJdbc` chỉ chuyển cột JSON sang JsonNode; không chứa truy vấn nghiệp vụ.
- Service interface hiện có được giữ làm public contract; không import repository/impl xuyên feature.

## Quyết định giữ aggregate danh mục

Repository danh mục hiện quản lý đồng thời phiên bản Hangul, Shadowing và TOPIK,
gồm CRC, khóa collection, lưu nháp và công bố trong cùng mô hình dữ liệu.
Lần này giữ một `LearningContentRepository` trong contentmanagement và public
`LearningContentService` cho các controller học liệu. Đây là khác biệt có chủ đích
so với việc tách toàn bộ persistence danh mục vào ba feature trong bản đề xuất:
không nhân bản quy trình phiên bản hoặc thay đổi ranh giới transaction cùng lúc.
Các bảng, SQL, quyền và endpoint hiện có được bảo toàn.

## Phạm vi chưa triển khai

Không tạo backend reading, resources, tutor hoặc contentreview khi checkout chưa có code.
Không bổ sung chức năng API-only thành UI. Các package-info chỉ khai báo package trống
của scaffold đã bỏ; không xóa tính năng đang chạy.

Chênh lệch UC-36–45, UC-50–53 và demo Expert/Manager đã ghi tại
[use-case-decisions.md](use-case-decisions.md) vẫn còn; refactor không sửa quyền hay triển khai UC mới.

## Kiểm tra

Chạy `mvnw.cmd test`. Test hiện gồm context Spring/MySQL, bảo mật/CSRF danh mục,
phiên bản công bố, chấm TOPIK, tài khoản, quyền sở hữu nhật ký, ẩn đáp án/nộp lặp nhận diện
và trạng thái huy hiệu. Không thay migration hoặc OpenAPI.

## Bản base đưa lên GitHub

Đã tích hợp upstream `1fa6fb9` vào các đường dẫn feature mới, gồm đổi mật khẩu,
quản trị tài khoản và quyền danh mục Manager/Admin. Demo hiện dùng Manager gửi/duyệt;
không còn vai trò Expert trong frontend. Các ghi chú về checkout cũ phía trên là lịch sử refactor.
Giữ test nghiệp vụ, bỏ theo dõi build/cache/dependency và xóa scaffold không sử dụng.
Xem README để chạy ứng dụng và tìm code theo nghiệp vụ.
