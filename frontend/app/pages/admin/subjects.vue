<template>
  <AdminShell>
    <h1>专栏管理</h1>
    <div v-if="error" class="error-box">{{ error }}</div>
    <div class="form-row" style="display:flex;gap:8px">
      <input v-model="name" placeholder="专栏名" style="flex:1">
      <input v-model="summary" placeholder="简介" style="flex:2">
      <button class="btn" @click="create">新增专栏</button>
    </div>
    <div class="table-wrap">
      <table class="table">
      <thead><tr><th>专栏名</th><th>简介</th><th>操作</th></tr></thead>
      <tbody>
        <tr v-for="s in subjects" :key="s.uid">
          <td><NuxtLink :to="`/subject/${s.uid}`">{{ s.subjectName }}</NuxtLink></td>
          <td>{{ s.summary }}</td>
          <td>
            <a href="#" @click.prevent="manageItems(s)">管理文章</a>
            <a href="#" style="margin-left:8px;color:var(--danger)" @click.prevent="removeSubject(s)">删除</a>
          </td>
        </tr>
      </tbody>
    </table>
    </div>
    <div v-if="active" class="card" style="padding:18px;margin-top:20px">
      <h2 style="margin-top:0">「{{ active.subjectName }}」的文章</h2>
      <div v-for="it in items" :key="it.uid || it.blogOid" style="display:flex;gap:10px;padding:6px 0">
        <NuxtLink :to="`/info/${it.blogOid}`">{{ it.blogTitle || it.title }}</NuxtLink>
        <a href="#" style="color:var(--danger)" @click.prevent="removeItem(it)">移出</a>
      </div>
      <div class="form-row" style="display:flex;gap:8px;margin-top:12px">
        <input v-model="addOid" type="number" placeholder="文章 oid" style="flex:1">
        <button class="btn" @click="addItem">加入专栏</button>
      </div>
    </div>
  </AdminShell>
</template>

<script setup lang="ts">
import type { Subject, SubjectBlogItem } from '~/composables/useApi'
import { unpackList, useApi } from '~/composables/useApi'
const { get, post, del } = useApi()
const subjects = ref<Subject[]>([])
const name = ref('')
const summary = ref('')
const error = ref('')
const active = ref<Subject | null>(null)
const items = ref<SubjectBlogItem[]>([])
const addOid = ref('')

async function load() {
  try { const { items: list } = unpackList<Subject>(await get('/subjects')); subjects.value = list } catch (e: any) { error.value = e?.data?.message || e?.message || '' }
}
async function create() {
  if (!name.value.trim()) return
  await post('/admin/subjects', { subject_name: name.value.trim(), summary: summary.value, status: 1, sort: subjects.value.length, author: '伟伟' })
  name.value = ''; summary.value = ''
  await load()
}
async function removeSubject(s: Subject) {
  if (!confirm(`确定删除专栏「${s.subjectName}」吗？专栏内文章关联会一并删除。`)) return
  await del(`/admin/subjects/${s.uid}`)
  await load()
}
async function manageItems(s: Subject) {
  active.value = s
  const data = await get<{ subject: Subject; items: SubjectBlogItem[] }>(`/subjects/${s.uid}`)
  items.value = data.items ?? []
}
async function addItem() {
  if (!active.value || !addOid.value) return
  await post(`/admin/subjects/${active.value.uid}/items`, { blog_oid: Number(addOid.value) })
  addOid.value = ''
  await manageItems(active.value)
}
async function removeItem(it: SubjectBlogItem) {
  if (!active.value) return
  await del(`/admin/subjects/${active.value.uid}/items/${it.blogOid}`)
  await manageItems(active.value)
}
await load()
</script>
