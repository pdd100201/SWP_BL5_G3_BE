# Danh mục API Dami

Đối chiếu mã nguồn backend tại commit `bf2c79b` với [hợp đồng OpenAPI](openapi.json). Tài liệu gồm **55 API có đường xử lý trong mã nguồn** và **210 API dự kiến** trong hợp đồng.

Khi chạy local, URL mặc định là `http://localhost:8080`. Cột quyền và mã phản hồi lấy từ OpenAPI. Xem chi tiết tham số, nội dung request và cấu trúc response trong hợp đồng. Danh mục xác nhận đường xử lý trong mã nguồn, chưa kiểm thử từng endpoint qua HTTP.

## API hiện có

Dấu † chỉ API đã có handler nhưng OpenAPI còn ghi `planned`. Hai endpoint đăng nhập và đăng xuất của Learning Catalog được Spring Security xử lý. Các endpoint `/api/v1/auth/*` là nhóm xác thực tài khoản riêng.

### Learning catalog (19)

| Phương thức và đường dẫn | Chức năng | Quyền | Mã phản hồi theo OpenAPI | Nơi xử lý |
|---|---|---|---|---|
| `GET /api/v1/hangul` | List published resources without TOPIK answer keys | PUBLIC | 200, 404 | `HangulController.java` |
| `GET /api/v1/hangul/management` | Read drafts and publications for assigned managers or admins | MANAGER_OR_ADMIN | 200, 401, 403, 404 | `HangulController.java` |
| `PUT /api/v1/hangul/management/{id}` | Save, publish or archive a resource in an assigned module | MANAGER | 200, 400, 401, 403, 404, 409 | `HangulController.java` |
| `GET /api/v1/video/lessons/management` | Read drafts and publications for assigned managers or admins | MANAGER_OR_ADMIN | 200, 401, 403, 404 | `ShadowingController.java` |
| `PUT /api/v1/video/lessons/management/{id}` | Save, publish or archive a resource in an assigned module | MANAGER | 200, 400, 401, 403, 404, 409 | `ShadowingController.java` |
| `GET /api/v1/topik/tests/management` | Read drafts and publications for assigned managers or admins | MANAGER_OR_ADMIN | 200, 401, 403, 404 | `TopikTestController.java` |
| `PUT /api/v1/topik/tests/management/{id}` | Save, publish or archive a resource in an assigned module | MANAGER | 200, 400, 401, 403, 404, 409 | `TopikTestController.java` |
| `POST /api/v1/topik/tests/{id}/result` | Grade practice against a published TOPIK revision | PUBLIC | 200, 400, 403, 404, 409 | `TopikTestController.java` |
| `GET /api/v1/learning-catalog/admin/manager-grants` | Read configured manager grants | ADMIN | 200, 401, 403, 404 | `ModuleGrantController.java` |
| `PUT /api/v1/learning-catalog/admin/manager-grants` | Replace catalog manager grants | ADMIN | 200, 400, 401, 403, 404 | `ModuleGrantController.java` |
| `GET /api/v1/learning-catalog/session` | Read catalog session and CSRF token | PUBLIC | 200 | `LearningContentController.java` |
| `POST /api/v1/learning-catalog/login` | Open a catalog session | PUBLIC | 204, 401, 403 | `SecurityConfiguration.java` |
| `POST /api/v1/learning-catalog/logout` | Close the catalog session | PUBLIC | 204, 403 | `SecurityConfiguration.java` |
| `GET /api/v1/learning-catalog/published/{kind}` | List published resources without TOPIK answer keys | PUBLIC | 200, 404 | `LearningContentController.java` |
| `GET /api/v1/learning-catalog/staff/{kind}` | Read drafts and publications for assigned managers or admins | MANAGER_OR_ADMIN | 200, 401, 403, 404 | `LearningContentController.java` |
| `PUT /api/v1/learning-catalog/staff/{kind}/{id}` | Save, publish or archive a resource in an assigned module | MANAGER | 200, 400, 401, 403, 404, 409 | `LearningContentController.java` |
| `POST /api/v1/learning-catalog/published/topik/{id}/result` | Grade practice against a published TOPIK revision | PUBLIC | 200, 400, 403, 404, 409 | `LearningContentController.java` |
| `GET /api/v1/topik/tests` | List published resources without TOPIK answer keys | PUBLIC | 200, 404 | `TopikTestController.java` |
| `GET /api/v1/video/lessons` | List published resources without TOPIK answer keys | PUBLIC | 200, 404 | `ShadowingController.java` |

