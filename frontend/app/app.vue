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
const assetBase = computed(() => String(config.public.assetBase || '').replace(/\/+$/, ''))
const headLinks = computed(() => {
  const list: { rel: string; href: string; crossorigin?: string }[] = [{ rel: 'canonical', href: canonicalUrl.value }]
  if (assetBase.value) {
    list.push({ rel: 'preconnect', href: assetBase.value, crossorigin: '' })
    list.push({ rel: 'dns-prefetch', href: assetBase.value })
  }
  return list
})
const headStyles = computed(() => {
  if (!assetBase.value) return []
  const b = assetBase.value
  return [{
    key: 'mwz-hero-asset-base',
    innerHTML: `:root{--hero-night-bg:image-set(url("${b}/hero/night.webp") type("image/webp"),url("${b}/hero/night.jpg") type("image/jpeg"));--hero-dawn-bg:image-set(url("${b}/hero/dawn.webp") type("image/webp"),url("${b}/hero/dawn.jpg") type("image/jpeg"));}`,
  }]
})
useHead({
  link: headLinks,
  style: headStyles,
  meta: [{ property: 'og:url', content: canonicalUrl }],
})
</script>
