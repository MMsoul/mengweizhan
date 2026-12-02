# 梦伟栈后端数据库结构（BACKEND-SCHEMA.md）

来源：`../server-backup-20261202/mengweizhan_new-20261202.sql`（2026-12-02 从 mysql-prod 导出）。
库名 `mengweizhan_new`，MySQL，utf8mb4。共 **18 张表 + 1 个视图**。
行数是导出时的数据量，仅供参考。

> 注意：SQL 文件里含历史数据（含旧密码哈希与日志 IP），不要把 SQL 文件本身推到公开仓库；
> 私有仓库也建议只放建表结构，或把敏感数据行去掉后再提交。

## 表总览

| 表 | 行数 | 用途 | 主键 |
|---|---|---|---|
| admins | 4 | 管理员账号（与 users 分开的表） | uid varchar(32) |
| blog_links | 20 | 友链 | uid varchar(32) |
| blog_sorts | 21 | 文章分类 | uid varchar(32) |
| blog_tags | 192 | 文章–标签关联（多对多中间表） | (blog_oid, tag_uid) |
| blogs | 157 | 文章（含草稿/历史；前台只显示已发布的 78 篇） | oid int 自增 |
| comments | 217 | 评论（文章/问答/留言板共用） | uid varchar(32) |
| feedback | 0 | 反馈 | uid varchar(32) |
| migration_meta | 3 | 迁移元数据（k/v） | k varchar(64) |
| picture_sorts | 12 | 图片分类 | uid varchar(32) |
| pictures | 324 | 图片记录（上传图片入库登记） | uid varchar(32) |
| questions | 53 | 问答 | uid varchar(32)，oid 唯一 |
| subject_items | 75 | 专题–文章关联 | uid varchar(32) |
| subjects | 35 | 专题/专栏 | uid varchar(32) |
| sys_logs | 1061 | 后台操作日志 | uid varchar(32) |
| tags | 80 | 标签 | uid varchar(32) |
| users | 15 | 前台用户 | uid varchar(32) |
| web_config | 0 | 网站配置（单行，id=1；注意：实际运行时 SettingsService 用 id=1 的行，不存在时新建） | id int |
| web_visits | 33269 | 访问统计 | uid varchar(32) |
| message_board（视图） | — | comments 中 source='MESSAGE_BOARD' 的子集 | — |

## 各表字段

### admins
uid（PK）、user_name（唯一）、nick_name、password_hash、password_algo、role_uid、email、mobile、avatar、status（tinyint，默认 0）、create_time、update_time。

### blog_links
uid（PK）、title、summary、url、click_count（默认 0）、status（默认 1）、sort（默认 0）、link_status（默认 1）、create_time、update_time。

### blog_sorts
uid（PK）、sort_name、content（text）、status（默认 0）、sort（默认 0）、click_count（默认 0）、icon、create_time、update_time。索引：idx_status(status)。

### blog_tags
blog_oid int unsigned、tag_uid varchar(32)。主键 (blog_oid, tag_uid)，索引 idx_tag_uid。

### blogs（核心表）
- oid int 自增（PK）、uid varchar(32) 唯一
- title、summary（text）、content（longtext，HTML 正文原样保留）、tag_uids（text，逗号分隔的 tag uid）
- click_count、collect_count、praise_count、tread_count、comment_count（int，默认 0）、char_count（int，默认 0，由内容去 HTML 标签后长度算出）
- file_uid（封面图，指向 pictures.uid）、status（tinyint，1=已发布，0=草稿）、is_publish（由 status 派生，不采信旧值）
- admin_uid、user_uid、author、articles_part、blog_sort_uid、level（默认 0）、sort（默认 0）、open_comment、type、outside_link、is_original
- audit_status（默认 0）、create_time、update_time
- 索引：uk_uid(uid)、idx_blog_sort_uid、idx_status、idx_create_time

**发布规则（见 BlogService.isPublished）：已发布 = status=1 且 is_publish=1。** 前台详情接口只返回已发布文章，未发布返回 404；每次前台访问详情 click_count+1（失败只记日志，不影响返回）。

### comments
uid（PK）、user_uid、to_uid、to_user_uid、content（text）、source（BLOG_INFO / QUESTION_INFO / MESSAGE_BOARD / ABOUT / USER_MOMENT）、blog_uid、blog_oid、question_uid、question_oid、status（默认 0）、first_comment_uid、audit_status（默认 0）、is_top（默认 0）、create_time、update_time。
索引：idx_blog_oid、idx_question_oid、idx_source、idx_create_time。

### feedback
uid（PK）、user_uid、title、content（text）、status（默认 0）、feedback_status（默认 0）、reply（text）、admin_uid、create_time、update_time。**注意：后端代码里没有任何接口读写 feedback 表（死表，可能是旧版残留）。**

### migration_meta
k（PK）、v（text）。迁移脚本的元数据。