### Frontend extensions (28)

| Phương thức và đường dẫn | Chức năng | Quyền | Mã phản hồi theo OpenAPI | Nơi xử lý |
|---|---|---|---|---|
| `GET /api/v1/writing/recognition/config` | get Recognition Config | LEARNER | 200, 400, 401, 403, 404 | `RecognitionController.java` |
| `POST /api/v1/writing/recognition/sessions` | start Recognition Session | LEARNER | 201, 400, 401, 403, 404, 409 | `RecognitionController.java` |
| `GET /api/v1/writing/recognition/sessions/{sessionId}` | get Recognition Session | LEARNER | 200, 400, 401, 403, 404 | `RecognitionController.java` |
| `PUT /api/v1/writing/recognition/sessions/{sessionId}/submission` | submit Recognition Session | LEARNER | 200, 400, 401, 403, 404, 409 | `RecognitionController.java` |
| `GET /api/v1/writing/recognition/sessions/{sessionId}/result` | get Recognition Outcome | LEARNER | 200, 400, 401, 403, 404, 409 | `RecognitionController.java` |
| `GET /api/v1/reading/grammar-topics` | list Public Grammar Topics | LEARNER | 200, 400, 401, 403, 404 | `GrammarController.java` |
| `GET /api/v1/reading/grammar-topics/{code}` | get Public Grammar Topic | LEARNER | 200, 400, 401, 403, 404 | `GrammarController.java` |
| `GET /api/v1/reading/me/grammar-summary` | get Grammar Summary | LEARNER | 200, 400, 401, 403, 404 | `GrammarController.java` |
| `PUT /api/v1/reading/me/grammar-topics/{code}/state` | set Grammar Learning State | LEARNER | 200, 400, 401, 403, 404, 409 | `GrammarController.java` |
| `GET /api/v1/pronunciation/stages` | list Pronunciation Stages | LEARNER | 200, 400, 401, 403, 404 | `PronunciationController.java` |
| `GET /api/v1/pronunciation/sounds` | list Pronunciation Sounds | LEARNER | 200, 400, 401, 403, 404 | `PronunciationController.java` |
| `GET /api/v1/pronunciation/stages/{code}/lessons` | list Pronunciation Lessons | LEARNER | 200, 400, 401, 403, 404 | `PronunciationController.java` |
| `GET /api/v1/pronunciation/lessons/{code}` | get Pronunciation Lesson | LEARNER | 200, 400, 401, 403, 404 | `PronunciationController.java` |
| `POST /api/v1/pronunciation/sessions` | start Pronunciation Session | LEARNER | 201, 400, 401, 403, 404, 409 | `PronunciationController.java` |
| `GET /api/v1/pronunciation/sessions/{sessionId}` | get Pronunciation Session | LEARNER | 200, 400, 401, 403, 404 | `PronunciationController.java` |
| `PUT /api/v1/pronunciation/sessions/{sessionId}/submission` | complete Pronunciation Session | LEARNER | 200, 400, 401, 403, 404, 409 | `PronunciationController.java` |
| `GET /api/v1/study-room/collections` | list Study Room Collections | LEARNER | 200, 400, 401, 403, 404 | `StudyRoomController.java` |
| `GET /api/v1/study-room/collections/{code}/lessons` | list Study Room Lessons | LEARNER | 200, 400, 401, 403, 404 | `StudyRoomController.java` |
| `GET /api/v1/journal/me/postcards` | list My Postcards | LEARNER | 200, 400, 401, 403, 404 | `JournalController.java` |
| `GET /api/v1/journal/me/stickers` | list My Stickers | LEARNER | 200, 400, 401, 403, 404 | `JournalController.java` |
| `GET /api/v1/journal/me/entries` | list My Journal Entries | LEARNER | 200, 400, 401, 403, 404 | `JournalController.java` |
| `POST /api/v1/journal/me/entries` | create My Journal Entry | LEARNER | 201, 400, 401, 403, 404, 409 | `JournalController.java` |
| `GET /api/v1/journal/me/entries/{entryId}` | get My Journal Entry | LEARNER | 200, 400, 401, 403, 404 | `JournalController.java` |
| `PUT /api/v1/journal/me/entries/{entryId}` | update My Journal Entry | LEARNER | 200, 400, 401, 403, 404, 409 | `JournalController.java` |
| `DELETE /api/v1/journal/me/entries/{entryId}` | delete My Journal Entry | LEARNER | 204, 400, 401, 403, 404, 409 | `JournalController.java` |
| `GET /api/v1/achievements/me/summary` | get My Achievement Summary | LEARNER | 200, 400, 401, 403, 404 | `AchievementsController.java` |
| `GET /api/v1/achievements/me/journey` | get My Journey | LEARNER | 200, 400, 401, 403, 404 | `AchievementsController.java` |
| `GET /api/v1/achievements/me/badges` | list My Achievement Badges | LEARNER | 200, 400, 401, 403, 404 | `AchievementsController.java` |

