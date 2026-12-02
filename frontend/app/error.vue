<template>
  <div class="container" style="padding:48px 20px;text-align:center">
    <h1>{{ error.statusCode === 404 ? '没有找到这个页面' : '出了点问题' }}</h1>
    <p class="muted">{{ error.statusCode === 404 ? '链接可能错了，或者内容已经下线。' : error.message || '请稍后再试。' }}</p>
    <NuxtLink class="btn" to="/">回首页</NuxtLink>
  </div>
</template>

<script setup lang="ts">
defineProps<{ error: { statusCode?: number; message?: string } }>()
</script>
