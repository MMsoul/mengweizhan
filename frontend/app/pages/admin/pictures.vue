<template>
  <AdminShell>
    <h1>图片管理</h1>
    <div class="form-row" style="display:flex;gap:8px">
      <input type="file" accept="image/*" @change="onFile">
      <span v-if="uploadMsg" class="muted">{{ uploadMsg }}</span>
    </div>
    <div v-if="error" class="error-box">{{ error }}</div>
    <div style="display:grid;grid-template-columns:repeat(auto-fill,minmax(160px,1fr));gap:12px">
      <div v-for="p in pictures" :key="p.uid" class="card" style="padding:10px">
        <img :src="p.url" :alt="p.picName || p.pic_name" style="width:100%;height:110px;object-fit:cover;border-radius:8px" loading="lazy">
        <p style="font-size:13px;margin:8px 0 4px">{{ p.picName || p.pic_name }}</p>
        <p v-if="p.fileMissing || p.file_missing" style="color:var(--danger);font-size:12px;margin:0">磁盘文件缺失</p>
        <a href="#" style="font-size:13px;color:var(--danger)" @click.prevent="removePicture(p)">删除记录</a>
      </div>
    </div>
  </AdminShell>
</template>

<script setup lang="ts">
import { unpackList, useApi } from '~/composables/useApi'
const { get, del, upload } = useApi()
const pictures = ref<any[]>([])
const error = ref('')
const uploadMsg = ref('')
async function load() {
  try { const { items } = unpackList<any>(await get('/admin/pictures', { page: 1, size: 50 })); pictures.value = items } catch (e: any) { error.value = e?.data?.message || e?.message || '' }
}
async function onFile(e: Event) {
  const file = (e.target as HTMLInputElement).files?.[0]
  if (!file) return
  try { const res = await upload(file); uploadMsg.value = `已上传：${res.url}`; await load() }
  catch (e: any) { uploadMsg.value = '上传失败：' + (e?.data?.message || e?.message || '') }
}
async function removePicture(p: any) {
  if (!confirm('确定删除这条图片记录吗？只删记录，不删磁盘文件。')) return
  await del(`/admin/pictures/${p.uid}`)
  await load()
}
await load()
</script>
