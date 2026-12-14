<template>
  <header class="site scrolled">
    <div class="inner">
      <NuxtLink to="/" class="brand" @click="navOpen = false" @mouseenter="prefetchNav('/')" @focus="prefetchNav('/')">
        <img class="brand-mark" :src="'/logo.png'" alt="梦伟栈" width="32" height="32" decoding="async">
        <span class="brand-name">梦伟栈</span>
      </NuxtLink>

      <nav class="main" :class="{ open: navOpen }" aria-label="主导航">
        <NuxtLink to="/" :class="{ active: route.path === '/' }" @click="navOpen = false" @mouseenter="prefetchNav('/')" @focus="prefetchNav('/')">首页</NuxtLink>
        <NuxtLink to="/subject" :class="{ active: route.path.startsWith('/subject') }" @click="navOpen = false" @mouseenter="prefetchNav('/subject')" @focus="prefetchNav('/subject')">专栏</NuxtLink>
        <NuxtLink to="/daily" :class="{ active: route.path.startsWith('/daily') }" @click="navOpen = false" @mouseenter="prefetchNav('/daily')" @focus="prefetchNav('/daily')">AI日报</NuxtLink>
        <NuxtLink to="/sort" :class="{ active: route.path.startsWith('/sort') }" @click="navOpen = false" @mouseenter="prefetchNav('/sort')" @focus="prefetchNav('/sort')">分类</NuxtLink>
        <NuxtLink to="/tools" :class="{ active: route.path.startsWith('/tools') }" @click="navOpen = false">工具</NuxtLink>
        <NuxtLink to="/about" :class="{ active: route.path.startsWith('/about') }" @click="navOpen = false" @mouseenter="prefetchNav('/about')" @focus="prefetchNav('/about')">关于</NuxtLink>

        <div class="nav-mobile-only">
          <form class="search" role="search" @submit.prevent="submitSearch">
            <input v-model="keyword" type="search" placeholder="搜文章、专栏…" aria-label="搜索">
            <button type="submit" aria-label="搜索">
              <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="11" cy="11" r="8" /><path d="m21 21-4.3-4.3" /></svg>
            </button>
          </form>
          <button
            class="theme-btn"
            type="button"
            :title="themeTooltip"
            @click="toggleTheme"
          >
            <svg v-if="theme === 'night'" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="4" /><path d="M12 2v2M12 20v2m-7.07-17.07 1.41 1.41m11.32 11.32 1.41 1.41M2 12h2m16 0h2M6.34 17.66l-1.41 1.41M19.07 4.93l-1.41 1.41" /></svg>
            <svg v-else width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 3a6 6 0 0 0 9 9 9 9 0 1 1-9-9Z" /></svg>
            <span>{{ theme === 'night' ? '切至晨雾宣纸' : '切至月夜水阁' }}</span>
          </button>
          <div class="mobile-auth">
            <template v-if="loggedIn">
              <NuxtLink to="/admin" class="mobile-cta" @click="navOpen = false">写文章</NuxtLink>
              <NuxtLink to="/admin/dashboard" @click="navOpen = false">创作与后台</NuxtLink>
              <button type="button" @click="navOpen = false; showPwd = true">修改密码</button>
              <button type="button" class="danger-link" @click="logout">退出登录</button>
            </template>
            <button v-else type="button" class="mobile-cta" @click="navOpen = false; showLogin = true">登录</button>
          </div>
        </div>
      </nav>

      <div class="header-actions">
        <form class="search desktop-only" role="search" @submit.prevent="submitSearch">
          <svg class="search-ico" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><circle cx="11" cy="11" r="8" /><path d="m21 21-4.3-4.3" /></svg>
          <input ref="searchInput" v-model="keyword" type="search" placeholder="搜文章、专栏…" aria-label="搜索">
        </form>

        <button
          class="theme-btn desktop-only"
          type="button"
          :aria-label="theme === 'night' ? '切换到晨雾宣纸主题' : '切换到月夜水阁主题'"
          :title="themeTooltip"
          @click="toggleTheme"
        >
          <svg v-if="theme === 'night'" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><circle cx="12" cy="12" r="4" /><path d="M12 2v2M12 20v2m-7.07-17.07 1.41 1.41m11.32 11.32 1.41 1.41M2 12h2m16 0h2M6.34 17.66l-1.41 1.41M19.07 4.93l-1.41 1.41" /></svg>
          <svg v-else width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><path d="M12 3a6 6 0 0 0 9 9 9 9 0 1 1-9-9Z" /></svg>
          <span>{{ theme === 'night' ? '晨雾' : '夜色' }}</span>
        </button>

        <template v-if="loggedIn">
          <NuxtLink to="/admin" class="write-btn desktop-only">写文章</NuxtLink>
          <div ref="menuWrap" class="user-menu-wrap desktop-only">
            <button
              type="button"
              class="user-pill"
              :aria-expanded="userMenuOpen"
              @click="userMenuOpen = !userMenuOpen"
            >
              <img :src="'/avatar.png'" alt="账号菜单" class="user-pill-avatar">
              <span>{{ userName || '伟伟' }}</span>
              <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><path d="m6 9 6 6 6-6" /></svg>
            </button>
            <div v-if="userMenuOpen" class="user-dropdown" role="menu">
              <div class="user-dropdown-head">
                <strong>{{ userName || '伟伟爱编程' }}</strong>
                <small>梦伟栈站长</small>
              </div>
              <NuxtLink to="/admin/dashboard" role="menuitem" @click="userMenuOpen = false">创作与后台</NuxtLink>
              <button type="button" role="menuitem" @click="userMenuOpen = false; showPwd = true">修改密码</button>
              <hr>
              <button type="button" role="menuitem" class="danger-link" @click="logout">退出登录</button>
            </div>
          </div>
        </template>
        <button v-else type="button" class="login-link desktop-only" @click="showLogin = true">登录</button>

        <!-- 移动端常驻入口（项 24） -->
        <button v-if="!loggedIn" type="button" class="login-link mobile-login" @click="showLogin = true">登录</button>
        <NuxtLink v-else to="/admin" class="write-btn mobile-login">写文章</NuxtLink>

        <button class="menu-btn" type="button" aria-label="菜单" :aria-expanded="navOpen" @click="navOpen = !navOpen">
          <svg width="18" height="14" viewBox="0 0 18 14" fill="none" aria-hidden="true"><path d="M1 1h16M1 7h16M1 13h16" stroke="currentColor" stroke-width="2" stroke-linecap="round" /></svg>
        </button>
      </div>
    </div>

    <LoginModal v-if="showLogin" @close="showLogin = false" @logged-in="onLoggedIn" />
    <ChangePasswordModal v-if="showPwd" @close="showPwd = false" />
  </header>