### Health (1)

| Phương thức và đường dẫn | Chức năng | Quyền | Mã phản hồi theo OpenAPI | Nơi xử lý |
|---|---|---|---|---|
| `GET /api/health` | get Health | PUBLIC | 200, 404 | `HealthController.java` |

### Foundation (7)

| Phương thức và đường dẫn | Chức năng | Quyền | Mã phản hồi theo OpenAPI | Nơi xử lý |
|---|---|---|---|---|
| `POST /api/v1/auth/register` | Đăng ký tài khoản | PUBLIC | 202, 400, 404, 409 | `AuthController.java` † |
| `POST /api/v1/auth/login` | Đăng nhập bằng JSON và mở phiên | PUBLIC | 200, 400, 404, 409 | `AuthController.java` † |
| `DELETE /api/v1/auth/session` | Đăng xuất và hủy phiên | MEMBER | 204, 401, 403, 404, 409 | `AuthController.java` † |
| `GET /api/v1/me` | Xem hồ sơ tài khoản | MEMBER | 200, 401, 403, 404 | `AccountController.java` † |
| `PATCH /api/v1/me` | Cập nhật hồ sơ tài khoản | MEMBER | 200, 400, 401, 403, 404, 409 | `AccountController.java` † |
| `GET /api/v1/me/preferences` | Đọc tùy chọn tài khoản | MEMBER | 200, 401, 403, 404 | `AccountController.java` † |
| `PUT /api/v1/me/preferences` | Cập nhật tùy chọn tài khoản | MEMBER | 200, 400, 401, 403, 404, 409 | `AccountController.java` † |

## API dự kiến trong OpenAPI

Các endpoint dưới đây có trong hợp đồng và chưa tìm thấy đường xử lý tương ứng trong mã nguồn hiện tại.

### Foundation (9)

| Phương thức và đường dẫn | Chức năng dự kiến | Quyền theo OpenAPI |
|---|---|---|
| `POST /api/v1/auth/password-recovery` | request Password Recovery | PUBLIC |
| `POST /api/v1/auth/password-reset` | reset Password | PUBLIC |
| `GET /api/v1/admin/accounts` | list Accounts | ADMIN |
| `GET /api/v1/admin/accounts/{userId}` | get Account | ADMIN |
| `PUT /api/v1/admin/accounts/{userId}/lock` | lock Account | ADMIN |
| `DELETE /api/v1/admin/accounts/{userId}/lock` | unlock Account | ADMIN |
| `PUT /api/v1/admin/accounts/{userId}/module-grants` | replace Module Grants | ADMIN |
| `GET /api/v1/catalog/hangul` | list Hangul Catalog | PUBLIC |
| `GET /api/v1/catalog/hangul/{code}/strokes` | get Hangul Stroke Template | PUBLIC |

### Writing (53)

