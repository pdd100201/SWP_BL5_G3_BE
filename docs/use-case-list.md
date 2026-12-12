# SWP391_BL5_G3 — Use Case List

**Mốc đối chiếu 12/12/2026.** Frontend `6e48de4`, backend `1fa6fb9`. Tài liệu ghi nhận 55 use case trên giao diện hiện tại, 9 use case chỉ có API và 4 use case trong demo. Tên use case và nhóm tính năng dùng tiếng Anh. Mô tả dùng tiếng Việt.

## Giao diện hiện tại

| ID | Use Case | Feature | Use Case Description |
| --- | --- | --- | --- |
| UC-01 | Create Learner Account | Authentication | Khách nhập tên hiển thị, email và mật khẩu. Hệ thống kiểm tra thông tin và tạo tài khoản học viên. |
| UC-02 | Log In with Email and Password | Authentication | Người dùng nhập email và mật khẩu. Hệ thống xác thực tài khoản đang hoạt động, tạo phiên và mở trang chính theo vai trò. |
| UC-03 | Log Out | Authentication | Người dùng đăng xuất. Hệ thống kết thúc phiên và chuyển về Trang chính học tập. |
| UC-04 | View Personal Profile | Profile Management | Học viên mở trang Tài khoản. Hệ thống hiển thị email và tên hiển thị của tài khoản đang đăng nhập. |
| UC-05 | Update Account Display Name | Profile Management | Học viên nhập tên hiển thị mới trên trang Tài khoản. Hệ thống lưu thay đổi vào hồ sơ tài khoản. |
| UC-06 | Update Learning Preferences | Learning Settings | Học viên điều chỉnh tùy chọn học tập, chẳng hạn mục tiêu Hangul hằng ngày, cấp độ TOPIK ưu tiên hoặc gợi ý nét viết. Hệ thống lưu tùy chọn trong trình duyệt và áp dụng trên màn hình liên quan. |
| UC-07 | Export Learning Data | Learning Settings | Học viên yêu cầu xuất dữ liệu. Hệ thống tải xuống tệp JSON chứa cài đặt và tiến độ bài mẫu. |
| UC-08 | Browse Hangul Characters | Hangul Writing | Học viên mở danh mục Hangul. Hệ thống hiển thị theo trang các chữ đã công bố để học viên chọn chữ cần luyện. |
| UC-09 | Practice Writing a Hangul Character | Hangul Writing | Học viên luyện viết theo mẫu hoặc theo trí nhớ. Hệ thống hiển thị nét đã vẽ, ghi nhận chữ đã luyện trong mục tiêu hằng ngày và cập nhật tiến độ bài mẫu sang Đang học khi phù hợp. |
| UC-10 | Complete a Recognition Exercise | Hangul Recognition | Học viên chọn chế độ và số câu, trả lời rồi nộp bài. Hệ thống chấm bài và hiển thị số câu đúng cùng phần giải thích. Ở chế độ API, kết quả được lưu trên máy chủ. |
| UC-11 | View the Pronunciation Roadmap | Pronunciation | Học viên chọn một chặng trong lộ trình phát âm. Hệ thống hiển thị các bài học của chặng đó. |
| UC-12 | Consult the Hangul Sound Chart | Pronunciation | Học viên tra cứu một âm trong bảng âm Hangul. Hệ thống hiển thị hướng dẫn và cung cấp tùy chọn nghe mẫu. |
| UC-13 | Complete a Pronunciation Lesson | Pronunciation | Học viên luyện các âm của bài và xác nhận hoàn thành. Hệ thống ghi nhận kết quả trên máy chủ khi bật API hoặc trong trạng thái màn hình khi dùng dữ liệu mẫu. |
| UC-14 | Complete a Reading Exercise | Reading Comprehension | Học viên đọc đoạn văn mẫu, chọn đáp án và kiểm tra câu trả lời. Hệ thống hiển thị phản hồi và ghi nhận hoàn thành bài mẫu trong phiên trình duyệt. |
| UC-15 | Find Grammar Topics | Grammar | Học viên tìm theo từ khóa hoặc lọc theo cấp độ TOPIK, phân loại và trạng thái học. Hệ thống hiển thị chủ điểm phù hợp cùng mẫu câu, giải thích và ví dụ. |
| UC-16 | Mark a Grammar Topic as Mastered | Grammar | Học viên đánh dấu một chủ điểm là Đã thuộc. Hệ thống lưu trạng thái và cập nhật tổng hợp tiến độ ngữ pháp. |
| UC-17 | Browse Study Collections | Study Room | Học viên chọn mục Phát âm, Giáo trình, TOPIK hoặc Đọc hiểu. Hệ thống hiển thị các bộ học đã công bố trong mục đó. |
| UC-18 | View a Study Collection | Study Room | Học viên mở một bộ học. Hệ thống hiển thị các bài và số mục đã học của từng bài. |
| UC-19 | Browse TOPIK Test Sets | TOPIK | Học viên chọn TOPIK I hoặc TOPIK II. Hệ thống hiển thị các đề ở cấp độ đó, số câu nghe, số câu đọc và thời lượng thi. |
| UC-20 | Take a TOPIK Mock Test | TOPIK | Học viên làm đề ở chế độ luyện tập hoặc thi tính giờ. Khi học viên nộp bài hoặc hết giờ thi, hệ thống chấm bài, hiển thị kết quả từng phần và đáp án đúng. |
| UC-21 | Practice with a Shadowing Video | Video Shadowing | Học viên mở bài video để nhắc lại các câu theo mẫu. Hệ thống đồng bộ phụ đề với đoạn đang phát và cho phép phát lại câu đã chọn. |
| UC-22 | Download a Shadowing Script | Video Shadowing | Học viên yêu cầu tải lời luyện của bài Shadowing. Hệ thống cung cấp tệp văn bản chứa lời luyện. |
| UC-23 | Mark a Shadowing Lesson as Completed | Video Shadowing | Học viên xác nhận đã luyện xong bài Shadowing. Hệ thống lưu trạng thái hoàn thành trong phiên trình duyệt. |
| UC-24 | View Sample Lesson Progress | Learning Progress | Học viên mở trang Tiến độ học. Hệ thống hiển thị từng bài mẫu ở trạng thái Chưa hoàn thành, Đang học hoặc Đã hoàn thành dựa trên dữ liệu của phiên trình duyệt. |
| UC-25 | View Learning Achievements | Achievements | Học viên mở trang Hành trình. Hệ thống hiển thị chuỗi ngày học, kỷ lục, XP, số chữ đã thuộc, các chặng học và trạng thái huy hiệu. |
| UC-26 | View Collectibles | Collectibles | Học viên mở bộ Postcards hoặc Sticker trong Nhật ký. Hệ thống hiển thị điều kiện nhận từng vật phẩm và trạng thái mở khóa. |
| UC-27 | View Personal Journal Entries | Writing Journal | Học viên mở Nhật ký viết. Hệ thống hiển thị tiêu đề, ngày và nội dung các bài thuộc tài khoản của học viên. |
| UC-28 | Create a Journal Entry | Writing Journal | Học viên nhập tiêu đề, ngày và nội dung. Hệ thống kiểm tra dữ liệu, lưu bài viết mới và cập nhật danh sách. |
| UC-29 | Delete a Journal Entry | Writing Journal | Học viên chọn bài nhật ký của mình và xác nhận xóa. Hệ thống xóa bài và cập nhật danh sách. |
| UC-30 | Search the Learning Library | Learning Resources | Khách nhập từ khóa trong Thư viện. Hệ thống hiển thị các tài nguyên phù hợp và đường dẫn đến mục liên quan. |
| UC-31 | Find a Recommended Book | Books | Khách tìm theo tên sách, đơn vị phát hành hoặc nhà bán. Hệ thống hiển thị sách phù hợp cùng liên kết đến nhà bán. |
| UC-32 | Find a Podcast Episode | Podcasts | Khách tìm hoặc sắp xếp các tập podcast. Hệ thống hiển thị các tập phù hợp và cung cấp liên kết nghe trên nền tảng nguồn. |
| UC-33 | Read a Blog Article | Blog | Khách chọn một bài viết. Hệ thống mở trang chi tiết và hiển thị toàn bộ nội dung bài. |
| UC-34 | Find a Tutor | Tutor Directory | Khách tìm theo từ khóa, khu vực hoặc chuyên môn. Hệ thống hiển thị các hồ sơ gia sư phù hợp. |
| UC-35 | Save a Tutor Application Draft | Tutor Directory | Người muốn làm gia sư nhập tên hiển thị, hình thức dạy, chuyên môn và giới thiệu lớp. Hệ thống kiểm tra thông tin và lưu nháp trong phiên trình duyệt. |
| UC-36 | View the Managed Content Catalog | Content Management | Quản lý hoặc Quản trị viên mở trung tâm học liệu. Hệ thống hiển thị thống kê danh mục và cho phép xem các mục cùng trạng thái công bố trong Hangul, Shadowing và TOPIK. |
| UC-37 | Create a Content Draft | Content Management | Quản lý hoặc Quản trị viên nhập học liệu mới cho Hangul, Shadowing hoặc TOPIK. Hệ thống kiểm tra nội dung và tạo bản nháp. |
| UC-38 | Revise Learning Content | Content Management | Quản lý hoặc Quản trị viên chỉnh sửa học liệu hiện có. Hệ thống lưu bản chỉnh sửa dưới dạng bản nháp để công bố sau. |
| UC-39 | Publish Learning Content | Content Management | Quản lý hoặc Quản trị viên công bố một bản nháp hợp lệ. Hệ thống đưa phiên bản đã công bố vào danh mục dành cho học viên. |
| UC-40 | Unpublish Learning Content | Content Management | Quản lý hoặc Quản trị viên ngừng công bố một học liệu. Hệ thống gỡ học liệu khỏi danh mục của học viên và giữ bản nháp để chỉnh sửa. |
| UC-42 | Find a Sample Lesson | Study Dashboard | Học viên nhập từ khóa tìm bài mẫu trên Trang chính. Hệ thống hiển thị các bài phù hợp cùng liên kết mở bài. |
| UC-43 | Browse Shadowing Lessons | Video Shadowing | Học viên mở danh mục Shadowing. Hệ thống hiển thị tiêu đề, tác giả và số câu luyện của các bài video đã công bố. |
| UC-44 | View Grammar Progress | Grammar | Học viên chọn một cấp độ TOPIK. Hệ thống hiển thị số chủ điểm đã thuộc trên tổng số chủ điểm và số chủ điểm cần ôn. |
| UC-46 | Copy a Podcast Episode Link | Podcasts | Khách yêu cầu sao chép liên kết tập podcast. Hệ thống sao chép URL vào bộ nhớ tạm hoặc hiển thị URL để khách sao chép thủ công. |
| UC-47 | Browse Blog Articles | Blog | Khách mở Blog. Hệ thống hiển thị danh sách bài viết cùng danh mục và đoạn giới thiệu. |
| UC-48 | Change Landing Page Language | Language Settings | Khách chọn tiếng Việt hoặc tiếng Anh. Hệ thống đổi ngôn ngữ trang giới thiệu và ghi nhớ lựa chọn trong trình duyệt. |
| UC-49 | Customize Study Dashboard Identity | Dashboard Personalization | Học viên đặt tên gọi và chọn hình đại diện cho lời chào trên Trang chính. Hệ thống lưu cấu hình trong trình duyệt và áp dụng vào lời chào. |
| UC-50 | Change Account Password | Profile Management | Học viên nhập mật khẩu hiện tại, mật khẩu mới và xác nhận. Hệ thống xác minh mật khẩu hiện tại, kiểm tra yêu cầu của mật khẩu mới rồi lưu bản băm mới để dùng cho lần đăng nhập tiếp theo. |
| UC-51 | Browse User Accounts | Account Administration | Quản trị viên mở danh sách tài khoản và có thể tìm theo email hoặc tên hiển thị. Hệ thống trả kết quả theo trang, kèm vai trò và trạng thái của từng tài khoản. |
| UC-52 | Update User Role | Account Administration | Quản trị viên đổi vai trò của một tài khoản thành Learner, Manager hoặc Admin. Hệ thống lưu vai trò và từ chối yêu cầu nếu Quản trị viên tự hạ quyền tài khoản đang đăng nhập. |
| UC-53 | Update Account Status | Account Administration | Quản trị viên chuyển tài khoản sang Hoạt động hoặc Đã khóa. Hệ thống lưu trạng thái, từ chối thao tác tự khóa và chặn lần đăng nhập mới bằng tài khoản bị khóa. |
| UC-54 | Mark Hangul Practice as Completed | Hangul Writing | Học viên chọn Xác nhận đã luyện trên màn luyện viết. Hệ thống lưu bài mẫu Hangul là Đã hoàn thành trong phiên trình duyệt và cập nhật tiến độ. |
| UC-55 | Resume a Shadowing Lesson | Video Shadowing | Học viên mở lại bài Shadowing chưa hoàn thành trong cùng phiên trình duyệt. Nếu đã lưu một câu luyện, hệ thống mở bài từ mốc thời gian của câu đó. |
| UC-56 | View a Tutor Class Description | Tutor Directory | Khách mở nội dung của một lớp trong hồ sơ gia sư. Hệ thống hiển thị phần giới thiệu lớp và hình thức học. |
| UC-57 | View Grammar Topic Details | Grammar | Học viên mở chi tiết một chủ điểm ngữ pháp. Hệ thống hiển thị phần giải thích và các ví dụ có bản dịch. |

