<template>
  <Teleport to="body">
    <Transition name="modal-fade">
      <div v-if="show" class="modal-mask" role="dialog" aria-modal="true" aria-label="修改密码" @click.self="close">
        <div class="modal-card login-modal">
          <button class="modal-close" type="button" aria-label="关闭" @click="close"><svg width="14" height="14" viewBox="0 0 14 14" fill="none" aria-hidden="true"><path d="M2 2l10 10M12 2L2 12" stroke="currentColor" stroke-width="2" stroke-linecap="round" /></svg></button>
          <img class="login-modal-logo" :src="'/logo.png'" alt="梦伟栈" width="56" height="56">
          <h2 class="login-modal-title">修改密码</h2>
          <p class="login-modal-sub">修改后旧登录态全部失效，需要用新密码重新登录。</p>
          <form @submit.prevent="submit">
            <label for="pw-old">旧密码</label>
            <input id="pw-old" ref="oldInput" v-model="oldPassword" type="password" autocomplete="current-password" required>
            <label for="pw-new">新密码（至少 6 位）</label>
            <input id="pw-new" v-model="newPassword" type="password" autocomplete="new-password" required minlength="6">
            <label for="pw-new2">确认新密码</label>
            <input id="pw-new2" v-model="newPassword2" type="password" autocomplete="new-password" required minlength="6">
            <p><button class="btn primary login-modal-submit" type="submit" :disabled="loading">{{ loading ? '修改中…' : '确认修改' }}</button></p>
          </form>
          <p v-if="error" class="error-box" role="alert" style="margin-top:12px">{{ error }}</p>
          <p v-if="ok" class="card" style="padding:12px;margin-top:12px">改密码成功，旧登录态已失效，请重新登录。</p>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup lang="ts">
import { clearToken, useApi } from '~/composables/useApi'
const emit = defineEmits(['close'])
const { post } = useApi()
const oldPassword = ref('')
const newPassword = ref('')
const newPassword2 = ref('')
const loading = ref(false)
const error = ref('')
const ok = ref(false)
const show = ref(false)
const oldInput = ref<HTMLInputElement | null>(null)
function close() { emit('close') }
function onKeydown(e: KeyboardEvent) { if (e.key === 'Escape') close() }
async function submit() {
  if (newPassword.value.length < 6) { error.value = '新密码至少 6 位'; return }
  if (newPassword.value !== newPassword2.value) { error.value = '两次输入的新密码不一致'; return }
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
onMounted(() => {
  show.value = true
  document.body.classList.add('modal-open')
  document.addEventListener('keydown', onKeydown)
  nextTick(() => oldInput.value?.focus())
})
onBeforeUnmount(() => {
  document.body.classList.remove('modal-open')
  document.removeEventListener('keydown', onKeydown)
})
</script>
