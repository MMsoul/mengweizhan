<template>
  <AdminShell>
    <h1>分类管理</h1>
    <div v-if="error" class="error-box">{{ error }}</div>
    <div class="form-row" style="display:flex;gap:8px">
      <input v-model="name" placeholder="分类名" style="flex:1">
      <input v-model="intro" placeholder="简介" style="flex:2">
      <button class="btn" @click="create">新增分类</button>
    </div>
    <div class="table-wrap">
      <table class="table">
      <thead><tr><th>分类名</th><th>简介</th><th>排序</th><th>操作</th></tr></thead>
      <tbody>
        <tr v-for="s in sorts" :key="s.uid">
          <td>{{ s.sortName }}</td><td>{{ s.content }}</td><td>{{ s.sort }}</td>
          <td>
            <a href="#" @click.prevent="editSort(s)">改名</a>
            <a href="#" style="margin-left:8px;color:var(--danger)" @click.prevent="removeSort(s)">删除</a>
          </td>
        </tr>
      </tbody>
    </table>
    </div>
  </AdminShell>
</template>

<script setup lang="ts">
import type { BlogSort } from '~/composables/useApi'
import { unpackList, useApi } from '~/composables/useApi'
const { get, post, put, del } = useApi()
const sorts = ref<BlogSort[]>([])
const name = ref('')
const intro = ref('')
const error = ref('')
async function load() {
  try { const { items } = unpackList<BlogSort>(await get('/sorts')); sorts.value = items } catch (e: any) { error.value = e?.data?.message || e?.message || '' }
}
async function create() {
  if (!name.value.trim()) return
  await post('/admin/sorts', { sort_name: name.value.trim(), content: intro.value, status: 1, sort: sorts.value.length })
  name.value = ''; intro.value = ''
  await load()
}
async function editSort(s: BlogSort) {
  const v = prompt('分类名', s.sortName)
  if (v === null) return
  await put(`/admin/sorts/${s.uid}`, { sort_name: v })
  await load()
}
async function removeSort(s: BlogSort) {
  if (!confirm(`确定删除分类「${s.sortName}」吗？`)) return
  await del(`/admin/sorts/${s.uid}`)
  await load()
}
await load()
</script>
