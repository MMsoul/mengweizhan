// https://nuxt.com/docs/api/configuration/nuxt-config
export default defineNuxtConfig({
  compatibilityDate: '2025-11-17',
  app: {
    head: {
      title: '梦伟栈',
      meta: [
        { charset: 'utf-8' },
        { name: 'viewport', content: 'width=device-width, initial-scale=1' },
        { name: 'description', content: '梦伟栈 — 共同学习，乐于分享，拥抱开源。专注技术分享：Java 后端、MySQL、Redis 面试系列，AI 编程工具与建站手记。' },
      ],
      link: [{ rel: 'icon', type: 'image/x-icon', href: '/favicon.ico' }],
    },
  },
  css: ['~/assets/css/main.css'],
  runtimeConfig: {
    public: {
      apiBase: process.env.NUXT_PUBLIC_API_BASE || 'http://127.0.0.1:18080',
      siteUrl: process.env.NUXT_PUBLIC_SITE_URL || 'https://www.mengweizhan.com',
      useMock: process.env.NUXT_PUBLIC_USE_MOCK === 'true',
    },
  },
  // /api/** 由 server/routes/api/[...path].ts 手写代理（透传鉴权头、x-client-id，
  // 后端不可用时返回 502 + 友好提示），不在这里用 routeRules 代理。
})
