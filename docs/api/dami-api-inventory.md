# Danh mục API đang triển khai

Có **94 thao tác API**, đối chiếu 92 controller và 2 endpoint Spring Security. Chi tiết request/response, quyền và mã lỗi xem [OpenAPI](openapi.json). Không liệt kê API dự kiến chưa có handler.

## Account Administration

| Method | Endpoint | Chức năng | Quyền |
| --- | --- | --- | --- |
| GET | /api/v1/admin/accounts | List Accounts | ADMIN |
| PUT | /api/v1/admin/accounts/{userId} | Update Managed Account | ADMIN |
| GET | /api/v1/learning-catalog/admin/manager-grants | Read configured manager grants | ADMIN |
| PUT | /api/v1/learning-catalog/admin/manager-grants | Replace catalog manager grants | ADMIN |

## Achievements

| Method | Endpoint | Chức năng | Quyền |
| --- | --- | --- | --- |
| GET | /api/v1/achievements/me/badges | Get My Achievement Badges | LEARNER |
| GET | /api/v1/achievements/me/journey | Get My Learning Journey | LEARNER |
| GET | /api/v1/achievements/me/summary | Get My Achievement Summary | LEARNER |

## Authentication

| Method | Endpoint | Chức năng | Quyền |
| --- | --- | --- | --- |
| POST | /api/v1/auth/google | Sign in or create a learner with a verified Google ID token | PUBLIC |
| GET | /api/v1/auth/google/challenge | Create a one-time Google sign-in nonce | PUBLIC |
| POST | /api/v1/auth/login | login | PUBLIC |
| GET | /api/v1/auth/providers | Read available sign-in providers | PUBLIC |
| POST | /api/v1/auth/register | Register Account | PUBLIC |
| DELETE | /api/v1/auth/session | logout | MEMBER |
| GET | /api/v1/auth/session | Read current authentication session and CSRF token | PUBLIC |
| POST | /api/v1/learning-catalog/login | Open a catalog session | PUBLIC |
| POST | /api/v1/learning-catalog/logout | Close the catalog session | PUBLIC |
| GET | /api/v1/learning-catalog/session | Read catalog session and CSRF token | PUBLIC |

## Blog

| Method | Endpoint | Chức năng | Quyền |
| --- | --- | --- | --- |
| GET | /api/v1/blog/articles | Browse published article summaries | PUBLIC |
| GET | /api/v1/blog/articles/{slug} | Read a full published article | PUBLIC |

## Books

| Method | Endpoint | Chức năng | Quyền |
| --- | --- | --- | --- |
| GET | /api/v1/resources/books | Search books by title, publisher or seller | PUBLIC |

## Collectibles

| Method | Endpoint | Chức năng | Quyền |
| --- | --- | --- | --- |
| GET | /api/v1/journal/me/postcards | Get My Postcards | LEARNER |
| GET | /api/v1/journal/me/stickers | Get My Stickers | LEARNER |

## Content Management

| Method | Endpoint | Chức năng | Quyền |
| --- | --- | --- | --- |
| GET | /api/v1/hangul/management | Read drafts and publications for assigned managers or admins | MANAGER_OR_ADMIN |
| PUT | /api/v1/hangul/management/{id} | Save, publish or archive a resource in an assigned module | MANAGER_OR_ADMIN |
| GET | /api/v1/learning-catalog/published/{kind} | List published resources without TOPIK answer keys | PUBLIC |
| GET | /api/v1/learning-catalog/staff/{kind} | Read drafts and publications for assigned managers or admins | MANAGER_OR_ADMIN |
| PUT | /api/v1/learning-catalog/staff/{kind}/{id} | Save, publish or archive a resource in an assigned module | MANAGER_OR_ADMIN |
| GET | /api/v1/management/catalogs | Get Managed Catalog Overview | MANAGER_OR_ADMIN |
| GET | /api/v1/management/catalogs/{kind} | List Managed Catalog Items | MANAGER_OR_ADMIN |
| POST | /api/v1/management/catalogs/{kind} | Create Managed Content Draft | MANAGER_OR_ADMIN |
| GET | /api/v1/management/catalogs/{kind}/{id} | Get Managed Content Detail | MANAGER_OR_ADMIN |
| PUT | /api/v1/management/catalogs/{kind}/{id}/draft | Revise Managed Content Draft | MANAGER_OR_ADMIN |
| POST | /api/v1/management/catalogs/{kind}/{id}/publication | Publish Managed Content Draft | MANAGER_OR_ADMIN |
| POST | /api/v1/management/catalogs/{kind}/{id}/unpublication | Unpublish Managed Content | MANAGER_OR_ADMIN |
| GET | /api/v1/topik/tests/management | Read drafts and publications for assigned managers or admins | MANAGER_OR_ADMIN |
| PUT | /api/v1/topik/tests/management/{id} | Save, publish or archive a resource in an assigned module | MANAGER_OR_ADMIN |
| GET | /api/v1/video/lessons/management | Read drafts and publications for assigned managers or admins | MANAGER_OR_ADMIN |
| PUT | /api/v1/video/lessons/management/{id} | Save, publish or archive a resource in an assigned module | MANAGER_OR_ADMIN |

