# 梦伟栈「德芙级丝滑」全栈优化 — 京东云部署交接文档

> 日期：2026-12-12  
> 仓库：`MMsoul/mengweizhan`（分支：`main`）  
> 核心代码提交：`09355b8`（`perf: full-stack silky-smooth UX & backend query/cache overhaul`）  
> 目标服务器：HexHub 资产 **`京东云-博客`**（参考历史备份记录：`docs/BACKUP-20261202.md`，生产目录 `/root/mengweizhan-prod`，容器 `backend-prod` / `frontend-prod`）

---

## 一、已完成的代码改造与本地验证（无需重复改代码）

### 1. 后端改造（`backend/`）
- **消除列表/统计/专栏/评论查询读取 `@Lob content` 大字段**：
  - `BlogRepository` 新增 JPQL 轻字段投影查询（`findListByStatus*`、`findLightPublishedMeta`、`findLightByUidIn`、`isPublishedByOid`），配套 `BlogMetaRow` 与 `BlogListItem` 构造投影。
  - `SubjectController.detail` 消除 N+1 循环查询，改为单次 `findLightByUidIn` 批量轻字段查询。
  - `CommentService.listPublicComments` 改为 `isPublishedByOid`，不再拉取整篇正文。
- **新增 2 个轻量接口**（替代全站所有 `/api/blogs?size=200`）：
  - `GET /api/blogs/summary` → 返回总篇数、总阅读、分类文章数、热榜 Top6、作者排行、全部已发布 `oid` 列表（`SiteSummary`）。
  - `GET /api/blogs/{oid}/neighbors` → 返回相邻上一篇 / 下一篇的 `{ oid, title }`（`BlogNeighbors`）。
- **版本化 Redis 缓存 + 阅读数异步原子落库**：
  - `CacheService` 改用 Spring 注入的 `ObjectMapper`（支持 `LocalDateTime`），支持 `cache:v:{namespace}` 版本号 O(1) 失效与 Redis 离线 30s 熔断降级。
  - `BlogService` 接入列表/详情/汇总/上下篇缓存；`getBlog` 去掉同步 `@Transactional save`，改为单线程异步原子 `UPDATE blogs SET click_count = COALESCE(click_count, 0) + 1 WHERE oid = :oid`。
  - `SubjectController`、`SettingsService` 接入 Redis 缓存，所有后台写接口（`BlogService`、`AdminService`、`SettingsService`、`CommentService`）均已触发对应缓存失效。
- **传输与静态资源**：
  - `application.yml` 开启 `server.compression`（Gzip）。
  - `WebConfig` 为 `/uploads/**` 增加 1 年 `public, max-age=31536000, immutable` 缓存头。

### 2. 前端与 Nitro 改造（`frontend/`）
- **Nitro 代理修复**：
  - `server/routes/api/[...path].ts` 修复 `Object.entries(res.headers)` 导致响应头透传为空的 Bug（改为 `res.headers.forEach`）。
  - `server/routes/uploads/[...path].ts` 补齐 `Cache-Control: public, max-age=31536000, immutable` 与 `ETag` / `Last-Modified` 透传。
- **SWR 内存缓存 + Hover 悬停预取（`app/composables/useBlogStore.ts`）**：
  - 全站共享 `sorts / tags / subjects / summary`（SSR 自动水合），缓存文章列表、文章详情、上下篇、专栏详情并做并发去重。
  - 顶栏导航（`AppHeader.vue`）、文章卡片（`BlogCard.vue`）、分类芯片、翻页按钮、专栏卡片、归档与章节链接均接入 60ms 悬停预取。
- **页面非阻塞进场 & 消除布局跳动**：
  - `pages/info/[oid].vue` 消除原先 6 步串行 `await`，正文未命中缓存时立即显示骨架屏，评论/相关/上下篇全部并行异步加载；增加 `IntersectionObserver` 目录高亮与 GPU `scaleX` 阅读进度条。
  - `pages/index.vue` 改用 `/blogs/summary`，分类/标签/页码同步 URL query，切分类不再销毁 Hero 导致页面上跳 ~400px，翻页平滑滚到 `#feed-anchor`。
  - `pages/sort/index.vue`、`pages/subject/index.vue`、`pages/subject/[uid].vue`、`pages/about/index.vue` 全部接入缓存、骨架屏与悬停预取；无封面专栏增加诗意渐变标题兜底。
