<template>
  <AdminShell>
    <h1>仪表盘</h1>
    <div v-if="error" class="error-box">{{ error }}</div>
    <div v-else-if="stats" style="display:grid;grid-template-columns:repeat(auto-fill,minmax(180px,1fr));gap:16px">
      <div class="card" style="padding:18px"><p class="muted" style="margin:0">文章总数</p><p style="font-size:26px;margin:6px 0">{{ stats.blogs_total ?? stats.blogsTotal }}</p></div>
      <div class="card" style="padding:18px"><p class="muted" style="margin:0">已发布</p><p style="font-size:26px;margin:6px 0">{{ stats.blogs_published ?? stats.blogsPublished }}</p></div>
      <div class="card" style="padding:18px"><p class="muted" style="margin:0">草稿</p><p style="font-size:26px;margin:6px 0">{{ stats.blogs_draft ?? stats.blogsDraft }}</p></div>
      <div class="card" style="padding:18px"><p class="muted" style="margin:0">评论</p><p style="font-size:26px;margin:6px 0">{{ stats.comments }}</p></div>
      <div class="card" style="padding:18px"><p class="muted" style="margin:0">问答</p><p style="font-size:26px;margin:6px 0">{{ stats.questions }}</p></div>
      <div class="card" style="padding:18px"><p class="muted" style="margin:0">今日访问</p><p style="font-size:26px;margin:6px 0">{{ stats.visits_today ?? stats.visitsToday }}</p></div>
    </div>
    <h2 style="margin-top:28px">最新文章</h2>
    <p v-for="b in stats?.recent_blogs ?? stats?.recentBlogs ?? []" :key="b.oid"><NuxtLink :to="`/info/${b.oid}`">{{ b.blogTitle || b.title }}</NuxtLink></p>
  </AdminShell>
</template>

<script setup lang="ts">
import { useApi } from '~/composables/useApi'
const { get } = useApi()
const stats = ref<any>(null)
const error = ref('')
try { stats.value = await get('/admin/stats') } catch (e: any) {
  error.value = '仪表盘暂时加载不出来：' + (e?.data?.message || e?.message || '后端服务不可用')
}
</script>
