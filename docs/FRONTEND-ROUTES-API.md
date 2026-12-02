# 梦伟栈前端 — 路由与接口地图（重建用）

> 来源：`server-backup-20261202/frontend-output-v23.tar.gz`（Nuxt 构建产物 `.output`，构建日期 2026-11-17）+ 线上站 https://www.mengweizhan.com/ 公开页面爬取 + `mengweizhan_new-20261202.sql` 对照。
> 只读分析，未改动线上任何东西。构建产物里不含源码，但 `.map` 文件暴露了原始文件结构（见 §1），等于拿到了页面清单和组件清单。

## 1. 技术栈与原始源码结构（从 source map 还原）

- **框架**：Nuxt 4.6.4 / Nitro 2.13.5 / Vue 3.5.45 / vue-router 5.5.0，preset `node-server`，入口 `node server/index.mjs`。
- **原始源码树**（`app/`，由 server chunk 的 `.map` 还原，文件本身已丢失，只能按此结构重建）：
  - `app/app.vue`、`app/error.vue`（404/500 页）
  - `app/pages/index.vue`、`info/[oid].vue`、`question/index.vue`、`question/[id].vue`、`question/new.vue`、`sort/index.vue`、`subject/index.vue`、`subject/[uid].vue`、`login/index.vue`
  - `app/pages/admin/index.vue`（后台发文落地页）、`admin/dashboard.vue`、`admin/articles/index.vue`、`admin/articles/[oid].vue`、`admin/comments.vue`、`admin/logs.vue`、`admin/pictures.vue`、`admin/questions.vue`、`admin/settings.vue`、`admin/sorts.vue`、`admin/subjects.vue`、`admin/tags.vue`、`admin/users.vue`、`admin/visits.vue`
  - `app/components/AdminShell.vue`、`BlogEditorForm.vue`、`LoginModal.vue`、`ChangePasswordModal.vue`
  - `app/composables/useApi.ts`、`useSiteSettings.ts`
  - `app/utils/covers.ts`、`subjectCovers.ts`、`site.ts`
  - `server/routes/sitemap.xml.ts`
- **运行时配置**（写死在 Nitro 构建产物里，重建时用环境变量代替）：
  - `public.apiBase = http://127.0.0.1:18080`（容器内后端地址；线上 Nginx 把 80/443 转给前端容器，前端 SSR 再经 Nitro 代理调后端）
  - `public.siteUrl = https://www.mengweizhan.com`
  - `public.useMock = false`（`NUXT_PUBLIC_USE_MOCK=true` 时走本地 mock 数据，仅本地验证用）

## 2. 架构总览：请求是怎么走的

```
浏览器 ──> Nginx (80/443) ──> Nuxt SSR (node .output/server/index.mjs)
   │                              │
   │  /api/** ──> Nitro 代理 ──> http://127.0.0.1:18080/api/**（后端 jar）
   │  /uploads/** ──> Nitro 代理 ──> {apiBase}/uploads/**（仅 GET 图片）
   │  /sitemap.xml ──> Nitro 直出（调 GET /api/blogs?status=1&page=1&size=100）
   └─ 其余路由由 Nuxt SSR 渲染
```

- **Nitro 代理**（`server/routes/api/[...path].ts`）：原样转发 method/query/body；透传 `authorization`、`content-type`、`user-agent`、`x-client-id`；把真实客户端 IP 写进 `x-forwarded-for`（仅信任 127.0.0.1/::1/172.17-18.x 的 XFF）；后端不可用时返回 502 + `{error: "后端服务不可用", detail: "无法连接到后端 … 请确认后端已启动（GET /api/health）"}`，页面降级展示。
- **鉴权**：登录后 token 存 `localStorage.mwz_token`，每次请求带 `Authorization: Bearer <token>`；另有一个匿名客户端 ID `localStorage.mwz_client_id`（16 字节随机 hex），每次请求带 `x-client-id`。未登录也能看公开页；发表评论/提问、进后台会弹登录框。
- **数据包络**：列表接口返回 `data.records` 或 `data.items`（前端解包 helper 兼容 `records` / `list` / 数组三种形态），分页字段为 `total`。详情接口返回 `data` 对象本身。
- **字段命名**：后端返回 camelCase（`blogTitle`、`blogSummary`、`blogContent`、`blogSortUid`、`tagUid`、`clickCount`、`createTime`），与 SQL 里的 snake_case（`title`、`summary`、`content`、`blog_sort_uid`、`click_count`）一一对应，见 §5。
- **SEO**：`robots.txt` 允许全部、屏蔽 `/admin`、`/login`，sitemap 固定页 `/`、`/subject`、`/sort`、`/question` + 全部已发布文章 `/info/{oid}`（取最近 100 篇）。

