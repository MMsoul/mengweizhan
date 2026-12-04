<template>
  <div class="container" style="padding:48px 20px;text-align:center">
    <p class="muted">正在跳转到访问记录…</p>
    <NuxtLink class="btn" to="/admin/visits">去访问记录</NuxtLink>
  </div>
</template>

<script setup lang="ts">
// 项 13：旧后台地址 /admin/visit-stats 不存在，跳到对应的已有后台页（访问记录），
// 不再让浏览器看到一页 raw JSON 404。
await navigateTo('/admin/visits', { redirectCode: 301 })
</script>
