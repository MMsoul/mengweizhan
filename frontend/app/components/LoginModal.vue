<template>
  <div class="modal-backdrop" @click.self="$emit('close')">
    <div class="modal">
      <h2>登录梦伟栈</h2>
      <div v-if="error" class="error-box" style="margin-bottom:12px">{{ error }}</div>
      <div class="form-row"><label>用户名</label><input v-model="username" placeholder="用户名" @keyup.enter="submit"></div>
      <div class="form-row"><label>密码</label><input v-model="password" type="password" placeholder="密码" @keyup.enter="submit"></div>
      <button class="btn" :disabled="loading" @click="submit">{{ loading ? '登录中…' : '登录' }}</button>
      <button class="btn btn-ghost" style="margin-left:8px" @click="$emit('close')">取消</button>
      <p class="muted" style="font-size:13px;margin-top:14px">注册暂未开放。旧版口令账号首次登录会提示重置密码。</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { setToken, useApi } from '~/composables/useApi'
const emit = defineEmits(['close', 'logged-in'])
const { post } = useApi()
const username = ref('')
const password = ref('')
const loading = ref(false)
const error = ref('')
async function submit() {
  if (!username.value || !password.value) { error.value = '请输入用户名和密码'; return }
  loading.value = true
  error.value = ''
  try {
    const res = await post<{ token: string }>('/auth/login', { username: username.value, password: password.value })
    setToken(res.token)
    emit('logged-in')
  } catch (e: any) {
    const msg = e?.data?.message || e?.message || '登录失败'
    error.value = msg === 'PASSWORD_RESET_REQUIRED' ? '该账号是旧版口令，首次登录需要重置密码，请联系管理员重置。' : msg
  } finally { loading.value = false }
}
</script>