## 3. 路由表

### 3.1 公开路由

| 路由 | 对应源码页 | 说明 |
|---|---|---|
| `/` | `pages/index.vue` | 首页：发现（文章列表）+ 右侧边栏 |
| `/info/:oid` | `pages/info/[oid].vue` | 文章详情，oid 为数字 |
| `/sort` | `pages/sort/index.vue` | 分类与归档页（分类/标签浏览 + 按月归档） |
| `/subject` | `pages/subject/index.vue` | 专栏列表 |
| `/subject/:uid` | `pages/subject/[uid].vue` | 专栏详情（按顺序列文章） |
| `/question` | `pages/question/index.vue` | 问答列表 |
| `/question/:id` | `pages/question/[id].vue` | 问答详情 |
| `/question/new` | `pages/question/new.vue` | 发起问答（需登录） |
| `/login` | `pages/login/index.vue` | 仅做“正在打开登录”，实际登录用全局 `LoginModal` 弹窗 |
| `/sitemap.xml` | `server/routes/sitemap.xml.ts` | Nitro 直出 |
| `/robots.txt`、`/favicon.ico`、`/avatar.png`、`/logo.png` | 静态 | `public/` |

### 3.2 后台路由（`/admin`，`AdminShell` 壳，需登录）

| 路由 | 页面 | 说明 |
|---|---|---|
| `/admin` | `admin/index.vue` | 后台发文落地页，内嵌 `BlogEditorForm`（新建文章） |
| `/admin/dashboard` | `admin/dashboard.vue` | 仪表盘 |
| `/admin/articles` | `admin/articles/index.vue` | 文章管理（列表/搜索/上下架/删除） |
| `/admin/articles/:oid` | `admin/articles/[oid].vue` | 编辑文章（同款编辑器，加载已有内容） |
| `/admin/sorts` | `admin/sorts.vue` | 分类管理 |
| `/admin/tags` | `admin/tags.vue` | 标签管理 |
| `/admin/subjects` | `admin/subjects.vue` | 专栏管理（含专栏内文章增删） |
| `/admin/comments` | `admin/comments.vue` | 评论管理 |
| `/admin/questions` | `admin/questions.vue` | 问答管理 |
| `/admin/pictures` | `admin/pictures.vue` | 图片管理 + 图片分类 |
| `/admin/users` | `admin/users.vue` | 用户管理（可生成临时密码、重置密码） |
| `/admin/settings` | `admin/settings.vue` | 系统配置（站名/标语/关于我/备案号/友链） |
| `/admin/logs` | `admin/logs.vue` | 操作日志（只读） |
| `/admin/visits` | `admin/visits.vue` | 访问记录 |

**没有独立路由的页面**：没有 `/tag/:uid` 专栏页（标签是在首页上过滤），没有 `/sort/:uid`（分类页就是 `/sort` 的归档页）；没有 `/about`（关于我只在后台设置里填，首页不单独成页）。

## 4. 页面 → 接口 → 字段

### 4.1 首页 `/`（`DMF0-Tjo.js`）

布局：顶部导航 + 文章列表（左）+ 侧边栏（右）；列表每页 **15 篇**。

| 调用 | 用途 |
|---|---|
| `GET blogs?status=1&page={p}&size=15&sortUid?=&tagUid?=` | 文章列表；顶部筛选项：全部 + 分类 chips（美美、PCB、面试学习、电子技术、小说、踩坑日记、学习笔记、AI、后端开发……即 `blog_sorts` 全量） |
| `GET sorts` | 分类 chips |
| `GET tags` | 侧边栏“热门标签” |
| `GET subjects` | 侧边栏“热门专栏”（客户端按文章数倒序取前 5） |
| `GET questions?page=1&size=5` | 侧边栏“热门问答”（取前 5） |
| `GET blogs?status=1&page=1&size=100` | “点击排行”数据源 + **首页搜索**的数据源 |

