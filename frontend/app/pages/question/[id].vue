<template>
  <div class="container" style="padding:24px 20px;max-width:820px">
    <div v-if="error" class="error-box">{{ error }}</div>
    <template v-else-if="question">
      <h1>{{ question.title }}</h1>
      <p class="muted">{{ formatDate(question.createTime) }} · 阅读 {{ question.clickCount ?? 0 }} · 回复 {{ question.replyCount ?? 0 }}</p>
      <div class="card" style="padding:20px;line-height:1.9">{{ question.content }}</div>
      <p class="muted" style="margin-top:16px;font-size:13.5px">还没有回复，欢迎到<NuxtLink to="/question">问答首页</NuxtLink>看看其他讨论，或发起一个新的提问。</p>
    </template>
  </div>
</template>

<script setup lang="ts">
import type { Question } from '~/composables/useApi'
import { useApi } from '~/composables/useApi'
import { formatDate } from '~/utils/site'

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