## Grammar

| Method | Endpoint | Chức năng | Quyền |
| --- | --- | --- | --- |
| GET | /api/v1/reading/grammar-topics | List Public Grammar Topics | LEARNER |
| GET | /api/v1/reading/grammar-topics/{code} | Get Public Grammar Topic | LEARNER |
| GET | /api/v1/reading/me/grammar-summary | Get Grammar Summary | LEARNER |
| PUT | /api/v1/reading/me/grammar-topics/{code}/state | Set Grammar Learning State | LEARNER |

## Hangul Recognition

| Method | Endpoint | Chức năng | Quyền |
| --- | --- | --- | --- |
| GET | /api/v1/writing/recognition/config | Get Recognition Config | LEARNER |
| POST | /api/v1/writing/recognition/sessions | Start Recognition Session | LEARNER |
| GET | /api/v1/writing/recognition/sessions/{sessionId} | Get Recognition Session | LEARNER |
| GET | /api/v1/writing/recognition/sessions/{sessionId}/result | Get Recognition Outcome | LEARNER |
| PUT | /api/v1/writing/recognition/sessions/{sessionId}/submission | Submit Recognition Session | LEARNER |

## Hangul Writing

| Method | Endpoint | Chức năng | Quyền |
| --- | --- | --- | --- |
| GET | /api/v1/hangul | List published resources without TOPIK answer keys | PUBLIC |
| GET | /api/v1/hangul/characters | List Published Hangul Characters | SESSION |
| GET | /api/v1/hangul/characters/{id} | Get Published Hangul Character | SESSION |

## Health

| Method | Endpoint | Chức năng | Quyền |
| --- | --- | --- | --- |
| GET | /api/health | Get Health | PUBLIC |

## Learning Progress

| Method | Endpoint | Chức năng | Quyền |
| --- | --- | --- | --- |
| GET | /api/v1/progress/me/lessons | Get My Database Lesson Progress | LEARNER |
| GET | /api/v1/progress/me/summary | Get My Database Progress Summary | LEARNER |

## Learning Resources

| Method | Endpoint | Chức năng | Quyền |
| --- | --- | --- | --- |
| GET | /api/v1/resources/library | Search the published learning library | PUBLIC |

## Podcasts

| Method | Endpoint | Chức năng | Quyền |
| --- | --- | --- | --- |
| GET | /api/v1/resources/podcasts | Search episodes and return source links for playback or client-side copy | PUBLIC |

## Profile Management

| Method | Endpoint | Chức năng | Quyền |
| --- | --- | --- | --- |
| GET | /api/v1/me | Get My Profile | MEMBER |
| PATCH | /api/v1/me | Update My Profile | MEMBER |
| PUT | /api/v1/me/password | Change own password | SESSION |
| GET | /api/v1/me/preferences | Get Preferences | MEMBER |
| PUT | /api/v1/me/preferences | Save Preferences | MEMBER |

## Pronunciation