### picture_sorts
uid（PK）、file_uid、name、status（默认 0）、parent_uid、sort（默认 0）、is_show（默认 0）、create_time、update_time。

### pictures
uid（PK）、file_uid、pic_name、picture_sort_uid、status（默认 0）、url（varchar 512）、url_source（t_file / disk-basename / unresolved）、create_time、update_time。
索引：idx_picture_sort_uid、idx_status。
**注意：pictures 表里的 url 与磁盘文件可能不一致**（url_source 标记来源；AdminPictureItem 里有 file_missing 字段做对账）。

### questions
uid（PK）、oid int 自增（唯一）、title、summary（text）、content（longtext）、question_tag_uid、click_count、collect_count、reply_count（默认 0）、file_uid、status（1=已发布，0=草稿）、is_publish（由 status 派生）、question_status（默认 0）、sort（默认 0）、open_comment、question_template_uid、question_source、admin_uid、user_uid、is_top（默认 0）、audit_status（默认 0）、create_time、update_time。索引：idx_status。

### subject_items
uid（PK）、subject_uid、blog_uid、blog_oid（NULL 表示原文章已删）、status（默认 0）、sort（默认 0）、try_read（默认 0）、is_publish（默认 0）、create_time、update_time。
索引：idx_subject_uid、idx_blog_oid。

### subjects
uid（PK）、subject_name、summary（text）、file_uid、click_count、collect_count（默认 0）、status（1=已发布，0=未发布）、is_publish（由 status 派生）、sort（默认 0）、author、content（longtext）、subject_sort_uid、is_selection（默认 0）、is_original、origin、create_time、update_time。索引：idx_status。
**注意：subjects.click_count 是计算值**——SubjectController 列表/详情时用 subject_items.sumClicksBySubjectUids 汇总所属文章的点击数覆盖，而不是表里存的值。

### sys_logs
uid（PK）、user_name、admin_uid、ip、url、type、class_path、method、params（longtext，请求参数 JSON，含历史敏感内容）、operation、status（默认 1）、create_time、update_time、ip_source、spend_time（默认 0）。
**注意：params 里存了历史请求体；迁移/备份时不要把 sys_logs 全量数据带到公开环境。**

### tags
uid（PK）、content、status（默认 0）、click_count（默认 0）、sort（默认 0）、create_time、update_time。索引：idx_status。

### users
uid（PK）、user_name、nick_name、password_hash、password_algo（bcrypt 或 md5-legacy）、email、mobile、avatar、status（默认 0）、source（WECHAT / MOGU / GITEE）、login_count（默认 0）、last_login_time、last_login_ip、summary、create_time、update_time。
索引：idx_user_name、idx_email、idx_mobile、idx_status。
**注意：password_algo=md5-legacy 的旧账号无法直接登录**（AuthService 只认 bcrypt 的 `$2a$/$2b$/$2y$` 前缀），会返回 PASSWORD_RESET_REQUIRED，需要管理员重置密码。

### web_config
id int（PK）、site_name、summary、slogan、about_me（text）、keyword、author、record_num、email、github、gitee、update_time。导出时 0 行——SettingsService.getOrCreateConfig() 在没有行时新建一行（id=1）。

### web_visits
uid（PK）、user_uid、ip、behavior、module_uid、other_data、status（默认 1）、create_time（NOT NULL）、update_time、os、browser、ip_source、biz_type（varchar 3）。索引：idx_create_time。

### message_board（视图）
`SELECT * FROM comments WHERE source = 'MESSAGE_BOARD'` 的投影视图（全部 comments 字段）。

## 表间关系（无数据库外键，全靠应用层维护）

- blogs.blog_sort_uid → blog_sorts.uid；blogs.file_uid → pictures.uid；blogs.tag_uids → tags.uid（逗号分隔）
- blog_tags.blog_oid → blogs.oid；blog_tags.tag_uid → tags.uid
- comments.blog_oid → blogs.oid；comments.question_oid → questions.oid
- subject_items.subject_uid → subjects.uid；subject_items.blog_uid/blog_oid → blogs
- pictures.picture_sort_uid → picture_sorts.uid
- questions 与 comments、subjects 与 subject_items 同理
- 删除文章时应用层级联：删 comments（按 blog_oid）、删 subject_items（按 blog_uid），再删文章本身（BlogService.deleteBlog）

## 重建注意事项

1. JPA `ddl-auto=none`：应用启动不改表结构，表必须由 SQL 脚本先建好；本地 H2 冒烟时可用 `DDL_AUTO=create-drop` 覆盖。
2. `status` 与 `is_publish` 双字段：写文章/改状态时两个字段要一起写（saveBlog 与 setBlogStatus 里都是 status 与 is_publish 同步赋值）。
3. blogs.content 是 HTML（非 Markdown），重建前端渲染时按 HTML 原样输出，不要当 Markdown 解析。
4. 不要把含数据的完整 SQL 推到仓库；建表结构可以从 SQL 文件里只抽 CREATE TABLE 部分提交。