- **GPU 滚动优化 & 德芙微交互**：
  - `nuxt.config.ts` 开启 GPU 页面过渡（`pageTransition`）；`app.vue` 增加 `<NuxtLoadingIndicator />`。
  - `assets/css/main.css` 移除 20+ 张列表/侧栏卡片和分类芯片上的重度 `backdrop-filter: blur(16px)`（仅保留顶栏、弹窗和画卷浮签），改用高质感微透宣纸底色 + 顶部内高光边；固定背景加 `contain: strict` 独立 GPU 层；列表卡片加 `content-visibility: auto`；按钮/芯片/卡片统一阻尼曲线与 `:active` 按压微缩手感。
  - `ArticleBlocks.vue` 文章配图增加 `loading="lazy" decoding="async"` 与占位防抖淡入。

### 3. 已通过的构建与测试
- 后端：`mvn test` — `SiteFixVerificationTest` **7/7 通过**（含新增的 `/api/blogs/summary`、`/api/blogs/{oid}/neighbors`、`/api/subjects/{uid}` 用例）。
- 前端：`npm ci && npm run build` — **0 报错构建成功**（Client gzip 159.45 kB）。

---

## 二、本地新会话待办（通过 HexHub MCP 操作「京东云-博客」）

请新会话的 Agent 按以下顺序执行，每一步先确认现场实际情况再改：

### Step 1：摸底服务器实际运行状态（只读）
通过 HexHub MCP 连接 **`京东云-博客`**，检查：
1. 容器状态与挂载卷：
   ```bash
   docker ps --format "table {{.Names}}\t{{.Image}}\t{{.Status}}\t{{.Ports}}"
   docker inspect backend-prod --format '{{json .Mounts}}'
   docker inspect frontend-prod --format '{{json .Mounts}}'
   ```
2. 确认 Redis 容器/服务是否正常在跑（`REDIS_URL` 环境变量及连通性）：
   ```bash
   docker inspect backend-prod --format '{{range .Config.Env}}{{println .}}{{end}}' | grep -iE 'REDIS|DB_URL|UPLOAD|PORT'
   ```
3. 找到实际生效的 Nginx 配置文件（含 `mengweizhan.com`）：
   ```bash
   nginx -T 2>/dev/null | grep -E 'configuration file|server_name|location|proxy_pass|gzip|http2'
   ```
4. 检查宿主机是否有 `java`、`mvn`、`node`、`npm`、`git`（确认是在服务器上直接构建，还是在本地构建好再传产物到服务器）。

### Step 2：部署前备份（必做，确保秒回滚）
```bash
TS=$(date +%Y%m%d-%H%M)
cp /root/mengweizhan-prod/blog-1.0.0.jar /root/mengweizhan-prod/blog-1.0.0.jar.bak-$TS
cp -a /root/mengweizhan-prod/.output /root/mengweizhan-prod/.output.bak-$TS
# 同时备份当前 Nginx 配置文件（按 Step 1 查到的实际路径）
# cp /etc/nginx/conf.d/mengweizhan.conf /etc/nginx/conf.d/mengweizhan.conf.bak-$TS
```
*(注意：如果 Step 1 发现实际挂载路径不是 `/root/mengweizhan-prod/.output` 或文件名不同，以 `docker inspect` 查到的真实路径为准！)*

### Step 3：拉取最新 `main` 并构建前后端产物
- **方案 1（优先，在服务器构建）**：
  - 拉取 `https://github.com/MMsoul/mengweizhan.git` 最新 `main`。
  - 后端：`cd backend && mvn clean package -DskipTests`（国内京东云如拉 Maven 慢可配阿里云镜像 `https://maven.aliyun.com/repository/public`；若宿主机没装 JDK17/Maven，可用 `maven:3.9-eclipse-temurin-17` 容器构建）。产物为 `target/mengweizhan-blog-1.0.0.jar`。
  - 前端：`cd frontend && npm ci && npm run build`（Node 20+；若宿主机 Node 版本不够，可用 `node:22-alpine` 容器构建）。产物为 `.output/`。
- **方案 2（若京东云内存/网络受限）**：
  - 在用户本机仓库直接 `git pull` 后打包 `mengweizhan-blog-1.0.0.jar` 和 `frontend/.output`（打成 tar.gz），通过 HexHub SFTP/SCP 上传到服务器再替换。

