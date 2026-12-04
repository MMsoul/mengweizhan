<template>
  <div class="container" style="padding:48px 20px;text-align:center">
    <p class="muted">正在跳转到仪表盘…</p>
    <NuxtLink class="btn" to="/admin/dashboard">去仪表盘</NuxtLink>
  </div>
</template>

<script setup lang="ts">
// 项 13：旧后台地址 /admin/stats 不存在，跳到对应的已有后台页（仪表盘），
// 不再让浏览器看到一页 raw JSON 404。
await navigateTo('/admin/dashboard', { redirectCode: 301 })
</script>
