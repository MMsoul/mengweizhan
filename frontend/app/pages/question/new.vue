<template>
  <div class="subpage-wrap narrow">
    <div class="page-intro">
      <NuxtLink to="/question" class="back-link">← 返回问答列表</NuxtLink>
      <h1>发起问答</h1>
      <p class="muted">把背景、试过的方法和报错信息写清楚，更容易得到有效回复。</p>
    </div>
    <div v-if="!loggedIn" class="paper-card qa-form-card">
      <span>需要先登录后才能发起问答。</span>
      <button class="btn" style="margin-left:10px" @click="showLogin = true">登录</button>
    </div>
    <div v-else class="paper-card qa-form-card">
      <div v-if="error" class="error-box" style="margin-bottom:14px">{{ error }}</div>
      <div class="form-row"><label>标题</label><input v-model="title" placeholder="一句话说清你的问题"></div>
      <div class="form-row"><label>详情</label><textarea v-model="content" rows="8" placeholder="把背景、试过的方法、报错信息写清楚" /></div>
      <button class="btn" :disabled="saving" @click="submit">{{ saving ? '发布中…' : '发布问答' }}</button>
    </div>
    <LoginModal v-if="showLogin" @close="showLogin = false" @logged-in="onLoggedIn" />
  </div>
</template>

<script setup lang="ts">
import { isLoggedIn, useApi } from '~/composables/useApi'

useSeoMeta({ robots: 'noindex, follow' })

const { post } = useApi()
const loggedIn = ref(false)
const showLogin = ref(false)
const title = ref('')
const content = ref('')
const saving = ref(false)
const error = ref('')

onMounted(() => { loggedIn.value = isLoggedIn() })
function onLoggedIn() { showLogin.value = false; loggedIn.value = true }
async function submit() {
  if (!title.value.trim()) { error.value = '请填写标题'; return }
  saving.value = true
  error.value = ''
  try {
    const q = await post<any>('/admin/questions', { title: title.value.trim(), content: content.value })
    navigateTo(`/question/${q?.oid ?? q?.uid}`)
  } catch (e: any) {
    error.value = '发布失败：' + (e?.data?.message || e?.message || '')
  } finally { saving.value = false }
}
</script>
