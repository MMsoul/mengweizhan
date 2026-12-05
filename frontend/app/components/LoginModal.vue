<template>
  <Teleport to="body">
    <Transition name="modal-fade">
      <div v-if="show" class="modal-mask" role="dialog" aria-modal="true" aria-label="登录" @click.self="close">
        <div class="modal-card login-modal">
          <button class="modal-close" type="button" aria-label="关闭" @click="close"><svg width="14" height="14" viewBox="0 0 14 14" fill="none" aria-hidden="true"><path d="M2 2l10 10M12 2L2 12" stroke="currentColor" stroke-width="2" stroke-linecap="round" /></svg></button>
          <img class="login-modal-logo" :src="'/logo.png'" alt="梦伟栈" width="56" height="56">
          <h2 class="login-modal-title">登录梦伟栈</h2>
          <p class="login-modal-sub">登录你的梦伟栈账号，发表评论、创作文章、管理个人资料。暂未开放注册，如需账号请联系站长。</p>
          <form @submit.prevent="submit">
            <label for="modal-username">用户名</label>
            <input id="modal-username" ref="userInput" v-model="username" type="text" autocomplete="username" required>
            <label for="modal-password">密码</label>
            <input id="modal-password" v-model="password" type="password" autocomplete="current-password" required>
            <p><button class="btn primary login-modal-submit" type="submit" :disabled="loading">{{ loading ? '登录中…' : '登录' }}</button></p>
          </form>
          <p v-if="error" class="error-box" role="alert" style="margin-top:12px">{{ error }}</p>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup lang="ts">
import { setToken, useApi } from '~/composables/useApi'
const emit = defineEmits(['close', 'logged-in'])
const { post } = useApi()
const username = ref('')
const password = ref('')
const loading = ref(false)
const error = ref('')
const show = ref(false)
const userInput = ref<HTMLInputElement | null>(null)
function close() { emit('close') }
function onKeydown(e: KeyboardEvent) { if (e.key === 'Escape') close() }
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
onMounted(() => {
  show.value = true
  document.body.classList.add('modal-open')
  document.addEventListener('keydown', onKeydown)
  nextTick(() => userInput.value?.focus())
})
onBeforeUnmount(() => {
  document.body.classList.remove('modal-open')
  document.removeEventListener('keydown', onKeydown)
})
</script>
