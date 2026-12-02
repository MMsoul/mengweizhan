# 梦伟栈后端 API 清单（BACKEND-API.md）

来源：`src/com/mengweizhan/blog/controller/*.java`（由 blog-1.0.0.jar 反编译，CFR 0.152，
已整理并通过 javac 全量编译验证）+ 前端 Nitro 代理推断。
后端基地址：`http://127.0.0.1:18080`（默认端口，可用 `PORT` 环境变量覆盖）。
前端不直连后端：Nuxt 通过 Nitro `/api/*` 代理转发到 `runtimeConfig.public.apiBase`。

通用约定：
- 成功返回 JSON（无统一 code 包装；错误由 GlobalExceptionHandler 返回 `{code, message}`，
  AuthException 返回 401/403；ResponseStatusException 按其状态码；上传超限 10MB 返回 413）。
- 分页：`page` 默认 1，`size` 默认 15（钳制 1~100）；返回 `PageResponse{items, total, page, size}`。
- 管理接口：请求头 `Authorization: Bearer <token>`；未登录/过期返回 401。
  拦截器：`AdminAuthInterceptor`（校验 token，设置 request 属性 adminUid / adminUsername）
  + `AdminAuditInterceptor`（只审计非 GET 的管理请求，写 sys_logs）。
- CORS：`/api/**` 默认允许所有源（`CORS_ORIGINS` 环境变量可改）；`/uploads/**` 静态映射到
  `app.upload-dir`（默认 `./uploads`）。

## 一、公开接口（无需登录）

### 文章
| 方法 | 路径 | 入参 | 出参 / 备注 |
|---|---|---|---|
| GET | `/api/blogs` | `sortUid?` 分类 uid、`tagUid?` 标签 uid、`page=1`、`size=15`、`status=1` | `PageResponse<BlogListItem>`；按 sort ASC, create_time DESC 排序 |
| GET | `/api/blogs/{oid}` | oid（数字） | `BlogDetail`；仅已发布（status=1 且 is_publish=1），否则 404；访问一次 click_count+1（失败不影响返回） |

### 分类 / 标签
| 方法 | 路径 | 入参 | 出参 / 备注 |
|---|---|---|---|
| GET | `/api/sorts` | — | `List<BlogSort>`（status=1，按 sort 升序）；Redis 缓存 10 分钟，key=`sorts`，失败回落数据库 |
| GET | `/api/tags` | — | `List<Tag>`（status=1，按 sort 升序）；Redis 缓存 10 分钟，key=`tags` |

### 专题
| 方法 | 路径 | 入参 | 出参 / 备注 |
|---|---|---|---|
| GET | `/api/subjects` | — | `List<Subject>`（status=1，按 sort 升序）；click_count 是所属文章点击数之和（实时汇总，非表字段） |
| GET | `/api/subjects/{uid}` | uid | `SubjectDetail{subject, items: List<SubjectBlogItem>}`；items 只含已发布文章，含封面 cover_url；不存在 404 |

### 问答 / 评论
| 方法 | 路径 | 入参 | 出参 / 备注 |
|---|---|---|---|
| GET | `/api/questions` | `page=1`、`size=15` | `PageResponse<Question>`（status=1，按 create_time 倒序） |
| GET | `/api/questions/{id}` | id：uid 或数字 oid | `Question`；不存在 404 |
| GET | `/api/comments` | `blogOid`（必填，数字） | `List<CommentView>`（公开评论） |
| POST | `/api/comments` | Header `Authorization`（必填）；Body `CommentRequest{blog_oid?, question_oid?, question_uid?, content}` | `CommentView`；未登录 401 |

### 设置 / 健康 / 访问统计
| 方法 | 路径 | 入参 | 出参 / 备注 |
|---|---|---|---|
| GET | `/api/settings` | — | `SettingsResponse{site_name, summary, slogan, about_me, keyword, author, record_num, email, github, gitee, links}` |
| GET | `/api/health` | — | `{status: ok/degraded, service: "mengweizhan-blog", db: up/down, time}`；db 为连接池取连接 isValid(2) 的结果 |
| POST | `/api/visit` | Body 可空 `VisitRequest{path}`（缺省 "/"） | 204；记录一条 web_visits（IP、UA 解析出的 os/browser、登录用户 uid 如带了有效 token）；失败不影响 |

## 二、认证接口

| 方法 | 路径 | 入参 | 出参 / 备注 |
|---|---|---|---|
| POST | `/api/auth/login` | Body `LoginRequest{username, password}` | `LoginResponse{token, tokenType: "Bearer", expiresIn: 86400, user: {uid, username, nick_name}}`；见下方登录规则 |
| POST | `/api/auth/change-password` | Header `Authorization`；Body `ChangePasswordRequest{old_password, new_password}`（新密码至少 6 位） | 204；改密后吊销该用户全部 token |

