<template>
  <div>
    <div class="sky" aria-hidden="true">
      <div class="sky-stars" />
      <div class="sky-glow" />
    </div>
    <AppHeader />
    <main>
      <NuxtPage />
    </main>
    <AppFooter />
  </div>
</template>

<script setup lang="ts">
const { load } = useSiteSettings()
onMounted(() => load())

// 全站 canonical + og:url：按当前路由拼 siteUrl，不带查询参数，
// 不写死域名/测试 IP（siteUrl 来自 NUXT_PUBLIC_SITE_URL，默认生产域名）。
const route = useRoute()
const config = useRuntimeConfig()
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