### Step 4：替换产物并重启容器
```bash
# 按 Step 1 查到的实际挂载路径替换 jar 与 .output
cp target/mengweizhan-blog-1.0.0.jar /root/mengweizhan-prod/blog-1.0.0.jar
rm -rf /root/mengweizhan-prod/.output && cp -a .output /root/mengweizhan-prod/.output

docker restart backend-prod frontend-prod
docker logs --tail 50 backend-prod
docker logs --tail 50 frontend-prod
```

### Step 5：优化 Nginx 配置并热重载
在 `mengweizhan.com` 对应的 `server {}` 块中确认/补齐以下配置（注意按 Step 1 查到的实际端口、SSL 配置与上传目录路径微调，不要破坏原有 HTTPS / ACME 配置）：

```nginx
# 1. 开启 HTTP/2 与 Gzip 压缩（若 http {} 块已全局开启 gzip，无需重复）
listen 443 ssl http2;
gzip on;
gzip_vary on;
gzip_min_length 512;
gzip_comp_level 5;
gzip_types text/plain text/css application/json application/javascript text/xml application/xml image/svg+xml;

# 2. /uploads/ 由 Nginx 直接静态直出（绕过 Node Nitro 内存转发）
location ^~ /uploads/ {
    alias /root/mengweizhan-prod/uploads/;
    expires 365d;
    add_header Cache-Control "public, max-age=31536000, immutable";
    access_log off;
}

# 3. Nuxt 构建产物强缓存（文件名带 hash）
location ^~ /_nuxt/ {
    proxy_pass http://127.0.0.1:3000;
    expires 365d;
    add_header Cache-Control "public, max-age=31536000, immutable";
}

# 4. 固定壁纸与站点图标长缓存
location ~* ^/(hero/|logo\.png|avatar\.png|wechat-qr\.jpg|favicon\.ico) {
    proxy_pass http://127.0.0.1:3000;
    expires 30d;
    add_header Cache-Control "public, max-age=2592000";
}
```

校验并热重载：
```bash
nginx -t && nginx -s reload
```

### Step 6：上线后必查验收清单
1. **后端接口健康与新接口验证**：
   ```bash
   curl -sS http://127.0.0.1:18080/api/health
   curl -sS http://127.0.0.1:18080/api/blogs/summary | head -c 300
   curl -sS "http://127.0.0.1:18080/api/blogs?status=1&page=1&size=15" | head -c 300
   curl -sS http://127.0.0.1:18080/api/blogs/276/neighbors
   ```
2. **确认 Redis 缓存真正命中**（连上 Redis 检查 key）：
   - 预期看到 `blog:summary:v0`、`blog:list:v0:...`、`blog:detail:v0:...`、`subject:list:v0`、`settings:public` 等键。
   - 若 `backend-prod` 日志里出现 `Redis ... 失败`，检查 `REDIS_URL` 与 Redis 容器网络互通。
3. **确认 Nginx 压缩与缓存头生效**：
   ```bash
   curl -sI -H "Accept-Encoding: gzip" https://www.mengweizhan.com/api/blogs/summary | grep -iE 'http/|content-encoding|cache-control'
   curl -sI https://www.mengweizhan.com/hero/dawn.webp | grep -iE 'http/|cache-control'
   # 随便挑一张线上 /uploads/ 图片测：
   curl -sI https://www.mengweizhan.com/uploads/2026/12/95cf4694b80f40558c67022409e23d06.jpg | grep -iE 'http/|cache-control'
   ```
4. **公网体验复测**：
   - 打开 `https://www.mengweizhan.com/`，测试悬停文章卡片后点击进详情（应几乎瞬间切页）、点分类芯片（Hero 不上跳、URL 同步）、翻页、切「专栏 / 分类 / 工具 / 关于」、手机端视口、后台登录与发文章后缓存是否即时刷新。

---

## 三、紧急回滚命令（如上线出现任何异常）

```bash
# 把 $TS 换成 Step 2 的备份时间戳
cp /root/mengweizhan-prod/blog-1.0.0.jar.bak-$TS /root/mengweizhan-prod/blog-1.0.0.jar
rm -rf /root/mengweizhan-prod/.output && cp -a /root/mengweizhan-prod/.output.bak-$TS /root/mengweizhan-prod/.output
docker restart backend-prod frontend-prod
# 如改过 Nginx：还原备份并 nginx -t && nginx -s reload
```
