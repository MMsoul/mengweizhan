<template>
  <div class="subpage-wrap narrow">
    <div v-if="error" class="error-box">{{ error }}</div>
    <template v-else-if="question">
      <div class="page-intro">
        <NuxtLink to="/question" class="back-link">← 返回问答列表</NuxtLink>
        <h1>{{ question.title }}</h1>
        <p class="muted">{{ formatDate(question.createTime) }} · 阅读 {{ question.clickCount ?? 0 }} · 回复 {{ question.replyCount ?? 0 }}</p>
      </div>
      <div class="paper-card qa-detail-body">{{ question.content }}</div>
      <p class="muted qa-detail-foot">还没有回复，欢迎到<NuxtLink to="/question">问答首页</NuxtLink>看看其他讨论，或<NuxtLink to="/question/new">发起一个新的提问</NuxtLink>。</p>
    </template>
  </div>
</template>

<script setup lang="ts">
import type { Question } from '~/composables/useApi'
import { useApi } from '~/composables/useApi'
import { formatDate } from '~/utils/site'

useSeoMeta({ robots: 'noindex, follow' })

const route = useRoute()
const { get } = useApi()
const question = ref<Question | null>(null)
const error = ref('')

try {
  question.value = await get<Question>(`/questions/${route.params.id}`)
} catch (e: any) {
  if (e?.status === 404) throw createError({ statusCode: 404, statusMessage: '没有找到这条问答' })
  error.value = '问答暂时加载不出来：' + (e?.data?.message || e?.message || '后端服务不可用')
}
</script>