- **首页搜索是客户端过滤**：搜索框输入后，在上面拉到的 100 篇里按标题/摘要包含匹配，不调后端搜索接口。超过 100 篇的旧文章搜不到——重建时建议改成后端搜索（后端已有 `search` 接口，见 §5）。
- 列表卡片字段：封面图、日期（`createTime`，显示为 `2026/12/2`）、标题（`blogTitle`）、阅读数（`clickCount`）、评论数（`commentCount`）、标签（`tagUid` → 标签名）。
- 封面解析：`app/utils/covers.ts`，见 §7。
- 侧边栏还有：站长卡（头像 `/avatar.png`、昵称“伟伟爱编程”、简介）、每日签到（“今日已签到 / 今日签到”，连续天数）、作者排行、友情链接（`blog_links`，仅展示状态为上线且已通过的）。
- 站点配置来自 `GET settings`（`useSiteSettings`）：站名“梦伟栈”、标语“共同学习 · 乐于分享 · 拥抱开源”、简介“专注技术分享：Java 后端、MySQL、Redis 面试系列，AI 编程工具与建站手记。”、作者“伟伟”、备案号“豫ICP备2023004300号-1”。

### 4.2 文章详情 `/info/:oid`（`D1CX5Hyd.js`）

| 调用 | 用途 |
|---|---|
| `GET blogs/{oid}` | 文章详情 |
| `GET comments?blogOid={oid}` | 评论列表 |
| `GET sorts` | 把 `blogSortUid` 解析成分类名 |
| `GET blogs?status=1&page=1&size=5&sortUid={blogSortUid}` | 相关文章（去掉自己，取前 4 篇） |
| `POST comments {blog_oid, content}` | 发表评论（需登录，未登录弹登录框） |

- **排版结构**（线上 `/info/261` 实测）：顶部 3px 阅读进度条（随滚动变长）；标题 + 作者/日期/阅读数；正文为后端存的 HTML（`blogContent`，直接渲染）；**每节开头有加粗一句话结论**（`结论是：……`，这是文章内容本身的写法，不是前端组件）；代码块、表格原样渲染；文末“本文完” + 速查清单（内容里的 `☐` 清单）；评论区在文末；右侧“本页目录”（从正文 h2/h3 自动提取，点击滚动，`scroll-margin-top: 84px`）。
- **阅读时长**：`max(1, round(正文纯文本长度 / 400))` 分钟。
- 评论字段：`content`、`userUid`（匿名显示“匿名”）、`createTime`；评论按时间排序；`open_comment` 控制是否允许评论。
- 后端不可用时显示“这篇文章暂时加载不出来”+ 原因；文章不存在显示“没有找到这篇文章”。

### 4.3 分类与归档 `/sort`（`mdBQaW-O.js`）

| 调用 | 用途 |
|---|---|
| `GET sorts` | 分类列表（每个分类 + 篇数） |
| `GET tags` | 标签列表（每个标签 + 篇数） |
| `GET blogs?status=1&page=1&size=100` | 归档数据源，**客户端按 `createTime` 的年月分组**展示 |

- 线上实测：按月倒序分组（2026 年 12 月 3 篇、11 月 19 篇……一直到 2023 年 5 月），每组内按日期倒序。只取最近 100 篇，超过 100 篇的旧文章不会出现在归档里——重建时建议后端分页拉全量或做归档专用接口。

### 4.4 专栏 `/subject` 与 `/subject/:uid`

| 调用 | 用途 |
|---|---|
| `GET subjects` | 专栏列表（线上 8 个专栏、46 篇文章） |
| `GET subjects/{uid}` | 专栏详情，返回 `{subject, items}`（items 为专栏内文章，按 `sort` 顺序） |
| （专栏列表页）对每个专栏再调一次 `GET subjects/{uid}` | 只为取 `items.length` 当篇数——N+1 调用，重建时建议后端在列表里直接返回篇数 |

- 专栏卡片：封面、专栏名、简介、篇数、作者“伟伟”、进入专栏。封面解析见 §7（`subjectCovers.ts`：先用专栏封面 `file_uid`，没有则用深色底兜底）。
- 专栏详情：专栏介绍 + 文章按顺序排列（“按顺序读效果更好”），可点进文章。

### 4.5 问答 `/question`、`/question/:id`、`/question/new`

