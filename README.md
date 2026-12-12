# Dami Korean — Backend

Backend Spring Boot/Java 21 theo **feature-based modular monolith**. Mỗi feature
chứa controller, service, implementation, repository và DTO theo nhu cầu.
Toàn bộ vẫn chạy trong một ứng dụng; dữ liệu được truy cập bằng JDBC/MySQL.

## Chạy và kiểm tra

Yêu cầu: JDK 21, MySQL và schema `korean_learning_v2` đã được chuẩn bị.

Thiết lập `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`,
`SPRING_DATASOURCE_PASSWORD` trong môi trường của bạn. Không commit credential.
Flyway hiện tắt và Hibernate dùng `ddl-auto: none`; chạy ứng dụng không tự tạo schema.

```powershell
.\mvnw.cmd spring-boot:run
.\mvnw.cmd test
```

Ứng dụng mặc định chạy tại `http://localhost:8080`; health: `GET /api/health`.
Hợp đồng API: [OpenAPI](docs/api/openapi.json), [hướng dẫn API](docs/api/README.md).

## Tìm code theo chức năng

```text
src/main/java/com/koreanlearning/api/
├── KoreanLearningApiApplication.java
├── features/
│   ├── authentication/       # Đăng nhập, đăng xuất, cookie session, CSRF
│   ├── account/              # Đăng ký, hồ sơ, mật khẩu, tùy chọn và dữ liệu users
│   ├── administration/       # Quản trị tài khoản và quyền mô-đun
│   ├── hangul/recognition/   # Nhận diện và kết quả bài làm
│   ├── grammar/              # Chủ điểm và trạng thái ngữ pháp
│   ├── pronunciation/        # Bảng âm, bài luyện, hoàn thành
│   ├── studycollection/      # Bộ học và bài học
│   ├── topik/                # HTTP API bộ đề TOPIK
│   ├── shadowing/            # HTTP API video Shadowing
│   ├── contentmanagement/    # Danh mục phiên bản, nháp và công bố
│   ├── learningprogress/     # Snapshot lượt học và sự kiện hoàn tất
│   ├── achievement/          # Tổng hợp XP, streak, hành trình
│   ├── collectible/          # Postcards, stickers và huy hiệu
│   └── journal/              # Nhật ký theo tài khoản sở hữu
├── platform/                # Security, config, health, helper JDBC
└── shared/                  # Helper API dùng chung
```

Luồng: **Controller → Service → Repository → Database**.
`api/` bên trong feature là hợp đồng Java dùng giữa các feature; HTTP API nằm trong
`controller/`. Feature khác không import repository hoặc implementation của nhau.
Các thao tác quản trị dữ liệu tài khoản đi qua `AccountAccess` của account.

## Phạm vi base hiện tại

- Đã tích hợp thay đổi của upstream `1fa6fb9`: đổi mật khẩu, quản trị tài khoản,
  quyền danh mục cho Manager/Admin và ánh xạ vai trò dữ liệu cũ khi xác thực.
- Giữ dữ liệu bản nháp và bản công bố độc lập; repository danh mục chung hiện nằm
  trong contentmanagement để bảo toàn cơ chế version/lock/transaction.
- Giữ test nghiệp vụ và bổ sung kiểm tra ranh giới feature, validation, quyền sở hữu,
  chấm nhận diện và trạng thái huy hiệu. Test Spring context cần MySQL cấu hình hợp lệ.
- Không đưa `target/`, class/JAR hay report sinh tự động vào Git.

Yêu cầu thu hồi/từ chối mọi phiên đang hoạt động sau khi khóa tài khoản (D-02) vẫn
cần triển khai riêng; quản trị tài khoản hiện không phải bằng chứng đã đáp ứng yêu cầu đó.
API và UI chưa triển khai vẫn được ghi rõ trong tài liệu use case.

Chi tiết: [kiến trúc và bảng ánh xạ](docs/feature-based-architecture.md),
[68 use case](docs/use-case-list.md), [quyết định nghiệp vụ](docs/use-case-decisions.md).
