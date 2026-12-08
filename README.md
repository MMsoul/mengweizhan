<p align="center">
  <img src="https://www.mengweizhan.com/logo.png" alt="梦伟栈" width="96" />
</p>

<h1 align="center">梦伟栈 · mengweizhan.com</h1>

<p align="center">Java 后端、MySQL、Redis 面试系列与 AI 编程工具的个人博客</p>

<p align="center">
  <a href="https://www.mengweizhan.com/"><img src="https://img.shields.io/badge/网站-mengweizhan.com-blue" alt="网站" /></a>
  <img src="https://img.shields.io/badge/Nuxt-4.7.1-00DC82" alt="Nuxt" />
  <img src="https://img.shields.io/badge/Spring_Boot-3.3.5-6DB33F" alt="Spring Boot" />
  <img src="https://img.shields.io/badge/Java-17-ED8B00" alt="Java" />
  <img src="https://img.shields.io/badge/MySQL-8.0-4479A1" alt="MySQL" />
  <img src="https://img.shields.io/badge/Redis-7.x-DC382D" alt="Redis" />
  <img src="https://img.shields.io/badge/Docker-部署-2496ED" alt="Docker" />
  <img src="https://img.shields.io/badge/License-MIT-green" alt="License" />
</p>

<p align="center">
  <img src="https://www.mengweizhan.com/hero/dawn.webp" alt="梦伟栈晨雾宣纸主题" width="720" />
</p>

## 简介

梦伟栈是 Ming 的个人技术博客，聚焦三件事：

- **面试学习**：Java 后端、MySQL、Redis 系列，源码 + 实战，写给准备面试和正在写业务代码的人
- **AI 编程**：用 AI 辅助做代码审查、重构、测试、线上问题排查的一线记录
- **建站笔记**：这个站本身是怎么搭起来、怎么优化的

每天更新两篇深度长文（一篇技术、一篇 AI），4000–6000 字，10–15 分钟读完。

## 文章长什么样：图解速读

本站文章拒绝通篇大白字，每篇都按统一版式组织：

- **30 秒速读卡**：先给结论，再展开讲
- **每节一句话结论框**：每节开头一句话说清这节讲什么
- **真实图解**：流程、锁、缓存这些难讲清楚的东西直接画成图
- **文末速查清单**：读完能对着清单自查

![梦伟栈首页](https://www.mengweizhan.com/uploads/2026/12/95cf4694b80f40558c67022409e23d06.jpg)

![图解速读文章页](https://www.mengweizhan.com/uploads/2026/12/186e3667a1f042ffb56761f8de77292b.jpg)

## 技术架构

```mermaid
flowchart LR
    U[读者浏览器] --> N[Nginx]
    N --> F[Nuxt 4.7 前端 SSR]
    F --> B[Spring Boot 3.3 API]
    B --> M[(MySQL 8.0)]
    B --> R[(Redis 7.x)]
```

| 层 | 技术 | 说明 |
| --- | --- | --- |
| 前端 | Nuxt 4.7.1 / Vue 3.5 / Nitro | SSR，月夜水阁（夜）/ 晨雾宣纸（昼）双主题，支持系统跟随与手动切换 |
| 后端 | Spring Boot 3.3.5 / Java 17 | REST API，文章、专栏、标签、搜索、上传、后台管理 |
| 数据 | MySQL 8.0 / Redis 7.x | MySQL 存文章与业务数据，Redis 做缓存与 Token |
| 部署 | Nginx + Docker | 前端 `.output` + 后端 jar 容器化部署 |

## 目录结构

```text
.
├── frontend/   # Nuxt 前端：页面、主题、图解速读版式、后台编辑器
├── backend/    # Spring Boot 后端：接口、业务逻辑、表结构
└── docs/       # 备份清单、前端路由与接口摸底
```

## 快速开始

### 环境要求

- Node.js >= 20
- Java 17，Maven
- MySQL 8.0，Redis 7.x

### 后端

```bash
cd backend
# 数据库连接全部走环境变量，不把密码写进配置
export DB_URL="jdbc:mysql://localhost:3306/mengweizhan_new?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai"
export DB_USER="root"
export DB_PASSWORD="你的密码"
export REDIS_URL="redis://localhost:6379"
mvn spring-boot:run   # 默认端口 18080
```

### 前端

```bash
cd frontend
cp .env.example .env   # 按需修改 NUXT_PUBLIC_API_BASE
npm install
npm run dev
```

生产构建：`npm run build`，产物为 `.output`，由 Node 服务运行。

## 部署

本站生产运行在京东云，前端 `.output` 与后端 jar 各跑一个 Docker 容器，Nginx 反代并处理静态资源缓存与 HTTPS。部署前先备份当前构建产物，出问题可回滚。

## 参与贡献

欢迎提 Issue 和 PR：错别字、讲错的结论、更好的例子都可以直接改。PR 请保持文章的图解速读版式，不要只贴大段文字。

## 开源协议

[MIT License](LICENSE)
