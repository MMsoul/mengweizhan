// https://nuxt.com/docs/api/configuration/nuxt-config
const siteUrl = process.env.NUXT_PUBLIC_SITE_URL || 'https://www.mengweizhan.com'

export default defineNuxtConfig({
  compatibilityDate: '2025-11-17',
  app: {
    pageTransition: { name: 'page', mode: 'out-in' },
    head: {
      title: '梦伟栈 - 共同学习，乐于分享，拥抱开源',
      htmlAttrs: { lang: 'zh-CN' },
      meta: [
        { charset: 'utf-8' },
        { name: 'viewport', content: 'width=device-width, initial-scale=1' },
        { name: 'description', content: '梦伟栈 - 共同学习，乐于分享，拥抱开源。Java 后端、MySQL、Redis、面试学习与 AI 工具分享。' },
        { property: 'og:site_name', content: '梦伟栈' },
        { property: 'og:type', content: 'website' },
        { property: 'og:title', content: '梦伟栈 - 共同学习，乐于分享，拥抱开源' },
        { property: 'og:description', content: '梦伟栈 - 共同学习，乐于分享，拥抱开源。Java 后端、MySQL、Redis、面试学习与 AI 工具分享。' },
        { property: 'og:url', content: `${siteUrl}/` },
      ],
      link: [{ rel: 'icon', type: 'image/x-icon', href: '/favicon.ico' }],
      script: [
        {
          innerHTML: `(function(){try{var d=new Date(),h=d.getHours(),isDay=h>=6&&h<19,r=new Date(d);if(h<6)r.setDate(r.getDate()-1);var slot=r.getFullYear()+'-'+String(r.getMonth()+1).padStart(2,'0')+'-'+String(r.getDate()).padStart(2,'0')+'-'+(isDay?'dawn':'night');var t=isDay?'dawn':'night';var raw=localStorage.getItem('mwz_theme_v2');if(raw){var p=JSON.parse(raw);if(p&&p.slot===slot&&(p.theme==='night'||p.theme==='dawn'))t=p.theme;}document.documentElement.dataset.theme=t;}catch(e){}})();`,
        },
      ],
    },
  },
  css: ['~/assets/css/main.css'],
  runtimeConfig: {
    public: {
      apiBase: process.env.NUXT_PUBLIC_API_BASE || 'http://127.0.0.1:18080',
      siteUrl: process.env.NUXT_PUBLIC_SITE_URL || 'https://www.mengweizhan.com',
      assetBase: (process.env.NUXT_PUBLIC_ASSET_BASE || '').replace(/\/+$/, ''),
      useMock: process.env.NUXT_PUBLIC_USE_MOCK === 'true',
    },
  },
  // /api/** 由 server/routes/api/[...path].ts 手写代理（透传鉴权头、x-client-id，
  // 后端不可用时返回 502 + 友好提示），不在这里用 routeRules 代理。
})
