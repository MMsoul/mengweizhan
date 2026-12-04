<template>
  <AdminShell>
    <h1>操作日志</h1>
    <p class="muted">只读展示管理端操作记录。</p>
    <div v-if="error" class="error-box">{{ error }}</div>
    <div v-else class="table-wrap">
      <table class="table">
      <thead><tr><th>时间</th><th>操作</th><th>操作人</th><th>详情</th></tr></thead>
      <tbody>
        <tr v-for="l in logs" :key="l.uid || l.id">
          <td>{{ formatDate(l.createTime) }}</td>
          <td>{{ l.action || l.module || l.type }}</td>
          <td>{{ l.username || l.adminUsername || l.userUid || '' }}</td>
          <td>{{ l.params || l.detail || l.ip || '' }}</td>
        </tr>
      </tbody>
    </table>
    </div>
  </AdminShell>
</template>

<script setup lang="ts">
import { unpackList, useApi } from '~/composables/useApi'
import { formatDate } from '~/utils/site'
const { get } = useApi()
const logs = ref<any[]>([])
const error = ref('')
try { const { items } = unpackList<any>(await get('/admin/logs', { page: 1, size: 50 })); logs.value = items } catch (e: any) { error.value = e?.data?.message || e?.message || '' }
</script>