## Chức năng chỉ có API

| ID | Use Case | Feature | Use Case Description |
| --- | --- | --- | --- |
| UC-41 | Update Manager Module Permissions | Administration | Quản trị viên gửi danh sách mô-đun mới cho tài khoản Quản lý được cấu hình. API lưu và trả danh sách đã cập nhật. Danh mục học liệu hiện cấp quyền theo vai trò Manager hoặc Admin. |
| UC-45 | View Manager Module Permissions | Administration | Quản trị viên truy vấn quyền mô-đun. API trả tài khoản Quản lý được cấu hình và danh sách mô-đun được giao. Màn Quản lý tài khoản hiện xem vai trò và trạng thái tài khoản. |
| UC-58 | Search Personal Journal Entries | Writing Journal | Học viên tìm bài nhật ký của mình theo từ khóa qua API. Hệ thống trả danh sách bài phù hợp theo trang. |
| UC-59 | View a Personal Journal Entry | Writing Journal | Học viên yêu cầu một bài nhật ký cụ thể theo mã. Hệ thống trả thông tin bài viết thuộc tài khoản đó. |
| UC-60 | Update a Journal Entry | Writing Journal | Học viên gửi tiêu đề, ngày và nội dung đã sửa của một bài nhật ký. Hệ thống kiểm tra dữ liệu và lưu thay đổi vào bài hiện có. |
| UC-61 | View Account Preferences | Profile Management | Người dùng đã đăng nhập truy vấn tùy chọn tài khoản. Hệ thống trả múi giờ, ngôn ngữ và mục tiêu học hằng ngày cùng thông tin hồ sơ. |
| UC-62 | Update Account Preferences | Profile Management | Người dùng đã đăng nhập gửi múi giờ, ngôn ngữ và mục tiêu học hằng ngày. Hệ thống kiểm tra và lưu các tùy chọn vào tài khoản trên máy chủ. |
| UC-63 | Flag a Grammar Topic for Review | Grammar | Học viên đặt trạng thái của một chủ điểm thành Cần ôn. Hệ thống lưu trạng thái để học viên có thể tra cứu chủ điểm theo bộ lọc Cần ôn. |
| UC-64 | Retrieve a Previous Recognition Result | Hangul Recognition | Học viên yêu cầu kết quả của một phiên nhận diện đã hoàn thành theo mã phiên. Hệ thống trả lại điểm và phản hồi đã lưu của phiên đó. |

