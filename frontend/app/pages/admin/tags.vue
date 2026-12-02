<template>
  <AdminShell>
    <h1>标签管理</h1>
    <div v-if="error" class="error-box">{{ error }}</div>
    <div class="form-row" style="display:flex;gap:8px">
      <input v-model="name" placeholder="标签名" style="flex:1">
      <button class="btn" @click="create">新增标签</button>
    </div>
    <p><span v-for="t in tags" :key="t.uid" class="tag" style="margin:0 8px 8px 0;font-size:14px;padding:6px 12px">
      {{ t.content }}
      <a href="#" style="margin-left:6px;color:var(--danger)" @click.prevent="removeTag(t)">×</a>
    </span></p>
    <p class="muted" style="font-size:13px">正在被文章使用的标签无法删除（后端会拒绝）。</p>
  </AdminShell>
</template>

<script setup lang="ts">
import type { Tag } from '~/composables/useApi'
import { unpackList, useApi } from '~/composables/useApi'
const { get, post, del } = useApi()
const tags = ref<Tag[]>([])
const name = ref('')
const error = ref('')
async function load() {
  try { const { items } = unpackList<Tag>(await get('/tags')); tags.value = items } catch (e: any) { error.value = e?.data?.message || e?.message || '' }
}
async function create() {
  if (!name.value.trim()) return
  try { await post('/admin/tags', { content: name.value.trim(), status: 1, sort: tags.value.length }); name.value = ''; await load() }
  catch (e: any) { error.value = e?.data?.message || e?.message || '新增失败' }
}
async function removeTag(t: Tag) {
  if (!confirm(`确定删除标签「${t.content}」吗？`)) return
  try { await del(`/admin/tags/${t.uid}`); await load() }
  catch (e: any) { error.value = e?.data?.message || e?.message || '删除失败（可能正在被文章使用）' }
}
await load()
</script>
