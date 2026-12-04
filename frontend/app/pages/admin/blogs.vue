<template>
  <div class="container" style="padding:48px 20px;text-align:center">
    <p class="muted">正在跳转到文章管理…</p>
    <NuxtLink class="btn" to="/admin/articles">去文章管理</NuxtLink>
  </div>
</template>

<script setup lang="ts">
// 项 13：旧后台地址 /admin/blogs 不存在，跳到对应的已有后台页（文章管理），
// 不再让浏览器看到一页 raw JSON 404。
await navigateTo('/admin/articles', { redirectCode: 301 })
</script>