## Chức năng trong demo

Các luồng dưới đây chạy qua route `#/workspace` và `#/review` khi chạy Vite dev với `VITE_LEARNING_CATALOG_API=false`. Phiên bản hiện tại dùng vai trò Manager cho cả hai bước gửi và xử lý bản duyệt.

| ID | Use Case | Feature | Use Case Description |
| --- | --- | --- | --- |
| UC-65 | View the Content Review Queue | Content Review | Quản lý mở hàng chờ kiểm duyệt. Hệ thống hiển thị các bản gửi theo trạng thái trong phiên trình duyệt. |
| UC-66 | Submit a Lesson Draft for Review | Content Review | Quản lý gửi bản nháp bài học có tên và nội dung. Hệ thống chuyển bản nháp sang Chờ duyệt trong phiên trình duyệt. |
| UC-67 | Approve a Submitted Lesson Draft | Content Review | Quản lý duyệt một bản đang chờ. Hệ thống chuyển bài mẫu sang Đã công bố trong dữ liệu demo. |
| UC-68 | Request Changes to a Submitted Lesson | Content Review | Quản lý nhập lý do và trả lại bản đang chờ duyệt. Hệ thống lưu lý do và chuyển bản sang Yêu cầu chỉnh sửa trong phiên trình duyệt. |

