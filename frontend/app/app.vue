<template>
  <div>
    <AppHeader />
    <NuxtPage />
    <AppFooter />
  </div>
</template>

<script setup lang="ts">
const { load } = useSiteSettings()
onMounted(() => load())
</script>