**登录规则（AuthService.login）：**
- 按 username 查 users 表（可多条，逐条尝试）；账号 status≠1 → ACCOUNT_DISABLED（403）；
  无密码或非 bcrypt 哈希（md5-legacy）→ PASSWORD_RESET_REQUIRED（401，需管理员重置）；
  bcrypt 不匹配 → BAD_CREDENTIALS（401）。
- 防爆破（LoginGuard）：key = SHA256(IP + "|" + 指纹)，指纹优先用 `X-Client-Id` 请求头
  （`[A-Za-z0-9_-]{1,128}`），否则为 UA + Accept-Language 的 SHA256；同一 key 失败满 5 次锁 30 分钟
  （Redis key `mwz:login:fail:<keyHash>`；Redis 不可用时放行并记日志）。
- token：64 位十六进制随机串（两个去横杠的 UUID 拼接），非 JWT；默认有效期 86400 秒
  （`TOKEN_TTL_SECONDS`）；存 Redis `mwz:token:<token>`（JSON：uid、username、expiresAt），
  Redis 不可用时回落内存存储（InMemoryTokenStore，`app.token-store` 配置切换，默认 redis）。

## 三、管理接口（`/api/admin/**`，全部需要 Bearer token）

### 文章管理
| 方法 | 路径 | 入参 | 出参 / 备注 |
|---|---|---|---|
| GET | `/api/admin/blogs` | `status?`、`keyword?`（标题模糊）、`page=1`、`size=15` | `PageResponse<AdminBlogItem>`（含 tag_names、sort_name、cover_url） |
| GET | `/api/admin/blogs/{oid}` | oid | `BlogDetail`（草稿也可看） |
| POST | `/api/admin/blogs` | Body `BlogRequest{title, summary, content, tag_uids, file_uid, status, blog_sort_uid, author, is_original, level, open_comment, type, outside_link}` | `BlogDetail`；新建时 uid 随机生成，默认 status=0、is_original=1、level=0、open_comment=1、type=0；char_count 由内容去 HTML 标签后长度算出 |
| PUT | `/api/admin/blogs/{oid}` | 同上（仅传非空字段，逐字段更新） | `BlogDetail` |
| PATCH | `/api/admin/blogs/{oid}/status` | Body `StatusRequest{status}`（只能 0/1） | `BlogDetail`；status 与 is_publish 同步写 |
| DELETE | `/api/admin/blogs/{oid}` | — | 204；级联删该文章的 comments 与 subject_items |

### 分类 / 标签 / 专题管理
| 方法 | 路径 | 入参 | 出参 / 备注 |
|---|---|---|---|
| POST | `/api/admin/sorts` | Body `SortRequest{sort_name, content, status, sort}` | `BlogSort` |
| PUT | `/api/admin/sorts/{uid}` | 同上 | `BlogSort` |
| DELETE | `/api/admin/sorts/{uid}` | — | 204 |
| POST | `/api/admin/tags` | Body `TagRequest{content, status, sort}` | `Tag` |
| PUT | `/api/admin/tags/{uid}` | 同上 | `Tag` |
| DELETE | `/api/admin/tags/{uid}` | — | 204；被文章使用时拒绝删除（countTagUsage>0 时报错，见 AdminService） |
| POST | `/api/admin/subjects` | Body `SubjectRequest{subject_name, summary, file_uid, status, sort, author, content}` | `Subject` |
| PUT | `/api/admin/subjects/{uid}` | 同上 | `Subject` |
| DELETE | `/api/admin/subjects/{uid}` | — | 204；级联删 subject_items |
| POST | `/api/admin/subjects/{uid}/items` | Body `SubjectItemRequest{blog_oid}` | `SubjectItem`；已存在时幂等返回已有项 |
| DELETE | `/api/admin/subjects/{uid}/items/{oid}` | oid=blog_oid | 204 |
| DELETE | `/api/admin/subjects/{uid}/items/by-uid/{itemUid}` | itemUid | 204 |

### 评论 / 问答管理
| 方法 | 路径 | 入参 | 出参 / 备注 |
|---|---|---|---|
| GET | `/api/admin/comments` | `blogOid?`、`questionId?`、`source?`、`page=1`、`size=15` | `PageResponse<AdminCommentItem>` |
| DELETE | `/api/admin/comments/{id}` | id=comment uid | 204 |
| GET | `/api/admin/questions` | `keyword?`、`page=1`、`size=15` | `PageResponse<AdminQuestionItem>`（含 reply_count） |
| GET | `/api/admin/questions/{id}` | id：uid 或数字 oid | `Question` |
| POST | `/api/admin/questions` | Body `QuestionRequest{title, content}`（title 必填） | `Question`（status=1 直接发布） |
| PUT | `/api/admin/questions/{id}` | Body `QuestionRequest` | `Question` |
| DELETE | `/api/admin/questions/{id}` | — | 204；级联删相关评论 |

