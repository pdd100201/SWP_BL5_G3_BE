# Game Box — phiên chơi và XP (giai đoạn 3)

## Mục tiêu và phạm vi

Người học đăng nhập chơi Ghép âm tiết Hangul, Xếp khối Hangul và Bắt từ vựng TOPIK. Server tạo phiên, chấm đáp án và lưu XP. Mưa chữ hiện dùng bảng luyện nét ở frontend; phần xác thực nét và XP cho game này chưa có trong phạm vi endpoint phiên chơi.

## Yêu cầu

- **FR-01** WHEN learner bắt đầu trò và chọn easy, medium hoặc hard, server SHALL tạo phiên thuộc learner đó và trả câu hỏi không kèm đáp án đúng.
- **FR-02** WHEN learner nộp một đáp án cho mỗi câu, server SHALL so với ngân hàng câu hỏi server và trả correct, total, accuracyPercent và xpEarned.
- **FR-03** WHEN phiên đã hoàn thành được nộp lại, server SHALL trả kết quả đã lưu và SHALL NOT thêm sự kiện XP.
- **FR-04** IF trò, độ khó, id hoặc số đáp án không hợp lệ, server SHALL trả HTTP 400 và SHALL NOT ghi thưởng.
- **FR-05** WHILE learner truy cập phiên của tài khoản khác, server SHALL trả HTTP 404.

## Quy tắc thưởng

Ván đạt ít nhất 60% đáp án đúng nhận 50 XP; đúng toàn bộ cộng 50 XP. Nhân 1.2 cho medium hoặc 1.5 cho hard. Hệ số streak được áp dụng sau đó; XP thực nhận tối đa 150 XP/ván. Ván dưới 60% vẫn lưu kết quả nhưng nhận 0 XP. Sự kiện ghi vào `learning_events`, snapshot vào `learning_attempts` với loại REVIEW sẵn có.

Tối đa ba phiên Game Box nhận XP trong một ngày theo múi giờ tài khoản; phiên tiếp theo vẫn lưu kết quả nhưng nhận 0 XP. Đáp án được xáo trộn theo phiên.

## Nghiệm thu

- **AC-01** Given phiên hard có ba đáp án đúng, When nộp, Then nhận 150 XP.
- **AC-02** Given phiên đã hoàn thành, When nộp lại, Then kết quả không đổi và số sự kiện XP vẫn là một.
- **AC-03** Given sai định dạng, When gọi API, Then nhận 400.

## Chưa triển khai trong bước này

Ghép âm tiết và Xếp khối còn dùng bộ mẫu server. Bắt từ vựng lấy các mục VOCABULARY đã công bố trong DB và đóng băng câu hỏi, đáp án của từng phiên; cần ít nhất ba nghĩa khác nhau để bắt đầu. Chưa có danh sách weak item, bưu thiếp và nhật ký game. Mưa chữ chưa cấp XP game vì server chưa thể kiểm chứng hình dạng nét do trình duyệt gửi.
