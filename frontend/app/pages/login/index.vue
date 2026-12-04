<template>
  <div class="container" style="padding:48px 20px;text-align:center">
    <h1>正在打开登录…</h1>
    <p class="muted">登录用全局弹窗完成。</p>
    <button class="btn" @click="showLogin = true">打开登录</button>
    <LoginModal v-if="showLogin" @close="showLogin = false" @logged-in="goHome" />
  </div>
</template>

<script setup lang="ts">
const route = useRoute()
const showLogin = ref(true)
// 后台守卫跳过来的登录（?redirect=/admin/...），登录成功后回到原地址；
// 只接受站内相对路径，防止开放重定向。
function goHome() {
  const back = String(route.query.redirect || '/')
  navigateTo(back.startsWith('/') && !back.startsWith('//') ? back : '/')
}
</script>