### 图片管理
| 方法 | 路径 | 入参 | 出参 / 备注 |
|---|---|---|---|
| GET | `/api/admin/pictures` | `sortUid?`、`page=1`、`size=15` | `PageResponse<AdminPictureItem>`（含 file_missing 对账标志） |
| DELETE | `/api/admin/pictures/{uid}` | — | 204（只删记录，不删磁盘文件） |
| GET | `/api/admin/picture-sorts` | — | `List<PictureSort>`（按 sort 升序） |
| POST | `/api/admin/picture-sorts` | Body `PictureSortRequest{name, sort}` | `PictureSort` |
| PUT | `/api/admin/picture-sorts/{uid}` | 同上 | `PictureSort` |
| DELETE | `/api/admin/picture-sorts/{uid}` | — | 204 |

### 用户管理
| 方法 | 路径 | 入参 | 出参 / 备注 |
|---|---|---|---|
| GET | `/api/admin/users` | `keyword?`、`page=1`、`size=15` | `PageResponse<AdminUserItem>`（含 password_legacy 标志） |
| PATCH | `/api/admin/users/{uid}/status` | Body `StatusRequest{status}` | `AdminUserItem` |
| POST | `/api/admin/users/{uid}/reset-password` | — | `ResetPasswordResponse{temporary_password}`；生成 10 位随机临时密码（去歧义字符集），bcrypt 入库，吊销该用户全部 token |

### 上传
| 方法 | 路径 | 入参 | 出参 / 备注 |
|---|---|---|---|
| POST | `/api/admin/upload` | multipart `file`（必填；仅 jpg/jpeg/png/gif/webp/svg；单文件 ≤10MB） | `UploadResponse{url, fileName, size, uid}`；保存到 `<upload-dir>/yyyy/MM/<uuid>.<ext>`，url=`/uploads/yyyy/MM/<uuid>.<ext>`，同时在 pictures 表登记一条记录（入库失败只记警告，不影响返回）；默认分类由 AdminService.defaultPictureSortUid() 决定（无分类时自动建一个） |

### 设置 / 友链 / 统计 / 日志
| 方法 | 路径 | 入参 | 出参 / 备注 |
|---|---|---|---|
| GET | `/api/admin/settings` | — | `SettingsResponse`（同公开接口，含 links） |
| PUT | `/api/admin/settings` | Body `SettingsRequest{site_name, summary, slogan, about_me, keyword, author, record_num, email, github, gitee}` | `SettingsResponse` |
| GET | `/api/admin/links` | — | `List<BlogLink>`（link_status=1 且 status=1，按 sort 升序） |
| POST | `/api/admin/links` | Body `BlogLinkRequest{title, summary, url, sort, status, link_status}` | `BlogLink` |
| PUT | `/api/admin/links/{uid}` | 同上 | `BlogLink` |
| DELETE | `/api/admin/links/{uid}` | — | 204 |
| GET | `/api/admin/stats` | — | `AdminStats{blogs_total, blogs_published, blogs_draft, comments, questions, users, pictures, visits_today, recent_blogs, recent_comments, recent_questions}` |
| GET | `/api/admin/logs` | `page=1`、`size=15` | `PageResponse<SysLog>`（按 create_time 倒序） |
| GET | `/api/admin/visits` | `page=1`、`size=15`、`q?`（IP/行为模糊）、`range=all`（today/week/month/all）、`includeAdmin=false` | `PageResponse<VisitItem>` |
| GET | `/api/admin/visit-stats` | — | `VisitStats{visits_today, unique_ips_today, top_pages: [{path, title, count}]}`（top 5，近 7 天） |

## 四、接口总数

60 个：公开 15 个（文章 2、分类 1、标签 1、专题 2、问答 2、评论 2、设置 1、健康 1、访问统计 1、登录 1、改密 1）+ 管理 45 个（文章 6、分类 3、标签 3、专题 6、评论 2、问答 5、图片 6、用户 3、上传 1、设置 2、友链 4、统计 1、日志 1、访问列表 1、访问统计 1）。

## 五、重建后端时注意

1. **不要改接口路径与字段名**：前端（Nuxt 代理 + 页面）按这份清单调用；改名即断链。
2. **token 不是 JWT**：登录态存在 Redis（`mwz:token:*`），重建后 Redis 必须先跑起来，
   否则登录会 503；本地开发可用内存回落（`app.token-store`），但生产必须用 Redis，否则重启丢登录态。
3. **两个“发布”字段**：blogs/questions/subjects 都有 `status` 与 `is_publish`，写接口时必须同步。
4. **content 是 HTML**：不要对文章内容做 Markdown 解析或转义；char_count 的算法是去标签后取长度。
5. **上传只认图片后缀**：白名单 jpg/jpeg/png/gif/webp/svg；注意 SVG 是允许的（有 XSS 风险，重建时可考虑去掉 svg 或做清洗）。
6. **CORS 默认全开**（`*`）：生产建议用 `CORS_ORIGINS` 环境变量收紧到本站域名。
7. **审计日志写 sys_logs**：管理端非 GET 请求都会记一条，params 字段存请求体——重建时注意不要把密码等敏感字段记进去（现状：change-password 的请求体也会被审计，需核查）。
