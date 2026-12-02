<template>
  <AdminShell>
    <h1>系统配置</h1>
    <div v-if="error" class="error-box">{{ error }}</div>
    <div v-if="saved" class="card" style="padding:12px;margin-bottom:12px">已保存。</div>
    <div class="form-row"><label>站名</label><input v-model="form.siteName"></div>
    <div class="form-row"><label>标语</label><input v-model="form.slogan"></div>
    <div class="form-row"><label>简介</label><textarea v-model="form.summary" rows="3" /></div>
    <div class="form-row"><label>关于我</label><textarea v-model="form.aboutMe" rows="3" /></div>
    <div class="form-row"><label>关键词</label><input v-model="form.keyword"></div>
    <div class="form-row"><label>作者</label><input v-model="form.author"></div>
    <div class="form-row"><label>备案号</label><input v-model="form.recordNum"></div>
    <div class="form-row"><label>邮箱</label><input v-model="form.email"></div>
    <div class="form-row"><label>GitHub</label><input v-model="form.github"></div>
    <div class="form-row"><label>Gitee</label><input v-model="form.gitee"></div>
    <button class="btn" @click="save">保存配置</button>

    <h2 style="margin-top:32px">友情链接</h2>
    <div class="form-row" style="display:flex;gap:8px">
      <input v-model="linkTitle" placeholder="标题" style="flex:1">
      <input v-model="linkUrl" placeholder="https://…" style="flex:2">
      <button class="btn" @click="addLink">新增友链</button>
    </div>
    <p v-for="l in links" :key="l.uid">
      <a :href="l.url" target="_blank" rel="noopener">{{ l.title }}</a>
      <a href="#" style="margin-left:10px;color:var(--danger)" @click.prevent="removeLink(l)">删除</a>
    </p>
  </AdminShell>
</template>

<script setup lang="ts">
import { useApi } from '~/composables/useApi'
const { get, put, post, del } = useApi()
const error = ref('')
const saved = ref(false)
const form = reactive({ siteName: '', slogan: '', summary: '', aboutMe: '', keyword: '', author: '', recordNum: '', email: '', github: '', gitee: '' })
const links = ref<any[]>([])
const linkTitle = ref('')
const linkUrl = ref('')

try {
  const s = await get<any>('/settings')
  form.siteName = s.site_name || s.siteName || ''
  form.slogan = s.slogan || ''
  form.summary = s.summary || ''
  form.aboutMe = s.about_me || s.aboutMe || ''
  form.keyword = s.keyword || ''
  form.author = s.author || ''
  form.recordNum = s.record_num || s.recordNum || ''
  form.email = s.email || ''
  form.github = s.github || ''
  form.gitee = s.gitee || ''
  links.value = s.links ?? []
} catch (e: any) { error.value = e?.data?.message || e?.message || '' }

async function save() {
  try {
    await put('/admin/settings', {
      site_name: form.siteName, slogan: form.slogan, summary: form.summary,
      about_me: form.aboutMe, keyword: form.keyword, author: form.author,
      record_num: form.recordNum, email: form.email, github: form.github, gitee: form.gitee,
    })
    saved.value = true
  } catch (e: any) { error.value = e?.data?.message || e?.message || '保存失败' }
}
async function addLink() {
  if (!linkTitle.value.trim() || !linkUrl.value.trim()) return
  await post('/admin/links', { title: linkTitle.value.trim(), url: linkUrl.value.trim(), status: 1, link_status: 1, sort: links.value.length })
  linkTitle.value = ''; linkUrl.value = ''
  const s = await get<any>('/settings')
  links.value = s.links ?? []
}
async function removeLink(l: any) {
  await del(`/admin/links/${l.uid}`)
  links.value = links.value.filter(x => x.uid !== l.uid)
}
</script>