| Phương thức và đường dẫn | Chức năng dự kiến | Quyền theo OpenAPI |
|---|---|---|
| `GET /api/v1/writing/expert/lessons` | list Expert Writing Lesson | EXPERT |
| `POST /api/v1/writing/expert/lessons` | create Writing Lesson | EXPERT |
| `GET /api/v1/writing/expert/lessons/{code}` | get Expert Writing Lesson | EXPERT |
| `PUT /api/v1/writing/expert/lessons/{code}` | update Writing Lesson | EXPERT |
| `DELETE /api/v1/writing/expert/lessons/{code}` | delete Writing Lesson Draft | EXPERT |
| `GET /api/v1/writing/expert/hangul` | list Expert Hangul Item | EXPERT |
| `POST /api/v1/writing/expert/hangul` | create Hangul Item | EXPERT |
| `GET /api/v1/writing/expert/hangul/{code}` | get Expert Hangul Item | EXPERT |
| `PUT /api/v1/writing/expert/hangul/{code}` | update Hangul Item | EXPERT |
| `DELETE /api/v1/writing/expert/hangul/{code}` | delete Hangul Item Draft | EXPERT |
| `GET /api/v1/writing/expert/vocabulary-decks` | list Expert Vocabulary Deck | EXPERT |
| `POST /api/v1/writing/expert/vocabulary-decks` | create Vocabulary Deck | EXPERT |
| `GET /api/v1/writing/expert/vocabulary-decks/{code}` | get Expert Vocabulary Deck | EXPERT |
| `PUT /api/v1/writing/expert/vocabulary-decks/{code}` | update Vocabulary Deck | EXPERT |
| `DELETE /api/v1/writing/expert/vocabulary-decks/{code}` | delete Vocabulary Deck Draft | EXPERT |
| `GET /api/v1/writing/expert/review-policies` | list Expert Review Policy | EXPERT |
| `POST /api/v1/writing/expert/review-policies` | create Review Policy | EXPERT |
| `GET /api/v1/writing/expert/review-policies/{code}` | get Expert Review Policy | EXPERT |
| `PUT /api/v1/writing/expert/review-policies/{code}` | update Review Policy | EXPERT |
| `DELETE /api/v1/writing/expert/review-policies/{code}` | delete Review Policy Draft | EXPERT |
| `PUT /api/v1/writing/expert/hangul/{code}/audio` | attach Writing Hangul Audio | EXPERT |
| `GET /api/v1/writing/expert/hangul/{code}/audio` | get Writing Hangul Audio | EXPERT |
| `PUT /api/v1/writing/expert/vocabulary-decks/{code}/words/{wordCode}/audio` | attach Writing Word Audio | EXPERT |
| `GET /api/v1/writing/expert/vocabulary-decks/{code}/words/{wordCode}/audio` | get Writing Word Audio | EXPERT |
| `POST /api/v1/writing/expert/lessons/{code}/versions/{versionId}/trial` | run Writing Trial | EXPERT |
| `GET /api/v1/writing/expert/lessons/{code}/versions/{versionId}/preview` | preview Writing | EXPERT |
| `PUT /api/v1/writing/expert/lessons/{code}/versions/{versionId}/review-request` | submit Writing For Review | EXPERT |
| `DELETE /api/v1/writing/expert/lessons/{code}/versions/{versionId}/review-request` | withdraw Writing Review | EXPERT |
| `GET /api/v1/writing/manager/review-requests` | list Writing Review Queue | MANAGER |
| `GET /api/v1/writing/manager/review-requests/{versionId}` | review Details Writing | MANAGER |
| `PUT /api/v1/writing/manager/review-requests/{versionId}/approval` | approve Writing Version | MANAGER |
| `PUT /api/v1/writing/manager/review-requests/{versionId}/changes-request` | return Writing For Changes | MANAGER |
| `PUT /api/v1/writing/manager/versions/{versionId}/hidden` | hide Writing Version | MANAGER |
| `GET /api/v1/writing/expert/versions/{versionId}/review-history` | get Expert Writing Review History | EXPERT |
| `GET /api/v1/writing/manager/versions/{versionId}/review-history` | get Manager Writing Review History | MANAGER |
| `GET /api/v1/writing/lessons` | list Writing Lessons | LEARNER |
| `GET /api/v1/writing/lessons/{code}` | get Writing Lesson | LEARNER |
| `GET /api/v1/writing/lessons/{code}/items/{itemCode}` | get Writing Lesson Item | LEARNER |
| `POST /api/v1/writing/lessons/{code}/attempts` | start Writing Attempt | LEARNER |
| `PUT /api/v1/writing/attempts/{attemptId}/items/{itemCode}/stroke` | submit Writing Stroke | LEARNER |
| `PUT /api/v1/writing/attempts/{attemptId}/recognition` | submit Writing Recognition | LEARNER |
| `PUT /api/v1/writing/attempts/{attemptId}/submission` | close Writing Attempt | LEARNER |
| `GET /api/v1/writing/attempts/{attemptId}/result` | get Writing Result | LEARNER |
| `GET /api/v1/writing/attempts` | list Writing History | LEARNER |
| `GET /api/v1/writing/review-items` | list Due Writing Items | LEARNER |
| `POST /api/v1/writing/review-sessions` | start Writing Review | LEARNER |
| `PUT /api/v1/writing/review-sessions/{attemptId}/submission` | finish Writing Review | LEARNER |
| `GET /api/v1/writing/me/goal` | get Writing Goal | LEARNER |
| `PUT /api/v1/writing/me/goal` | save Writing Goal | LEARNER |
| `GET /api/v1/writing/me/garden` | get Writing Garden | LEARNER |
| `GET /api/v1/writing/manager/reports` | list Writing Report | MANAGER |
| `GET /api/v1/writing/manager/reports/export` | export Writing Report | MANAGER |
| `GET /api/v1/writing/attempts/{attemptId}` | Resume a saved writing attempt | LEARNER |

