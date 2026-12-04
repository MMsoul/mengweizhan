<template>
  <AdminShell>
    <h1>访问记录</h1>
    <div v-if="stats" style="display:grid;grid-template-columns:repeat(auto-fill,minmax(180px,1fr));gap:16px;margin-bottom:20px">
      <div class="card" style="padding:18px"><p class="muted" style="margin:0">今日访问</p><p style="font-size:26px;margin:6px 0">{{ stats.visits_today ?? stats.visitsToday }}</p></div>
      <div class="card" style="padding:18px"><p class="muted" style="margin:0">今日独立访客</p><p style="font-size:26px;margin:6px 0">{{ stats.unique_ips_today ?? stats.uniqueIpsToday }}</p></div>
      <div class="card" style="padding:18px"><p class="muted" style="margin:0">热门页面</p><p v-for="p in stats.top_pages ?? stats.topPages ?? []" :key="p.path" style="margin:4px 0;font-size:13px">{{ p.path }}（{{ p.count }}）</p></div>
    </div>
    <div v-if="error" class="error-box">{{ error }}</div>
    <div v-else class="table-wrap">
      <table class="table">
      <thead><tr><th>时间</th><th>IP</th><th>行为</th><th>系统/浏览器</th></tr></thead>
      <tbody>
        <tr v-for="v in visits" :key="v.uid">
          <td>{{ formatDate(v.createTime) }}</td>
          <td>{{ v.ip }}</td>
          <td>{{ v.behavior || v.path }}</td>
          <td>{{ [v.os, v.browser].filter(Boolean).join(' / ') }}</td>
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
const visits = ref<any[]>([])
const stats = ref<any>(null)
const error = ref('')
try {
  const { items } = unpackList<any>(await get('/admin/visits', { page: 1, size: 50 }))
  visits.value = items
  stats.value = await get('/admin/visit-stats')
} catch (e: any) { error.value = e?.data?.message || e?.message || '' }
</script>