| Method | Endpoint | Chức năng | Quyền |
| --- | --- | --- | --- |
| GET | /api/v1/pronunciation/lessons/{code} | Get Pronunciation Lesson | LEARNER |
| POST | /api/v1/pronunciation/sessions | Start Pronunciation Session | LEARNER |
| GET | /api/v1/pronunciation/sessions/{sessionId} | Get Pronunciation Session | LEARNER |
| PUT | /api/v1/pronunciation/sessions/{sessionId}/submission | Complete Pronunciation Session | LEARNER |
| GET | /api/v1/pronunciation/sounds | List Pronunciation Sounds | LEARNER |
| GET | /api/v1/pronunciation/stages | List Pronunciation Stages | LEARNER |
| GET | /api/v1/pronunciation/stages/{code}/lessons | List Pronunciation Lessons | LEARNER |

## Reading Comprehension

| Method | Endpoint | Chức năng | Quyền |
| --- | --- | --- | --- |
| GET | /api/v1/reading/passages | List Published Reading Passages | SESSION |
| GET | /api/v1/reading/passages/{code} | Get Published Reading Passage | SESSION |
| POST | /api/v1/reading/passages/{code}/submission | Check Reading Answers | SESSION |

## Study Room

| Method | Endpoint | Chức năng | Quyền |
| --- | --- | --- | --- |
| GET | /api/v1/study-room/collections | Browse Study Collections | LEARNER |
| GET | /api/v1/study-room/collections/{code} | Get Study Collection | LEARNER |
| GET | /api/v1/study-room/collections/{code}/lessons | Get Study Collection Lessons | LEARNER |

## TOPIK

| Method | Endpoint | Chức năng | Quyền |
| --- | --- | --- | --- |
| POST | /api/v1/learning-catalog/published/topik/{id}/result | Grade practice against a published TOPIK revision | PUBLIC |
| POST | /api/v1/topik/sessions | Start Topik Session | SESSION |
| GET | /api/v1/topik/sessions/{id} | Get My Topik Session | SESSION |
| PUT | /api/v1/topik/sessions/{id}/answers | Save My Topik Answers | SESSION |
| GET | /api/v1/topik/sessions/{id}/result | Get My Topik Session Result | SESSION |
| PUT | /api/v1/topik/sessions/{id}/submission | Submit My Topik Session | SESSION |
| GET | /api/v1/topik/tests | List published resources without TOPIK answer keys | PUBLIC |
| GET | /api/v1/topik/tests/{code} | Get Published Topik Test | SESSION |
| POST | /api/v1/topik/tests/{id}/result | Grade practice against a published TOPIK revision | PUBLIC |

## Tutor Directory

| Method | Endpoint | Chức năng | Quyền |
| --- | --- | --- | --- |
| GET | /api/v1/tutors | Find public tutors by keyword, location and subject | PUBLIC |
| GET | /api/v1/tutors/{code} | Read a published tutor profile | PUBLIC |
| GET | /api/v1/tutors/{code}/class | Read class description and teaching format; no enrollment or payment | PUBLIC |
| GET | /api/v1/tutors/filters | Read locations and subjects from published tutor profiles | PUBLIC |

## Video Shadowing

| Method | Endpoint | Chức năng | Quyền |
| --- | --- | --- | --- |
| GET | /api/v1/video/lessons | List published resources without TOPIK answer keys | PUBLIC |
| GET | /api/v1/video/lessons/{code} | Get Published Shadowing Lesson | SESSION |
| GET | /api/v1/video/lessons/{code}/script | Download Shadowing Script | SESSION |

## Writing Journal

| Method | Endpoint | Chức năng | Quyền |
| --- | --- | --- | --- |
| GET | /api/v1/journal/me/entries | Search My Journal Entries | LEARNER |
| POST | /api/v1/journal/me/entries | Create My Journal Entry | LEARNER |
| DELETE | /api/v1/journal/me/entries/{entryId} | Delete My Journal Entry | LEARNER |
| GET | /api/v1/journal/me/entries/{entryId} | Get My Journal Entry | LEARNER |
| PUT | /api/v1/journal/me/entries/{entryId} | Update My Journal Entry | LEARNER |
