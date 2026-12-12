<template>
  <div class="site-shell" :class="{ 'is-home': isHome, 'is-admin': isAdmin }">
    <NuxtLoadingIndicator :height="2.5" :throttle="100" color="var(--brand)" />
    <div v-if="!isAdmin" class="page-backdrop" aria-hidden="true">
      <span class="backdrop-layer backdrop-night" />
      <span class="backdrop-layer backdrop-dawn" />
      <span class="backdrop-veil" />
    </div>
    <AppHeader />
    <main class="site-main">
      <NuxtPage />
    </main>
    <AppFooter v-if="!isAdmin" />
  </div>
</template>

<script setup lang="ts">
const { load } = useSiteSettings()
const { initTheme } = useTheme()

const route = useRoute()
const config = useRuntimeConfig()
const isHome = computed(() => route.path === '/')
const isAdmin = computed(() => route.path.startsWith('/admin'))

onMounted(() => {
  initTheme()
  load()
})

// 全站 canonical + og:url：按当前路由拼 siteUrl，不带查询参数，
// 不写死域名/测试 IP（siteUrl 来自 NUXT_PUBLIC_SITE_URL，默认生产域名）。
const canonicalUrl = computed(() => {
  const site = String(config.public.siteUrl || 'https://www.mengweizhan.com').replace(/\/$/, '')
  const path = route.path === '/' ? '/' : route.path.replace(/\/$/, '')
  return `${site}${path}`
})
useHead({
  link: [{ rel: 'canonical', href: canonicalUrl }],
  meta: [{ property: 'og:url', content: canonicalUrl }],
})
</script>
