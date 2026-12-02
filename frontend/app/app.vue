<template>
  <div>
    <div class="sky" aria-hidden="true">
      <div class="sky-stars" />
      <div class="sky-glow" />
      <span class="petal" style="left:6%;animation-duration:21s;animation-delay:-2s;" />
      <span class="petal" style="left:18%;animation-duration:17s;animation-delay:-9s;" />
      <span class="petal" style="left:31%;animation-duration:24s;animation-delay:-14s;" />
      <span class="petal" style="left:44%;animation-duration:19s;animation-delay:-5s;" />
      <span class="petal" style="left:57%;animation-duration:23s;animation-delay:-11s;" />
      <span class="petal" style="left:68%;animation-duration:16s;animation-delay:-3s;" />
      <span class="petal" style="left:79%;animation-duration:22s;animation-delay:-16s;" />
      <span class="petal" style="left:91%;animation-duration:18s;animation-delay:-7s;" />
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
