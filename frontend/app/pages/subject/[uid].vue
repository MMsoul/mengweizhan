<template>
  <div class="container" style="padding:24px 20px">
    <div v-if="error" class="error-box">{{ error }}</div>
    <template v-else-if="subject">
      <h1>{{ subject.subjectName }}</h1>
      <p class="muted" style="line-height:1.7">{{ subject.summary }}</p>
      <p class="muted" style="font-size:13.5px">按顺序读效果更好 · 共 {{ items.length }} 篇</p>
      <div v-for="(it, i) in items" :key="it.uid || it.blogOid" class="card" style="padding:16px 20px;margin-bottom:12px">
        <NuxtLink :to="`/info/${it.blogOid}`" style="color:var(--ink);font-size:17px">
          {{ i + 1 }}. {{ it.blogTitle || it.title }}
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
