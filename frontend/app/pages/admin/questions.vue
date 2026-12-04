<template>
  <AdminShell>
    <h1>问答管理</h1>
    <div class="search-box">
      <input v-model="keyword" placeholder="按标题搜索…" @keyup.enter="load">
      <button class="btn" @click="load">搜索</button>
    </div>
    <div v-if="error" class="error-box">{{ error }}</div>
    <div v-else class="table-wrap">
      <table class="table">
      <thead><tr><th>标题</th><th>回复</th><th>时间</th><th>操作</th></tr></thead>
      <tbody>
        <tr v-for="q in questions" :key="q.uid">
          <td><NuxtLink :to="`/question/${q.oid ?? q.uid}`">{{ q.title }}</NuxtLink></td>
          <td>{{ q.replyCount ?? 0 }}</td>
          <td>{{ formatDate(q.createTime) }}</td>
          <td><a href="#" style="color:var(--danger)" @click.prevent="removeQuestion(q)">删除</a></td>
        </tr>
      </tbody>
    </table>
    </div>
  </AdminShell>
</template>

<script setup lang="ts">
import type { Question } from '~/composables/useApi'
import { unpackList, useApi } from '~/composables/useApi'
import { formatDate } from '~/utils/site'
const { get, del } = useApi()
const keyword = ref('')
const questions = ref<Question[]>([])
const error = ref('')
async function load() {
  try {
    const q: Record<string, any> = { page: 1, size: 50 }
    if (keyword.value.trim()) q.keyword = keyword.value.trim()
    const { items } = unpackList<Question>(await get('/admin/questions', q))
    questions.value = items
  } catch (e: any) { error.value = e?.data?.message || e?.message || '' }
}
async function removeQuestion(q: Question) {
  if (!confirm(`确定删除问答「${q.title}」吗？相关评论会一并删除。`)) return
  await del(`/admin/questions/${q.oid ?? q.uid}`)
  await load()
}
await load()
</script>