| 调用 | 用途 |
|---|---|
| `GET questions?page={p}&size=15` | 问答列表（线上 44 条，按时间倒序，带序号 01/02…） |
| `GET questions/{id}` | 问答详情（标题、内容、作者、时间） |
| `POST questions`（经 `admin/questions`，见下） | 发起问答（需登录；字段：标题、详情、补充背景；`BxL08dHX.js`） |

- 列表项：序号、标题、摘要、日期、“进入讨论 →”。
- **问答详情页的评论未在构建产物里确认**：详情 chunk（`CKhIbd7d.js`）只调了 `GET questions/{id}`，没看到调 `comments`。可能问答评论走文章评论同一套（`comments?questionOid=`），也可能详情页确实没有评论区——重建时以后端实际接口为准（见 §8）。

### 4.6 登录与创作入口

- **登录**：全局 `LoginModal` 弹窗（任意页可触发），`POST auth/login {userName, password}` → token 存 `localStorage.mwz_token`；旧版口令账号首次登录会提示重置密码（“该账号是旧版口令”“首次登录需要重置密码”）；`POST auth/change-password {旧密码, 新密码}`，改完旧登录态全部失效，需重新登录。
- **注册**：前端有“注册”入口但显示“暂未开放注册”。
- **创作菜单**（登录后顶部导航“创作”）：创作文章 → `/admin`；发起问答 → `/question/new`；发表评论 → 文章页评论框。
- **改密码**：登录后菜单“改密码”调 `POST auth/change-password`。

### 4.7 后台 `/admin/*`（只列接口，页面细节见 chunk 清单）

| 页面 | 主要接口 |
|---|---|
| 仪表盘 | `GET admin/stats`、`GET dashboard`（站点概况：文章总数、已发布/草稿、今日访问、最新文章/评论/问答） |
| 文章管理 | `GET admin/blogs?{page,size,status,keyword…}`（`search` 参与）、`PUT/DELETE admin/blogs/{oid}`、上下架 |
| 写文章/编辑 | 新建：`POST admin/blogs`；编辑：`GET admin/blogs/{oid}` + `PUT admin/blogs/{oid}`；封面上传 `POST /api/admin/upload`（multipart，返回图片地址） |
| 分类/标签/专栏 | `GET/POST/PUT/DELETE admin/sorts`、`admin/tags`、`admin/subjects`；专栏内文章：`GET admin/blogs/{uid}` 形式的查询 + 加入/移出 |
| 评论管理 | `GET admin/comments?…`、`DELETE admin/comments/{uid}`；公开侧 `GET comments` |
| 问答管理 | `GET admin/questions?…`、`GET/PUT/DELETE admin/questions/{uid}` |
| 图片管理 | `GET pictures`、`GET admin/picture-sorts`、`POST/DELETE admin/pictures/{uid}`、`POST /api/admin/upload`；图片分类增删改 |
| 用户管理 | `GET users`、`GET admin/users?…`、`POST admin/users/{uid}/status`、`POST admin/users/{uid}/reset-password`（生成一次性临时密码，只显示一次） |
| 系统配置 | `GET settings`、`GET/PUT admin/settings`；友链 `GET/POST/PUT/DELETE admin/links` |
| 操作日志 | `GET logs`、`GET admin/logs?page=&size=`（只读） |
| 访问记录 | `GET visits`、`GET admin/visits?…`、`GET admin/visit-stats`（今日访问/独立访客/热门页面） |

## 5. 后端接口总表（前端视角）

公开接口（无需登录即可读；写操作需 `Authorization: Bearer`）：

| 方法 | 路径 | 用途 | 关键查询参数 |
|---|---|---|---|
| GET | `blogs` | 文章列表 | `status=1`、`page`、`size`、`sortUid`、`tagUid`、`keyword`（后端搜索用，前端首页暂未用） |
| GET | `blogs/{oid}` | 文章详情 | — |
| GET | `sorts` | 分类列表 | — |
| GET | `tags` | 标签列表 | — |
| GET | `subjects` | 专栏列表 | — |
| GET | `subjects/{uid}` | 专栏详情 `{subject, items}` | — |
| GET | `questions` | 问答列表 | `page`、`size` |
| GET | `questions/{id}` | 问答详情 | — |
| GET | `comments` | 评论列表 | `blogOid`（文章评论）；问答评论参数待确认 |
| POST | `comments` | 发表评论 | body `{blog_oid, content}` |
| GET | `settings` | 站点配置 | — |
| GET | `pictures` | 图片列表 | — |
| POST | `auth/login` | 登录 | body `{userName, password}` |
| POST | `auth/change-password` | 改密码 | body 含旧密码/新密码 |
| GET | `dashboard` | 仪表盘公开数据 | — |
| GET | `visits` | 访问统计（读） | — |
| GET | `logs` | 操作日志（读） | — |
| GET | `search` | 后端搜索（管理端在用） | `keyword` 等 |

