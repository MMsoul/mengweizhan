# 梦伟栈 mengweizhan.com

个人博客 梦伟栈 的重建仓库。原重构源码随另一个 Muse 账号的数据重置丢失，服务器上只剩编译产物，本仓库从生产备份出发重建前后端源码。

- 网站：https://www.mengweizhan.com/
- 技术栈：前端 Nuxt 4.6.4 / Vue 3.5 / Nitro 2.13.5，后端 Spring Boot 3.3.5 / Java 17，MySQL + Redis + Nginx，Docker 部署
- 服务器：京东云 117.72.46.27，生产 `/root/mengweizhan-prod`，测试 `/root/mengweizhan-new`

## 目录结构

- `frontend/` — Nuxt 前端重建（进行中）
- `backend/` — Spring Boot 后端反编译还原（进行中）
- `docs/` — 备份清单、前端路由与接口摸底

## 备份

生产备份（jar / 前端构建产物 / 数据库导出）因体积大且含生产数据，不进 Git，保存在本地 `server-backup-20261202/`，清单见 `docs/BACKUP-20261202.md`。重建期间后端继续用现成的 `blog-1.0.0.jar` 跑，前端对照构建产物还原。

## 重建要点

- 前端：对照 `docs/FRONTEND-ROUTES-API.md` 还原路由与接口；正文从整块 HTML 改成结构化内容块，支持速读卡、每节一句话结论、带复制的代码块、可勾选清单、图解
- 后端：从 jar 反编译还原接口、表结构与业务逻辑，整理成可维护源码
- 先在测试环境验证，再部署到线上
