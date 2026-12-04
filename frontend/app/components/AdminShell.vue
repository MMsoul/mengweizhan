<template>
  <div class="admin-shell">
    <!-- 未验证完成前只渲染占位，不输出后台导航与页面内容（项 2：SSR 不泄露后台全貌；
         token 只在 localStorage，服务端读不到，登录态一律由客户端挂载后确认）。 -->
    <main v-if="!checked" class="admin-gate"><p class="muted">正在验证登录…</p></main>
    <main v-else-if="!authed" class="admin-gate">
      <div class="card" style="padding:24px;max-width:520px">
        <h1 style="margin-top:0">需要登录</h1>
        <p class="muted">请先登录后使用管理后台。</p>
        <NuxtLink class="btn" :to="`/login?redirect=${encodeURIComponent(route.fullPath)}`">去登录</NuxtLink>
      </div>
    </main>
    <template v-else>
      <button class="admin-nav-toggle" type="button" :aria-expanded="navOpen" @click="navOpen = !navOpen">后台菜单</button>
      <div class="admin-shell-grid">
        <aside :class="{ open: navOpen }" @click="navOpen = false">
          <NuxtLink to="/admin" :class="{ active: route.path === '/admin' }">写文章</NuxtLink>
          <NuxtLink to="/admin/dashboard">仪表盘</NuxtLink>
          <NuxtLink to="/admin/articles">文章管理</NuxtLink>
          <NuxtLink to="/admin/sorts">分类管理</NuxtLink>
          <NuxtLink to="/admin/tags">标签管理</NuxtLink>
          <NuxtLink to="/admin/subjects">专栏管理</NuxtLink>
          <NuxtLink to="/admin/comments">评论管理</NuxtLink>
          <NuxtLink to="/admin/questions">问答管理</NuxtLink>
          <NuxtLink to="/admin/pictures">图片管理</NuxtLink>
          <NuxtLink to="/admin/users">用户管理</NuxtLink>
          <NuxtLink to="/admin/settings">系统配置</NuxtLink>
          <NuxtLink to="/admin/logs">操作日志</NuxtLink>
          <NuxtLink to="/admin/visits">访问记录</NuxtLink>
          <NuxtLink to="/">回前台</NuxtLink>
        </aside>
        <main><slot /></main>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { isLoggedIn } from '~/composables/useApi'

const route = useRoute()
const checked = ref(false)
const authed = ref(false)
const navOpen = ref(false)

onMounted(() => {
  authed.value = isLoggedIn()
  checked.value = true
  // 客户端直访 / 刷新时路由守卫在服务端跑不到 token，这里补一次跳转（项 2）
  if (!authed.value) navigateTo({ path: '/login', query: { redirect: route.fullPath } })
})

watch(() => route.path, () => { navOpen.value = false })
</script>
