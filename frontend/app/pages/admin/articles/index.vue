<template>
  <AdminShell>
    <h1>文章管理</h1>
    <div class="search-box">
      <input v-model="keyword" placeholder="按标题搜索…" @keyup.enter="load">
      <select v-model="status" @change="load"><option value="">全部状态</option><option value="1">已发布</option><option value="0">草稿</option></select>
      <button class="btn" @click="load">搜索</button>
    </div>
    <div v-if="error" class="error-box">{{ error }}</div>
    <div v-else class="table-wrap">
      <table class="table">
      <thead><tr><th>标题</th><th>分类</th><th>状态</th><th>阅读</th><th>创建时间</th><th>操作</th></tr></thead>
      <tbody>
        <tr v-for="b in blogs" :key="b.oid">
          <td><NuxtLink :to="`/info/${b.oid}`">{{ b.blogTitle || b.title }}</NuxtLink></td>
          <td>{{ b.sort_name || b.sortName || '' }}</td>
          <td>{{ b.status === 1 ? '已发布' : '草稿' }}</td>
          <td>{{ b.clickCount ?? 0 }}</td>
          <td>{{ formatDate(b.createTime) }}</td>
          <td>
            <NuxtLink :to="`/admin/articles/${b.oid}`">编辑</NuxtLink>
            <a href="#" style="margin-left:8px" @click.prevent="toggleStatus(b)">{{ b.status === 1 ? '下线' : '上线' }}</a>
            <a href="#" style="margin-left:8px;color:var(--danger)" @click.prevent="removeBlog(b)">删除</a>
          </td>
        </tr>
      </tbody>
    </table>
    </div>
    <div v-if="total > pageSize" style="margin-top:16px">
      <button class="btn btn-ghost" :disabled="page <= 1" @click="goPage(page - 1)">上一页</button>
      <span class="muted" style="margin:0 10px">第 {{ page }} 页 / 共 {{ total }} 篇</span>
      <button class="btn btn-ghost" :disabled="page * pageSize >= total" @click="goPage(page + 1)">下一页</button>
    </div>
  </AdminShell>
</template>

<script setup lang="ts">
import { unpackList, useApi } from '~/composables/useApi'
import { formatDate } from '~/utils/site'
const { get, patch, del } = useApi()
const pageSize = 15
const page = ref(1)
const keyword = ref('')
const status = ref('')
const blogs = ref<any[]>([])
const total = ref(0)
const error = ref('')

async function load() {
  try {
    const q: Record<string, any> = { page: page.value, size: pageSize }
    if (keyword.value.trim()) q.keyword = keyword.value.trim()
    if (status.value !== '') q.status = status.value
    const { items, total: t } = unpackList<any>(await get('/admin/blogs', q))
    blogs.value = items
    total.value = t
    error.value = ''
  } catch (e: any) {
    error.value = '文章列表暂时加载不出来：' + (e?.data?.message || e?.message || '')
  }
}
function goPage(p: number) { page.value = p; load() }
async function toggleStatus(b: any) {
  await patch(`/admin/blogs/${b.oid}/status`, { status: b.status === 1 ? 0 : 1 })
  await load()
}
async function removeBlog(b: any) {
  if (!confirm(`确定删除《${b.blogTitle || b.title}》吗？`)) return
  await del(`/admin/blogs/${b.oid}`)
  await load()
}
await load()
</script>
