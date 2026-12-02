<template>
  <div class="modal-backdrop" @click.self="$emit('close')">
    <div class="modal">
      <h2>改密码</h2>
      <div v-if="error" class="error-box" style="margin-bottom:12px">{{ error }}</div>
      <div v-if="ok" class="card" style="padding:12px;margin-bottom:12px">改密码成功，旧登录态已失效，请重新登录。</div>
      <div class="form-row"><label>旧密码</label><input v-model="oldPassword" type="password"></div>
      <div class="form-row"><label>新密码（至少 6 位）</label><input v-model="newPassword" type="password"></div>
      <button class="btn" :disabled="loading" @click="submit">{{ loading ? '提交中…' : '确认修改' }}</button>
      <button class="btn btn-ghost" style="margin-left:8px" @click="$emit('close')">取消</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { clearToken, useApi } from '~/composables/useApi'
const emit = defineEmits(['close'])
const { post } = useApi()
const oldPassword = ref('')
const newPassword = ref('')
const loading = ref(false)
const error = ref('')
const ok = ref(false)
async function submit() {
  if (newPassword.value.length < 6) { error.value = '新密码至少 6 位'; return }
  loading.value = true
  error.value = ''
  try {
    await post('/auth/change-password', { old_password: oldPassword.value, new_password: newPassword.value })
    ok.value = true
    clearToken()
    setTimeout(() => emit('close'), 1200)
  } catch (e: any) {
    error.value = e?.data?.message || e?.message || '改密码失败'
  } finally { loading.value = false }
}
</script>