### Reading (50)

| Phương thức và đường dẫn | Chức năng dự kiến | Quyền theo OpenAPI |
|---|---|---|
| `GET /api/v1/reading/expert/lessons` | list Expert Reading Lesson | EXPERT |
| `POST /api/v1/reading/expert/lessons` | create Reading Lesson | EXPERT |
| `GET /api/v1/reading/expert/lessons/{code}` | get Expert Reading Lesson | EXPERT |
| `PUT /api/v1/reading/expert/lessons/{code}` | update Reading Lesson | EXPERT |
| `DELETE /api/v1/reading/expert/lessons/{code}` | delete Reading Lesson Draft | EXPERT |
| `GET /api/v1/reading/expert/grammar-topics` | list Expert Grammar Topic | EXPERT |
| `POST /api/v1/reading/expert/grammar-topics` | create Grammar Topic | EXPERT |
| `GET /api/v1/reading/expert/grammar-topics/{code}` | get Expert Grammar Topic | EXPERT |
| `PUT /api/v1/reading/expert/grammar-topics/{code}` | update Grammar Topic | EXPERT |
| `DELETE /api/v1/reading/expert/grammar-topics/{code}` | delete Grammar Topic Draft | EXPERT |
| `GET /api/v1/reading/expert/exercises` | list Expert Reading Exercise | EXPERT |
| `POST /api/v1/reading/expert/exercises` | create Reading Exercise | EXPERT |
| `GET /api/v1/reading/expert/exercises/{code}` | get Expert Reading Exercise | EXPERT |
| `PUT /api/v1/reading/expert/exercises/{code}` | update Reading Exercise | EXPERT |
| `DELETE /api/v1/reading/expert/exercises/{code}` | delete Reading Exercise Draft | EXPERT |
| `PUT /api/v1/reading/expert/lessons/{code}/asset` | attach Reading Asset | EXPERT |
| `GET /api/v1/reading/expert/lessons/{code}/asset` | get Reading Asset | EXPERT |
| `PUT /api/v1/reading/expert/lessons/{code}/grammar-links` | save Reading Grammar Links | EXPERT |
| `GET /api/v1/reading/expert/lessons/{code}/grammar-links` | list Reading Grammar Links | EXPERT |
| `POST /api/v1/reading/expert/lessons/{code}/versions/{versionId}/trial` | run Reading Trial | EXPERT |
| `GET /api/v1/reading/expert/lessons/{code}/versions/{versionId}/preview` | preview Reading | EXPERT |
| `PUT /api/v1/reading/expert/lessons/{code}/versions/{versionId}/review-request` | submit Reading For Review | EXPERT |
| `DELETE /api/v1/reading/expert/lessons/{code}/versions/{versionId}/review-request` | withdraw Reading Review | EXPERT |
| `GET /api/v1/reading/manager/review-requests` | list Reading Review Queue | MANAGER |
| `GET /api/v1/reading/manager/review-requests/{versionId}` | review Details Reading | MANAGER |
| `PUT /api/v1/reading/manager/review-requests/{versionId}/approval` | approve Reading Version | MANAGER |
| `PUT /api/v1/reading/manager/review-requests/{versionId}/changes-request` | return Reading For Changes | MANAGER |
| `PUT /api/v1/reading/manager/versions/{versionId}/hidden` | hide Reading Version | MANAGER |
| `GET /api/v1/reading/expert/versions/{versionId}/review-history` | get Expert Reading Review History | EXPERT |
| `GET /api/v1/reading/manager/versions/{versionId}/review-history` | get Manager Reading Review History | MANAGER |
| `GET /api/v1/reading/lessons` | list Reading Lessons | LEARNER |
| `GET /api/v1/reading/lessons/{code}` | get Reading Lesson | LEARNER |
| `GET /api/v1/reading/lessons/{code}/annotations/{annotationCode}` | read Context Annotation | LEARNER |
| `GET /api/v1/reading/lessons/{code}/grammar/{topicCode}` | get Related Grammar | LEARNER |
| `POST /api/v1/reading/lessons/{code}/attempts` | start Reading Exercise | LEARNER |
| `PUT /api/v1/reading/attempts/{attemptId}/submission` | submit Reading Exercise | LEARNER |
| `GET /api/v1/reading/attempts/{attemptId}/result` | get Reading Exercise Result | LEARNER |
| `GET /api/v1/reading/lessons/{code}/notes` | list Reading Notes | LEARNER |
| `POST /api/v1/reading/lessons/{code}/notes` | create Reading Note | LEARNER |
| `GET /api/v1/reading/lessons/{code}/notes/{noteId}` | get Reading Note | LEARNER |
| `PUT /api/v1/reading/lessons/{code}/notes/{noteId}` | update Reading Note | LEARNER |
| `DELETE /api/v1/reading/lessons/{code}/notes/{noteId}` | delete Reading Note | LEARNER |
| `PUT /api/v1/reading/me/review-items/{code}` | schedule Grammar Review | LEARNER |
| `GET /api/v1/reading/me/review-items` | list Grammar Reviews | LEARNER |
| `POST /api/v1/reading/review-sessions` | start Grammar Review | LEARNER |
| `PUT /api/v1/reading/review-sessions/{attemptId}/submission` | finish Grammar Review | LEARNER |
| `GET /api/v1/reading/lessons/{code}/progress` | get Reading Progress | LEARNER |
| `GET /api/v1/reading/attempts` | list Reading History | LEARNER |
| `GET /api/v1/reading/manager/reports` | list Reading Report | MANAGER |
| `GET /api/v1/reading/manager/reports/export` | export Reading Report | MANAGER |

