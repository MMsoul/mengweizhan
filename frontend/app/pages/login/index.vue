<template>
  <div class="container" style="padding:48px 20px;text-align:center">
    <h1>正在打开登录…</h1>
    <p class="muted">登录用全局弹窗完成。</p>
    <button class="btn" @click="showLogin = true">打开登录</button>
    <LoginModal v-if="showLogin" @close="showLogin = false" @logged-in="goHome" />
  </div>
</template>

<script setup lang="ts">
const showLogin = ref(true)
function goHome() { navigateTo('/') }
</script>