管理接口（均需登录，路径前缀 `admin/`）：`admin/blogs`、`admin/sorts`、`admin/tags`、`admin/subjects`、`admin/comments`、`admin/questions`、`admin/pictures`、`admin/picture-sorts`、`admin/users`、`admin/settings`、`admin/links`、`admin/logs`、`admin/visits`、`admin/visit-stats`、`admin/stats`、`admin/upload`（POST multipart 图片上传）。

**字段对照（SQL snake_case → 接口 camelCase）**：

| 表 | 主要字段 |
|---|---|
| `blogs` | `oid`、`uid`、`title→blogTitle`、`summary→blogSummary`、`content→blogContent`、`blog_sort_uid→blogSortUid`、`tag_uids→tagUid`、`click_count→clickCount`、`comment_count→commentCount`、`collect_count`、`file_uid`（封面）、`status`（1=已发布）、`is_publish`、`level`（置顶等级）、`sort`、`author`、`char_count`、`is_top`、`create_time→createTime`、`update_time` |
| `blog_sorts` | `uid`、`sort_name→sortName`、`content`（简介）、`status`、`sort`、`click_count`、`icon` |
| `tags` | `uid`、`content`（标签名）、`status`、`click_count`、`sort` |
| `blog_tags` | `blog_oid`、`tag_uid`（文章-标签关联表） |
| `subjects` | `uid`、`subject_name`、`summary`、`file_uid`（封面）、`click_count`、`status`、`sort`、`author`、`content`、`subject_sort_uid` |
| `subject_items` | `uid`、`subject_uid`、`blog_uid`、`blog_oid`、`status`、`sort`、`try_read` |
| `questions` | `uid`、`oid`、`title`、`summary`、`content`、`question_tag_uid`、`click_count`、`reply_count`、`status`、`question_status`、`sort`、`user_uid`、`create_time` |
| `comments` | `uid`、`user_uid`、`to_uid`、`content`、`source`（文章/问答/留言板）、`blog_uid`、`blog_oid`、`question_uid`、`question_oid`、`status`、`first_comment_uid` |
| `users`/`admins` | `uid`、`user_name`、`nick_name`、`email`、`mobile`、`avatar`、`status`、`source` |
| `web_config` | `site_name`、`summary`、`slogan`、`about_me`、`keyword`、`author`、`record_num`（备案号）、`email`、`github`、`gitee` |
| `blog_links` | `uid`、`title`、`summary`、`url`、`click_count`、`status`、`sort`、`link_status` |
| `pictures`/`picture_sorts` | `uid`、`pic_name`、`picture_sort_uid`、`url`、`url_source`、`file_uid` |
| `web_visits` | `uid`、`user_uid`、`ip`、`behavior`、`module_uid`、`os`、`browser`、`ip_source`、`biz_type`、`create_time` |
| `sys_logs` | 操作日志（只读展示） |
| `feedback`、`migration_meta` | 表存在，前端未见调用 |

## 6. 编辑器（`BlogEditorForm.vue`）

- **自研富文本编辑器，无第三方编辑器库**：基于 `contenteditable` + `document.execCommand`，工具条：加粗、斜体、二/三级标题、无序/有序列表、引用、代码块、链接、图片、清除格式、源码模式。
- 表单字段：文章标题、摘要（“一两句话介绍这篇文章”）、分类（可空，默认“不选分类”）、标签、封面（上传封面；未设置时用分类渐变占位图兜底；可移除/预览）。
- 封面上传：`POST /api/admin/upload`（multipart），失败提示“上传接口未返回图片地址/封面上传失败”。
- 提交：新建 `POST admin/blogs`、编辑 `PUT admin/blogs/{oid}`；可“存草稿”（`status` 非发布）或“发布文章”；提交后可“查看文章”跳到 `/info/{oid}`。
- **现状短板**（与用户要的升级对照）：没有速读卡、结论框、图解、交互清单等可视化块；没有 Mermaid/图表；没有代码复制按钮；正文是整块 HTML 字符串，无法按“块”渲染——这正是重建时要改成“结构化内容块”的原因。