### Topik (48)

| Phương thức và đường dẫn | Chức năng dự kiến | Quyền theo OpenAPI |
|---|---|---|
| `GET /api/v1/topik/expert/questions` | list Expert Topik Question | EXPERT |
| `POST /api/v1/topik/expert/questions` | create Topik Question | EXPERT |
| `GET /api/v1/topik/expert/questions/{code}` | get Expert Topik Question | EXPERT |
| `PUT /api/v1/topik/expert/questions/{code}` | update Topik Question | EXPERT |
| `DELETE /api/v1/topik/expert/questions/{code}` | delete Topik Question Draft | EXPERT |
| `GET /api/v1/topik/expert/tests` | list Expert Topik Test | EXPERT |
| `POST /api/v1/topik/expert/tests` | create Topik Test | EXPERT |
| `GET /api/v1/topik/expert/tests/{code}` | get Expert Topik Test | EXPERT |
| `PUT /api/v1/topik/expert/tests/{code}` | update Topik Test | EXPERT |
| `DELETE /api/v1/topik/expert/tests/{code}` | delete Topik Test Draft | EXPERT |
| `GET /api/v1/topik/expert/practice-sets` | list Expert Topik Practice Set | EXPERT |
| `POST /api/v1/topik/expert/practice-sets` | create Topik Practice Set | EXPERT |
| `GET /api/v1/topik/expert/practice-sets/{code}` | get Expert Topik Practice Set | EXPERT |
| `PUT /api/v1/topik/expert/practice-sets/{code}` | update Topik Practice Set | EXPERT |
| `DELETE /api/v1/topik/expert/practice-sets/{code}` | delete Topik Practice Set Draft | EXPERT |
| `GET /api/v1/topik/expert/question-imports/template` | download Topik Import Template | EXPERT |
| `POST /api/v1/topik/expert/question-imports` | preview Topik Import | EXPERT |
| `PUT /api/v1/topik/expert/question-imports/{importId}/confirmation` | confirm Topik Import | EXPERT |
| `PUT /api/v1/topik/expert/questions/{code}/audio` | attach Topik Audio | EXPERT |
| `GET /api/v1/topik/expert/questions/{code}/audio` | preview Topik Audio | EXPERT |
| `POST /api/v1/topik/expert/tests/{code}/versions/{versionId}/trial` | run Topik Trial | EXPERT |
| `GET /api/v1/topik/expert/tests/{code}/versions/{versionId}/preview` | preview Topik | EXPERT |
| `PUT /api/v1/topik/expert/tests/{code}/versions/{versionId}/review-request` | submit Topik For Review | EXPERT |
| `DELETE /api/v1/topik/expert/tests/{code}/versions/{versionId}/review-request` | withdraw Topik Review | EXPERT |
| `GET /api/v1/topik/manager/review-requests` | list Topik Review Queue | MANAGER |
| `GET /api/v1/topik/manager/review-requests/{versionId}` | review Details Topik | MANAGER |
| `PUT /api/v1/topik/manager/review-requests/{versionId}/approval` | approve Topik Version | MANAGER |
| `PUT /api/v1/topik/manager/review-requests/{versionId}/changes-request` | return Topik For Changes | MANAGER |
| `PUT /api/v1/topik/manager/versions/{versionId}/hidden` | hide Topik Version | MANAGER |
| `GET /api/v1/topik/expert/versions/{versionId}/review-history` | get Expert Topik Review History | EXPERT |
| `GET /api/v1/topik/manager/versions/{versionId}/review-history` | get Manager Topik Review History | MANAGER |
| `GET /api/v1/topik/tests/{code}` | get Topik Test | LEARNER |
| `POST /api/v1/topik/tests/{code}/attempts` | start Topik Attempt | LEARNER |
| `GET /api/v1/topik/attempts/{attemptId}/sections/{sectionCode}` | get Topik Section | LEARNER |
| `PUT /api/v1/topik/attempts/{attemptId}/sections/{sectionCode}/answers` | save Topik Section Answers | LEARNER |
| `GET /api/v1/topik/attempts/{attemptId}/review` | review Topik Answers | LEARNER |
| `PUT /api/v1/topik/attempts/{attemptId}/flags` | save Topik Question Flags | LEARNER |
| `PUT /api/v1/topik/attempts/{attemptId}/submission` | submit Topik Attempt | LEARNER |
| `GET /api/v1/topik/attempts/{attemptId}/result` | get Topik Result | LEARNER |
| `GET /api/v1/topik/attempts/{attemptId}/explanations` | get Topik Explanations | LEARNER |
| `POST /api/v1/topik/practice-attempts` | start Topik Practice | LEARNER |
| `PUT /api/v1/topik/practice-attempts/{attemptId}/answers` | save Topik Practice Answers | LEARNER |
| `PUT /api/v1/topik/practice-attempts/{attemptId}/submission` | submit Topik Practice | LEARNER |
| `GET /api/v1/topik/practice-attempts/{attemptId}/result` | get Topik Practice Result | LEARNER |
| `GET /api/v1/topik/attempts` | list Topik History | LEARNER |
| `GET /api/v1/topik/attempt-comparisons` | compare Topik Attempts | LEARNER |
| `GET /api/v1/topik/manager/reports` | list Topik Report | MANAGER |
| `GET /api/v1/topik/manager/reports/export` | export Topik Report | MANAGER |

