<template>
  <header class="site" :class="{ scrolled }">
    <div class="inner">
      <NuxtLink to="/" class="brand">
        <img class="brand-mark" src="/logo.png" alt="梦伟栈" width="40" height="40">
        <span class="brand-name">梦伟栈<small>共同学习 · 乐于分享 · 拥抱开源</small></span>
      </NuxtLink>
      <button class="menu-btn" type="button" aria-label="菜单" @click="navOpen = !navOpen"><svg width="18" height="14" viewBox="0 0 18 14" fill="none" aria-hidden="true"><path d="M1 1h16M1 7h16M1 13h16" stroke="currentColor" stroke-width="2" stroke-linecap="round" /></svg></button>
      <!-- 项 24：移动端顶栏登录入口。≤768px 时顶栏搜索/星空/登录区整体隐藏，
           这里单独留一个顶栏可见入口（未登录显示“登录”，已登录显示“创作”），
           不依赖打开汉堡菜单。 -->
      <button v-if="!loggedIn" type="button" class="login-link mobile-login" @click="showLogin = true">登录</button>
      <NuxtLink v-else to="/admin" class="login-link mobile-login">创作</NuxtLink>
      <nav class="main" :class="{ open: navOpen }" aria-label="主导航">
        <NuxtLink to="/" :class="{ active: route.path === '/' }"><span class="nav-ico i-blue">🏠</span>首页</NuxtLink>
        <NuxtLink to="/subject" :class="{ active: route.path.startsWith('/subject') }"><span class="nav-ico i-teal">📚</span>专栏</NuxtLink>
        <NuxtLink to="/sort" :class="{ active: route.path.startsWith('/sort') }"><span class="nav-ico i-amber">🗂️</span>分类</NuxtLink>
        <NuxtLink to="/question" :class="{ active: route.path.startsWith('/question') }"><span class="nav-ico i-green">💬</span>问答</NuxtLink>
        <div class="nav-mobile-only">
          <form class="search" role="search" @submit.prevent="submitSearch">
            <input v-model="keyword" type="search" placeholder="搜文章、专栏…" aria-label="搜索">
            <button type="submit" aria-label="搜索">🔍</button>
          </form>
          <button class="sky-btn" type="button" :aria-pressed="!skyOff" :title="skyOff ? '开启星空背景' : '关闭星空背景'" @click="toggleSky">✦ {{ skyOff ? '星空关' : '星空开' }}</button>
          <div class="auth">
            <template v-if="loggedIn">
              <NuxtLink to="/admin">创作</NuxtLink>
              <NuxtLink to="/question/new">发起问答</NuxtLink>
              <button class="login-link" @click="showPwd = true">改密码</button>
              <button class="logout" @click="logout">退出</button>
            </template>
            <button v-else type="button" class="login-link" @click="showLogin = true">登录 / 注册</button>
          </div>
        </div>
      </nav>
      <form class="search" role="search" @submit.prevent="submitSearch">
        <input v-model="keyword" type="search" placeholder="搜文章、专栏…" aria-label="搜索">
        <button type="submit" aria-label="搜索">🔍</button>
      </form>
      <button class="sky-btn" type="button" :aria-pressed="!skyOff" :title="skyOff ? '开启星空背景' : '关闭星空背景'" @click="toggleSky">✦ {{ skyOff ? '星空关' : '星空开' }}</button>
      <div class="auth">
        <template v-if="loggedIn">
          <span class="user-name">{{ userName }}</span>
          <NuxtLink to="/admin">创作</NuxtLink>
          <NuxtLink to="/question/new">发起问答</NuxtLink>
          <button class="login-link" @click="showPwd = true">改密码</button>
          <button class="logout" @click="logout">退出</button>
        </template>
        <button v-else type="button" class="login-link" @click="showLogin = true">登录 / 注册</button>
      </div>
    </div>
    <LoginModal v-if="showLogin" @close="showLogin = false" @logged-in="onLoggedIn" />
    <ChangePasswordModal v-if="showPwd" @close="showPwd = false" />
  </header>
</template>

<script setup lang="ts">
import { clearToken, isLoggedIn } from '~/composables/useApi'
const route = useRoute()
const skyOff = ref(false)
const navOpen = ref(false)
const scrolled = ref(false)
const showLogin = ref(false)
const showPwd = ref(false)
const loggedIn = ref(false)
const keyword = ref('')
const userName = ref('')

function toggleSky() {
  skyOff.value = !skyOff.value
  localStorage.setItem('mwz_sky', skyOff.value ? 'off' : 'on')
  document.body.classList.toggle('sky-off', skyOff.value)
}
function submitSearch() {
  navOpen.value = false
  navigateTo({ path: '/', query: keyword.value.trim() ? { keyword: keyword.value.trim() } : {} })
}
onMounted(() => {
  loggedIn.value = isLoggedIn()
  // 生产站原样：星空默认开，只有 localStorage mwz_sky === 'off' 时才关
  skyOff.value = localStorage.getItem('mwz_sky') === 'off'
  document.body.classList.toggle('sky-off', skyOff.value)
  const onScroll = () => { scrolled.value = window.scrollY > 12 }
  onScroll()
  window.addEventListener('scroll', onScroll, { passive: true })
  onUnmounted(() => window.removeEventListener('scroll', onScroll))
})
function onLoggedIn() { showLogin.value = false; loggedIn.value = true }
function logout() { clearToken(); loggedIn.value = false; navigateTo('/') }
defineExpose({ openLogin: () => { showLogin.value = true } })
</script>