## 7. 设计还原（目标：外观还原 85–90%）

### 7.1 设计变量（`entry.1pcjksgf.css` 的 `:root`）

```css
--sky-1:#0a1628; --sky-2:#0b1e33; --sky-3:#10294d;   /* 顶部深蓝夜空 */
--brand:#2563eb; --brand-2:#2f6bff;                  /* 主品牌蓝 */
--teal:#14b8a6;  --teal-2:#1abc9c;
--ink:#1a1a2e;   --ink-soft:#3c4457;                  /* 正文墨色 */
--muted:#8590a6; --faint:#a9b2c2;                     /* 次要文字 */
--line:#e8ecf3;  --surface:#fff;                      /* 分隔线/卡片 */
--tag-bg:#eef2ff; --tag-ink:#2563eb;                  /* 标签 */
--danger:#cf222e; --radius:12px;
--maxw:1400px;   --narrow:820px;                     /* 页面最大宽 / 窄栏 */
--serif:"Songti SC","STSong","Noto Serif SC",Georgia,"Times New Roman",serif;
--sheet-pad:28px;
--shadow:0 1px 2px #1018280d, 0 4px 14px #1018280d;
--shadow-lg:0 10px 30px #1018281f;
```

- 字体：正文 `-apple-system,BlinkMacSystemFont,Segoe UI,PingFang SC,Hiragino Sans GB,Microsoft YaHei,Noto Sans SC,sans-serif`；代码 `ui-monospace,SFMono-Regular,Menlo,Consolas,monospace`；标题/引用用衬线 `--serif`。
- 顶部是深蓝夜空头（`#0a1628 → #10294d` 渐变）+ 星空背景（可开关，“星空开/星空关”，有关闭时 `body.sky-off` 背景变 `#eef1f6`）；页脚有备案号“豫ICP备2023004300号-1”。
- 整体是浅色内容区（`#f8fafc` / `#eef1f6` 背景）+ 白色卡片、圆角 12px、轻阴影；无深色模式（CSS 里无 `prefers-color-scheme` / `.dark`）。

### 7.2 布局宽度

- 全站内容最大宽 `--maxw: 1400px`；文章页 `.article-page{max-width:1060px}`；窄栏 `--narrow: 820px`；侧边栏卡片宽 260–320px。
- 首页为左右两栏（列表 + 侧边栏）；文章页为正文 + 右侧目录（目录在 1060px 宽度内或吸顶）。

### 7.3 文章页排版（`.article-body`，直接决定“通篇大白字”问题的现状）

- 正文 `font-size:16.5px; line-height:1.9`（移动端降为 16px）；段落 `margin-bottom:18px`。
- `h2`：衬线字体、24px、`border-bottom:1px solid var(--line)`、`margin:46px 0 16px`、`padding-bottom:10px`；`h3`：18px、`margin:30px 0 10px`；h2/h3 均有 `scroll-margin-top:84px`（锚点跳转不被顶栏遮住）。
- 链接：品牌蓝 + 下划线 `underline #2563eb59`，hover 加深。
- 代码：行内 `code` 为米色底 `#f3f0e9`、圆角 4px、`padding:2px 6px`、14px；代码块 `pre` 为深蓝底 `#12283e`、浅色字 `#e2e8f0`、圆角 8px、`padding:18px`（移动端 14px）、字号 13.5px、行高 1.65、可横向滚动。**无复制按钮**（重建时要加）。
- 表格：无竖线，只有底边线；表头底边 2px 墨色加粗；`display:block; overflow-x:auto`（小屏可横滑）。
- 引用 `blockquote`：衬线字体、17px、行高 1.8、左 2px 边线 `#d8dee8`、左内边距 18px、次要文字色。
- 图片：居中、圆角 8px、1px 边线、上下 margin 22px；`figure` + `figcaption`（居中、13px、次要文字色）。
- 分隔线 `hr`：1px、上下 margin 36px。
- 顶部阅读进度条：3px 高品牌蓝、fixed 在页面顶端、随滚动变长。
- **速读结构是内容写法而非前端组件**：文章开头的“30 秒速读”引用块、每节开头的加粗“结论是：……”句、文末“速查清单 ☐”都已写进 `blogContent` 的 HTML 里。重建时要把它们升级为真正的结构化组件（速读卡、结论框、可勾选清单），而不是继续靠作者手写加粗。

