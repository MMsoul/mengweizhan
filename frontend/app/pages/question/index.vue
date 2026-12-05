<template>
  <div class="subpage-wrap narrow">
    <div class="page-intro page-intro-row">
      <div>
        <h1>问答交流</h1>
        <p class="muted">踩过的坑、拿不准的架构或工具问题，欢迎在这里聊聊。</p>
      </div>
      <NuxtLink class="btn" to="/question/new">发起问答</NuxtLink>
    </div>

    <div v-if="error" class="error-box">{{ error }}</div>
    <template v-else>
      <div class="qa-list">
        <article v-for="(q, i) in questions" :key="q.uid" class="paper-card qa-card">
          <p class="qa-meta">{{ String(i + 1 + (page - 1) * pageSize).padStart(2, '0') }} · {{ formatDate(q.createTime) }}</p>
          <h2><NuxtLink :to="`/question/${q.oid ?? q.uid}`">{{ q.title }}</NuxtLink></h2>
          <p v-if="q.summary || q.content" class="post-summary">{{ q.summary || q.content }}</p>
          <NuxtLink :to="`/question/${q.oid ?? q.uid}`" class="read-more-link">进入讨论 →</NuxtLink>
        </article>
      </div>
      <div v-if="total > pageSize" class="pager center">
        <button class="btn btn-ghost" :disabled="page <= 1" @click="goPage(page - 1)">上一页</button>
        <span class="muted pager-info">第 {{ page }} 页 / 共 {{ total }} 条</span>
        <button class="btn btn-ghost" :disabled="page * pageSize >= total" @click="goPage(page + 1)">下一页</button>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import type { Question } from '~/composables/useApi'
import { unpackList, useApi } from '~/composables/useApi'
import { formatDate } from '~/utils/site'

useSeoMeta({ robots: 'noindex, follow' })

const { get } = useApi()
const pageSize = 15
const page = ref(1)
const questions = ref<Question[]>([])
const total = ref(0)
const error = ref('')

async function load() {
  try {
    const { items, total: t } = unpackList<Question>(await get('/questions', { page: page.value, size: pageSize }))
    questions.value = items
    total.value = t
    error.value = ''
  } catch (e: any) {
    error.value = '问答暂时加载不出来：' + (e?.data?.message || e?.message || '后端服务不可用')
  }
}
function goPage(p: number) { page.value = p; load() }
await load()
</script>
