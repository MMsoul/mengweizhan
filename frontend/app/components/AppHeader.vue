<template>
  <header class="site-header">
    <div class="container">
      <NuxtLink to="/" class="logo">梦伟栈</NuxtLink>
      <nav>
        <NuxtLink to="/" :class="{ active: route.path === '/' }">首页</NuxtLink>
        <NuxtLink to="/sort" :class="{ active: route.path.startsWith('/sort') }">分类</NuxtLink>
        <NuxtLink to="/subject" :class="{ active: route.path.startsWith('/subject') }">专栏</NuxtLink>
        <NuxtLink to="/question" :class="{ active: route.path.startsWith('/question') }">问答</NuxtLink>
      </nav>
      <div class="spacer" />
      <button class="sky-toggle" @click="skyOff = !skyOff">{{ skyOff ? '星空关' : '星空开' }}</button>
      <template v-if="loggedIn">
        <div class="create-menu">
          <NuxtLink to="/admin">创作</NuxtLink>
          <NuxtLink to="/question/new">发起问答</NuxtLink>
          <button class="sky-toggle" @click="showPwd = true">改密码</button>
          <button class="sky-toggle" @click="logout">退出</button>
        </div>
      </template>
      <button v-else class="sky-toggle" @click="showLogin = true">登录</button>
    </div>
    <LoginModal v-if="showLogin" @close="showLogin = false" @logged-in="onLoggedIn" />
    <ChangePasswordModal v-if="showPwd" @close="showPwd = false" />
  </header>
</template>

<script setup lang="ts">
import { clearToken, isLoggedIn } from '~/composables/useApi'
const route = useRoute()
const skyOff = ref(false)
const showLogin = ref(false)
const showPwd = ref(false)
const loggedIn = ref(false)

watch(skyOff, (v) => { document.body.classList.toggle('sky-off', v) })
onMounted(() => { loggedIn.value = isLoggedIn() })
function onLoggedIn() { showLogin.value = false; loggedIn.value = true }
function logout() { clearToken(); loggedIn.value = false; navigateTo('/') }
defineExpose({ openLogin: () => { showLogin.value = true } })
</script>

<style scoped>
.create-menu { display: flex; gap: 14px; align-items: center; }
.create-menu a { color: #fff; }
</style>