### 7.4 封面解析（`app/utils/covers.ts`，重建时必须原样搬逻辑或替换）

- 硬编码映射表 `oid → 封面 URL`：老文章用 `https://picture.mengweizhan.com/blog/admin/…`（旧图床，已不可靠）；2024 年后的文章用站内 `/covers/{oid}.jpg`（`public/covers/`，含 `covers/subjects/*.jpg` 共 9 张专栏封面：mysql、redis、spring、distributed、sysdesign、java-basic、datastruct、database、yufengxing）。
- 映射表里没有的文章：用分类渐变占位图兜底；专栏封面缺失时用深色底兜底。
- 线上实测：文章列表封面实际走的是 `/uploads/2026/12/….jpg`（后端 `uploads` 目录经 Nitro `/uploads/**` 代理），即新文章的封面以 `blogs.file_uid` → 上传文件为准，旧文章才走硬编码表。重建时建议统一走 `file_uid`/uploads，硬编码表只作兜底。

## 8. 未能从构建产物里直接确认的点

1. **问答详情页有无评论区**：详情 chunk 只调了 `GET questions/{id}`，未见 `comments` 调用。可能评论走 `comments?questionOid=`，也可能没有评论区——以后端 jar 的接口为准（后端重建子任务在核对）。
2. **访问统计由谁写库**：前端未见 `POST visits` / `sendBeacon`，`web_visits` 大概率由后端拦截器在每次请求时写入。前端重建时不用实现写访问逻辑。
3. **首页“每日签到”的接口**：侧边栏有签到 UI（“今日已签到 / 连续 N 天”），但在客户端分块里没找到对应的签到接口调用（可能是 `dashboard`/`settings` 里顺带返回，或后端接口名不在本次提取的关键字里）。重建时先按“展示态”做，接口以后端核对为准。
4. **文章列表页大小之外的分页细节**：首页每页 15 篇、问答每页 15 篇已确认；后台各管理页的 page/size 由查询字符串透传，未逐一核对默认值。
5. **`/admin/articles` 的新建路由**：新建文章不在独立路由上，而是 `/admin` 页内嵌编辑器 `POST admin/blogs`；编辑走 `/admin/articles/:oid`。重建时保持这个结构即可。
6. **图片上传的返回格式**：只知道 `POST /api/admin/upload` 返回图片地址，字段名（`url`/`data.url` 等）需以后端 jar 为准。
7. **`/sort` 归档与首页搜索的 100 篇上限**：两个地方都先拉 `blogs?status=1&page=1&size=100` 再在客户端处理，超过 100 篇的旧文章在归档和搜索里都会丢——这是现有实现的已知短板，重建时应改掉（见 §9）。

## 9. 重建前端时最需要注意的 3 个点

1. **不要照搬“先拉 100 篇再在客户端算”的做法**。首页搜索、点击排行、`/sort` 归档现在都是拉 `size=100` 的全量再在浏览器里过滤/分组/排序，文章一多就丢数据、越跑越慢。重建时改成后端分页 + 后端搜索/归档接口（后端已有 `search` 接口可用），前端只负责展示。
2. **正文必须从“整块 HTML 字符串”改成“结构化内容块”**。现在 `blogContent` 是一整段 HTML，速读卡、结论框、清单、图解都只能靠作者手写加粗和引用块拼出来，编辑器也只能做 `contenteditable` 粗排版。重建时要定义内容块类型（速读卡 / 结论句 / 代码块（带复制） / 表格 / 清单（可勾选） / 图解），编辑器按块编辑、详情页按块渲染；老文章的 HTML 要做一次性迁移（按 h2 分节、抽每节首句结论、识别清单段落），否则新版式上不了线。
3. **封面与鉴权的两处“隐性约定”别丢**。封面有三套来源并存——新文章走 `/uploads/**`（`file_uid`）、老文章走 `covers.ts` 硬编码表、都没有时走分类渐变占位；鉴权是 `localStorage.mwz_token` 的 Bearer + `x-client-id`，且旧版口令账号首次登录要强制改密码。重建时这两处要原样保留行为（封面建议统一收敛到 `file_uid` + 兜底），否则老文章会大面积丢图、老账号登不上。