## Đối chiếu đặc tả dự kiến

[Đặc tả bốn luồng](tong-hop-luong-va-use-case.md) liệt kê 84 mã nguồn từ `UC01` đến `UC84`. Các mã này dùng hệ đánh số riêng. Một số dòng trong đó mô tả các bước của cùng một mục tiêu. Ví dụ chọn chế độ, làm phần nghe, làm phần đọc và nộp đề nằm trong `UC-20 – Take a TOPIK Mock Test` của bảng này.

| Nhóm | Ví dụ mục tiêu trong đặc tả còn thiếu luồng triển khai tương ứng |
| --- | --- |
| Tài khoản | Yêu cầu đặt lại mật khẩu và đặt lại mật khẩu qua liên kết (`UC04–UC05` của đặc tả). |
| Hangul và từ vựng | Thử thách viết tính giờ, thực hiện phiên ôn theo lịch và tra cứu lịch sử ôn (`UC19`, `UC23`, `UC26`). |
| Đọc hiểu và ngữ pháp | Quản lý ghi chú cá nhân theo bài đọc, lên lịch ôn và thực hiện phiên ôn ngữ pháp (`UC42–UC44`). |
| TOPIK | Luyện theo dạng câu hỏi, xem lịch sử các lượt thi và phân tích chất lượng đề (`UC62–UC65`). |
| Shadowing | Ghi âm tự đối chiếu, nghe chép, lưu ghi chú theo đoạn và xem lại bản thu (`UC77–UC78`, `UC80`, `UC83`). |