### Video (50)

| Phương thức và đường dẫn | Chức năng dự kiến | Quyền theo OpenAPI |
|---|---|---|
| `GET /api/v1/video/expert/lessons` | list Expert Video Lesson | EXPERT |
| `POST /api/v1/video/expert/lessons` | create Video Lesson | EXPERT |
| `GET /api/v1/video/expert/lessons/{code}` | get Expert Video Lesson | EXPERT |
| `PUT /api/v1/video/expert/lessons/{code}` | update Video Lesson | EXPERT |
| `DELETE /api/v1/video/expert/lessons/{code}` | delete Video Lesson Draft | EXPERT |
| `GET /api/v1/video/expert/subtitles` | list Expert Video Subtitle | EXPERT |
| `POST /api/v1/video/expert/subtitles` | create Video Subtitle | EXPERT |
| `GET /api/v1/video/expert/subtitles/{code}` | get Expert Video Subtitle | EXPERT |
| `PUT /api/v1/video/expert/subtitles/{code}` | update Video Subtitle | EXPERT |
| `DELETE /api/v1/video/expert/subtitles/{code}` | delete Video Subtitle Draft | EXPERT |
| `GET /api/v1/video/expert/guides` | list Expert Video Guide | EXPERT |
| `POST /api/v1/video/expert/guides` | create Video Guide | EXPERT |
| `GET /api/v1/video/expert/guides/{code}` | get Expert Video Guide | EXPERT |
| `PUT /api/v1/video/expert/guides/{code}` | update Video Guide | EXPERT |
| `DELETE /api/v1/video/expert/guides/{code}` | delete Video Guide Draft | EXPERT |
| `POST /api/v1/video/expert/lessons/{code}/subtitle-imports` | preview Subtitle Import | EXPERT |
| `PUT /api/v1/video/expert/lessons/{code}/subtitle-imports/{importId}/confirmation` | apply Subtitle Import | EXPERT |
| `PUT /api/v1/video/expert/subtitles/{code}/translation` | save Subtitle Translation | EXPERT |
| `GET /api/v1/video/expert/subtitles/{code}/translation` | get Subtitle Translation | EXPERT |
| `POST /api/v1/video/expert/lessons/{code}/versions/{versionId}/trial` | check Video Subtitle Sync | EXPERT |
| `GET /api/v1/video/expert/lessons/{code}/versions/{versionId}/preview` | preview Video | EXPERT |
| `PUT /api/v1/video/expert/lessons/{code}/versions/{versionId}/review-request` | submit Video For Review | EXPERT |
| `DELETE /api/v1/video/expert/lessons/{code}/versions/{versionId}/review-request` | withdraw Video Review | EXPERT |
| `GET /api/v1/video/manager/review-requests` | list Video Review Queue | MANAGER |
| `GET /api/v1/video/manager/review-requests/{versionId}` | review Details Video | MANAGER |
| `PUT /api/v1/video/manager/review-requests/{versionId}/approval` | approve Video Version | MANAGER |
| `PUT /api/v1/video/manager/review-requests/{versionId}/changes-request` | return Video For Changes | MANAGER |
| `PUT /api/v1/video/manager/versions/{versionId}/hidden` | hide Video Version | MANAGER |
| `GET /api/v1/video/expert/versions/{versionId}/review-history` | get Expert Video Review History | EXPERT |
| `GET /api/v1/video/manager/versions/{versionId}/review-history` | get Manager Video Review History | MANAGER |
| `GET /api/v1/video/lessons/{code}` | get Video Lesson | LEARNER |
| `POST /api/v1/video/lessons/{code}/sessions` | start Video Session | LEARNER |
| `GET /api/v1/video/sessions/{sessionId}/playback` | get Video Playback | LEARNER |
| `PUT /api/v1/video/sessions/{sessionId}/position` | save Video Position | LEARNER |
| `PUT /api/v1/video/sessions/{sessionId}/segments/{segmentCode}/listening` | record Video Listening | LEARNER |
| `POST /api/v1/video/sessions/{sessionId}/segments/{segmentCode}/recordings` | upload Shadowing Recording | LEARNER |
| `PUT /api/v1/video/sessions/{sessionId}/segments/{segmentCode}/shadowing` | save Shadowing Result | LEARNER |
| `GET /api/v1/video/sessions/{sessionId}/segments/{segmentCode}/dictation` | open Video Dictation | LEARNER |
| `PUT /api/v1/video/sessions/{sessionId}/segments/{segmentCode}/dictation` | submit Video Dictation | LEARNER |
| `PUT /api/v1/video/me/bookmarks/{segmentCode}` | bookmark Video Segment | LEARNER |
| `DELETE /api/v1/video/me/bookmarks/{segmentCode}` | remove Video Bookmark | LEARNER |
| `GET /api/v1/video/me/bookmarks` | list Video Bookmarks | LEARNER |
| `GET /api/v1/video/sessions/{sessionId}/segments/{segmentCode}/note` | get Video Note | LEARNER |
| `PUT /api/v1/video/sessions/{sessionId}/segments/{segmentCode}/note` | save Video Note | LEARNER |
| `GET /api/v1/video/sessions/{sessionId}` | get Video Session | LEARNER |
| `PUT /api/v1/video/sessions/{sessionId}/submission` | submit Video Session | LEARNER |
| `GET /api/v1/video/sessions` | list Video Progress | LEARNER |
| `GET /api/v1/video/sessions/{sessionId}/recordings` | list Past Video Recordings | LEARNER |
| `GET /api/v1/video/manager/reports` | list Video Report | MANAGER |
| `GET /api/v1/video/manager/reports/export` | export Video Report | MANAGER |
