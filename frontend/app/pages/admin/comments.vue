<template>
  <AdminShell>
    <h1>评论管理</h1>
    <div v-if="error" class="error-box">{{ error }}</div>
    <div v-else class="table-wrap">
      <table class="table">
      <thead><tr><th>内容</th><th>来源</th><th>时间</th><th>操作</th></tr></thead>
      <tbody>
        <tr v-for="c in comments" :key="c.uid">
          <td>{{ c.content }}</td>
          <td>{{ c.blogOid ? `文章 ${c.blogOid}` : c.questionOid ? `问答 ${c.questionOid}` : '' }}</td>
          <td>{{ formatDate(c.createTime) }}</td>
          <td><a href="#" style="color:var(--danger)" @click.prevent="removeComment(c)">删除</a></td>
        </tr>
      </tbody>
    </table>
    </div>
  </AdminShell>
</template>

<script setup lang="ts">
import type { CommentView } from '~/composables/useApi'
import { unpackList, useApi } from '~/composables/useApi'
import { formatDate } from '~/utils/site'
const { get, del } = useApi()
const comments = ref<CommentView[]>([])
const error = ref('')
async function load() {
  try { const { items } = unpackList<CommentView>(await get('/admin/comments', { page: 1, size: 50 })); comments.value = items } catch (e: any) { error.value = e?.data?.message || e?.message || '' }
}
async function removeComment(c: CommentView) {
  if (!confirm('确定删除这条评论吗？')) return
  await del(`/admin/comments/${c.uid}`)
  await load()
}
await load()
</script>
