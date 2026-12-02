# 梦伟栈前端（重建）

Nuxt 4.7.1 / Vue 3.5.46 / Nitro（node-server 预设）。原源码随账号重置丢失，
本目录从生产构建产物 `frontend-output-v23.tar.gz`（2026-11-17，Nuxt 4.6.4）+ 线上站爬取对照重建，
路由、接口、设计 token 详见 `../docs/FRONTEND-ROUTES-API.md`。

> 版本说明：重建目标本是 Nuxt 4.6.4，但 4.6.4 自带的 rolldown 在构建服务端时
> 对 `unctx` 的 external 解析报错（`INVALID_EXTERNAL_ID`，Node 22/24 均复现，
> 与 nitropack 内嵌的 unctx 2.5.0 和顶层的 3.0.1 双份有关；单份后仍报错），
> 故升到同大版本的 4.7.1（另加 `overrides: unctx ^3.0.1` 去重），构建通过。
> 另：本机 npm 10.9.4 有 arborist `edgesOut`  bug，安装须用 npm@11
>（`npx -y npm@11 install`）；Node 建议用 22 LTS（Node 20 太旧，undici 8 起不来）。

## 怎么跑

```bash
cd frontend
cp .env.example .env   # 按需改 NUXT_PUBLIC_API_BASE（后端地址）
npm install
npm run dev            # 开发：http://localhost:3000
npm run build          # 构建
npm run preview        # 预览构建产物（node .output/server/index.mjs）
```

Node >= 20。生产部署与原站一致：`node .output/server/index.mjs`（容器 node:20），
前面 Nginx 转 80/443。

## 怎么配后端地址

- 环境变量 `NUXT_PUBLIC_API_BASE`，默认 `http://127.0.0.1:18080`（容器内后端 jar）。
- 浏览器端请求走同源 Nitro 代理 `/api/*`，SSR 端直连 `apiBase`；鉴权是
  `localStorage.mwz_token` 的 Bearer + `x-client-id` 随机 ID。
- 后端不可用时代理返回 502 + 友好提示，页面降级展示。

## 路由

公开：`/` 首页、`/info/:oid` 文章详情、`/sort` 分类归档、`/subject` 专栏列表、
`/subject/:uid` 专栏详情、`/question` 问答列表、`/question/:id` 问答详情、
`/question/new` 发起问答、`/login`（仅打开登录弹窗）。
后台（需登录，`AdminShell` 壳）：`/admin` 写文章、`/admin/dashboard`、
`/admin/articles`、`/admin/articles/:oid`、`/admin/sorts`、`/admin/tags`、
`/admin/subjects`、`/admin/comments`、`/admin/questions`、`/admin/pictures`、
`/admin/users`、`/admin/settings`、`/admin/logs`、`/admin/visits`。
没有 `/tag/:uid`、`/sort/:uid`、`/about` 独立路由（与原站一致）。

## 速读版式（本次重建的重点）

正文是结构化内容块（`app/utils/contentBlocks.ts`），不是整块 HTML 字符串：

- 开头 30 秒速读卡（4 条结论 + 速读/全文两种读法）
- 每节一句话结论框（深色底）
- 带复制按钮的代码块
- 文末可勾选速查清单（本地勾选态，不写库）
- 图解占位块（发布时替换为实际图片）

编辑器（`app/components/BlogEditorForm.vue`，自研 contenteditable）工具条可插入
上述速读块；保存时块序列化成带 `data-block` 属性的 HTML 存进 `blogs.content`，
详情页按块渲染。老文章没有 `data-block`，详情页走 `parseLegacyHtml` 迁移展示：
按 h2 分节、抽每节首句结论、识别开头的“30 秒速读”引用块和 ☐ 清单。

## 哪些页面还没完全还原

1. 问答详情页评论区：构建产物里未见 comments 调用，暂按无评论区实现；以后端接口为准。
2. 首页“每日签到”：侧边栏只做展示态，未找到对应接口。
3. 专栏列表篇数：原站为每个专栏单独调详情取篇数（N+1），重建版不再这样做；后端列表若返回篇数可直接展示。
4. `/sort` 归档与首页搜索：已改成后端分页 + 后端 `keyword` 搜索，不再先拉 100 篇客户端算。
5. 封面：新文章走 `file_uid` → `/uploads/**`；老文章硬编码表只留空壳兜底，
   `public/covers/` 旧封面图未进仓库（体积大），部署时从生产 `frontend-output` 的 public 拷。
6. 访问统计写库由后端拦截器完成，前端不实现。

## 设计

`:root` 变量见 `app/assets/css/main.css`：深蓝夜空 `#0a1628/#0b1e33/#10294d`、
品牌蓝 `#2563eb`、墨色 `#1a1a2e`、圆角 12px、最大宽 1400px、文章页 1060px、
正文 16.5px/行高 1.9、h2 衬线 24px、代码块深蓝底 `#12283e`。

## 样式与 SEO 回归修复（2026-12-02，提交 6ac7f2e0）

对照生产站逐项修复并在测试环境验证通过：

- 星空背景：body 深蓝渐变 fixed + 固定 `.sky` 层（星星 + 三处光晕），“星空开/关”
  切 `body.sky-off`（浅灰底 + 隐藏星空层 + 顶栏变白）。
- 首页 Hero：极光 + 星星 + 雨滴 canvas（`HeroBanner.vue`，减弱动效时不画）
  + 大标题 + 口号 + 统计 + 波浪 SVG；统计与侧栏站长卡共用一次 size=200 的聚合请求。
- 顶栏：毛玻璃 sticky + logo 图 + 口号 + emoji 胶囊导航（首页/专栏/分类/问答）
  + 头部搜索（跳 `/?keyword=`）+“登录 / 注册”+ 汉堡菜单 + 滚动变深。
- 页脚：深蓝底 + 页脚导航 + 备案前缀；首页三列竖排卡片（封面字母字形 cov-0..5）、
  “发现 / 共 N 篇”区头、作者排行侧栏；文章页衬线 h1 32px、字数显示、目录带节数（移动端）。
- SEO：首页标题恢复后缀、`html lang="zh-CN"`、全站 canonical（`app.vue` 按路由拼
  siteUrl）、文章页 `useSeoMeta`（正文前 150 字 description + OG，有封面补 og:image）、
  sitemap 分页拉全部已发布文章。验证见 `../test-report/STYLE-SEO-COMPARE.md` 第七节。

注意：作者排行/点击排行/Hero 统计后端没有聚合接口，用一次 size=200 的列表请求汇总；
站内现有 157 篇够用，超过 200 篇后需改后端聚合接口。
