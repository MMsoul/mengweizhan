<template>
  <AdminShell>
    <h1>用户管理</h1>
    <div v-if="error" class="error-box">{{ error }}</div>
    <div v-if="tempPwd" class="card" style="padding:14px;margin-bottom:12px">
      临时密码（只显示一次，请立即复制）：<b>{{ tempPwd }}</b>
    </div>
    <div v-else-if="users.length" class="table-wrap">
      <table class="table">
      <thead><tr><th>用户名</th><th>昵称</th><th>状态</th><th>旧版口令</th><th>操作</th></tr></thead>
      <tbody>
        <tr v-for="u in users" :key="u.uid">
          <td>{{ u.userName || u.user_name }}</td>
          <td>{{ u.nickName || u.nick_name }}</td>
          <td>{{ u.status === 1 ? '正常' : '禁用' }}</td>
          <td>{{ u.passwordLegacy || u.password_legacy ? '是' : '否' }}</td>
          <td>
            <a href="#" @click.prevent="toggleStatus(u)">{{ u.status === 1 ? '禁用' : '启用' }}</a>
            <a href="#" style="margin-left:8px" @click.prevent="resetPwd(u)">重置密码</a>
          </td>
        </tr>
      </tbody>
    </table>
    </div>
  </AdminShell>
</template>

<script setup lang="ts">
import { unpackList, useApi } from '~/composables/useApi'
const { get, post, patch } = useApi()
const users = ref<any[]>([])
const error = ref('')
const tempPwd = ref('')
async function load() {
  try { const { items } = unpackList<any>(await get('/admin/users', { page: 1, size: 50 })); users.value = items } catch (e: any) { error.value = e?.data?.message || e?.message || '' }
}
async function toggleStatus(u: any) {
  await patch(`/admin/users/${u.uid}/status`, { status: u.status === 1 ? 0 : 1 })
  await load()
}
async function resetPwd(u: any) {
  if (!confirm(`确定为「${u.userName || u.user_name}」生成临时密码吗？旧登录态会全部失效。`)) return
  const res = await post<any>(`/admin/users/${u.uid}/reset-password`)
  tempPwd.value = res?.temporary_password || res?.temporaryPassword || ''
}
await load()
</script>