Các mục trên là ví dụ chênh lệch phạm vi. Tổng 68 use case trong ba bảng không bao gồm phần chỉ mới có trong đặc tả.

## Phạm vi xác minh

Danh sách dựa trên đối chiếu mã nguồn tĩnh. Hai mục đổi vai trò và đổi trạng thái tài khoản dùng chung biểu mẫu và request, với hai kết quả nghiệp vụ riêng.

- Điều hướng và theo dõi tiến độ. [AppRoutes.jsx](https://github.com/pdd100201/SWP_BL5_G3_FE/blob/6e48de4/src/routes/AppRoutes.jsx) · [ShadowingPlayer.jsx](https://github.com/pdd100201/SWP_BL5_G3_FE/blob/6e48de4/src/features/shadowing/components/ShadowingPlayer.jsx)
- Hồ sơ và quản trị tài khoản. [LearnerAccountPage.jsx](https://github.com/pdd100201/SWP_BL5_G3_FE/blob/6e48de4/src/features/account/screens/LearnerAccountPage.jsx) · [AccountManagementPage.jsx](https://github.com/pdd100201/SWP_BL5_G3_FE/blob/6e48de4/src/features/admin/screens/AccountManagementPage.jsx) · [AccountManagementService.java](https://github.com/pdd100201/SWP_BL5_G3_BE/blob/1fa6fb9/src/main/java/com/koreanlearning/api/modules/admin/service/AccountManagementService.java)
- Quyền học liệu và hợp đồng API. [ModuleContentAccess.java](https://github.com/pdd100201/SWP_BL5_G3_BE/blob/1fa6fb9/src/main/java/com/koreanlearning/api/modules/learningcontent/service/ModuleContentAccess.java) · [OpenAPI](https://github.com/pdd100201/SWP_BL5_G3_BE/blob/1fa6fb9/docs/api/openapi.json)
- Các chức năng chỉ có API. [AccountController.java](https://github.com/pdd100201/SWP_BL5_G3_BE/blob/1fa6fb9/src/main/java/com/koreanlearning/api/modules/account/controller/AccountController.java) · [JournalController.java](https://github.com/pdd100201/SWP_BL5_G3_BE/blob/1fa6fb9/src/main/java/com/koreanlearning/api/modules/journal/controller/JournalController.java) · [ModuleGrantController.java](https://github.com/pdd100201/SWP_BL5_G3_BE/blob/1fa6fb9/src/main/java/com/koreanlearning/api/modules/admin/controller/ModuleGrantController.java) · [GrammarController.java](https://github.com/pdd100201/SWP_BL5_G3_BE/blob/1fa6fb9/src/main/java/com/koreanlearning/api/modules/grammar/controller/GrammarController.java) · [RecognitionController.java](https://github.com/pdd100201/SWP_BL5_G3_BE/blob/1fa6fb9/src/main/java/com/koreanlearning/api/modules/recognition/controller/RecognitionController.java)
- Luồng duyệt nội dung trong demo. [Workspace.jsx](https://github.com/pdd100201/SWP_BL5_G3_FE/blob/6e48de4/src/features/workspace/screens/Workspace.jsx) · [learningState.js](https://github.com/pdd100201/SWP_BL5_G3_FE/blob/6e48de4/src/features/learning/learningState.js)

Liên kết nguồn ở phần đối chiếu trỏ tới commit lịch sử để giữ khả năng truy vết.
Vị trí code hiện hành xem [feature-based-architecture.md](feature-based-architecture.md).
