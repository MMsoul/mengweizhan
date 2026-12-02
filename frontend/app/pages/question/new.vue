<template>
  <div class="container" style="padding:24px 20px;max-width:820px">
    <h1>发起问答</h1>
    <div v-if="!loggedIn" class="card" style="padding:16px">
      需要先登录。<button class="btn" style="margin-left:8px" @click="showLogin = true">登录</button>
    </div>
    <template v-else>
      <div v-if="error" class="error-box" style="margin-bottom:12px">{{ error }}</div>
      <div class="form-row"><label>标题</label><input v-model="title" placeholder="一句话说清你的问题"></div>
      <div class="form-row"><label>详情</label><textarea v-model="content" rows="8" placeholder="把背景、试过的方法、报错信息写清楚" /></div>
      <button class="btn" :disabled="saving" @click="submit">{{ saving ? '发布中…' : '发布问答' }}</button>
    </template>
    <LoginModal v-if="showLogin" @close="showLogin = false" @logged-in="onLoggedIn" />
  </div>
</template>

<script setup lang="ts">
import { isLoggedIn, useApi } from '~/composables/useApi'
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
