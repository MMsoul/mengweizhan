<template>
  <div class="subpage-wrap narrow">
    <div v-if="error" class="error-box">{{ error }}</div>
    <template v-else-if="subject">
      <div class="page-intro">
        <NuxtLink to="/subject" class="back-link">← 返回全部专栏</NuxtLink>
        <h1>{{ subject.subjectName }}</h1>
        <p v-if="subject.summary" class="muted">{{ subject.summary }}</p>
        <p class="muted subject-submeta">按顺序读效果更好 · 共 {{ items.length }} 篇</p>
      </div>
      <div class="chapter-list">
        <NuxtLink
          v-for="(it, i) in items"
          :key="it.uid || it.blogOid"
          :to="`/info/${it.blogOid}`"
          class="paper-card chapter-item"
        >
          <span class="chapter-num">{{ String(i + 1).padStart(2, '0') }}</span>
          <span class="chapter-title">{{ it.blogTitle || it.title }}</span>
          <span class="chapter-arrow" aria-hidden="true">→</span>
        </NuxtLink>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import type { Subject, SubjectBlogItem } from '~/composables/useApi'
import { useApi } from '~/composables/useApi'

const route = useRoute()
const { get } = useApi()
const subject = ref<Subject | null>(null)
const items = ref<SubjectBlogItem[]>([])
const error = ref('')

try {
  const data = await get<{ subject: Subject; items: SubjectBlogItem[] }>(`/subjects/${route.params.uid}`)
  subject.value = data.subject
  items.value = data.items ?? []
} catch (e: any) {
  if (e?.status === 404) throw createError({ statusCode: 404, statusMessage: '没有找到这个专栏' })
  error.value = '专栏暂时加载不出来：' + (e?.data?.message || e?.message || '后端服务不可用')
}
</script>