</template>

<script setup lang="ts">
import { clearToken, isLoggedIn } from '~/composables/useApi'

const route = useRoute()
const { theme, isManual, toggleTheme } = useTheme()
const { prefetchNav } = useBlogStore()

const isHome = computed(() => route.path === '/')
const navOpen = ref(false)
const userMenuOpen = ref(false)
const scrolled = ref(false)
const showLogin = ref(false)
const showPwd = ref(false)
const loggedIn = ref(false)
const keyword = ref('')
const userName = ref('')
const menuWrap = ref<HTMLElement | null>(null)
const searchInput = ref<HTMLInputElement | null>(null)

const themeTooltip = computed(() => {
  const modeHint = isManual.value ? '当前为手动天色' : '随本地时间自动切换'
  return `${modeHint} · 点击切至${theme.value === 'night' ? '晨雾宣纸' : '月夜水阁'}`
})

function submitSearch() {
  navOpen.value = false
  navigateTo({ path: '/', query: keyword.value.trim() ? { keyword: keyword.value.trim() } : {} })
}

watch(() => route.fullPath, () => {
  navOpen.value = false
  userMenuOpen.value = false
})

onMounted(() => {
  loggedIn.value = isLoggedIn()
  const onScroll = () => { scrolled.value = window.scrollY > 36 }
  const onOutsideClick = (e: MouseEvent) => {
    if (userMenuOpen.value && menuWrap.value && !menuWrap.value.contains(e.target as Node)) {
      userMenuOpen.value = false
    }
  }
  const onKeydown = (e: KeyboardEvent) => {
    if ((e.metaKey || e.ctrlKey) && e.key.toLowerCase() === 'k') {
      e.preventDefault()
      searchInput.value?.focus()
    } else if (e.key === 'Escape') {
      userMenuOpen.value = false
      navOpen.value = false
    }
  }
  onScroll()
  window.addEventListener('scroll', onScroll, { passive: true })
  document.addEventListener('click', onOutsideClick)
  document.addEventListener('keydown', onKeydown)
  onUnmounted(() => {
    window.removeEventListener('scroll', onScroll)
    document.removeEventListener('click', onOutsideClick)
    document.removeEventListener('keydown', onKeydown)
  })
})

function onLoggedIn() { showLogin.value = false; loggedIn.value = true }
function logout() {
  userMenuOpen.value = false
  navOpen.value = false
  clearToken()
  loggedIn.value = false
  navigateTo('/')
}
defineExpose({ openLogin: () => { showLogin.value = true } })
</script>
