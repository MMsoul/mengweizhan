<template>
  <div class="admin-shell">
    <aside>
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

<script setup lang="ts">
const route = useRoute()
</script>
