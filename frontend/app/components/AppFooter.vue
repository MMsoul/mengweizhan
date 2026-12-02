<template>
  <footer class="site-footer">
    <div class="container">
      <p>梦伟栈 — 共同学习 · 乐于分享 · 拥抱开源</p>
      <p>{{ recordNum }}</p>
    </div>
  </footer>
</template>

<script setup lang="ts">
const { load, recordNum } = useSiteSettings()
onMounted(() => load())
</script>
