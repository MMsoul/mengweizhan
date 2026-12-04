<template>
  <div class="container" style="padding:24px 20px">
    <h1>专栏</h1>
    <div v-if="error" class="error-box">{{ error }}</div>
    <div v-else style="display:grid;grid-template-columns:repeat(auto-fill,minmax(280px,1fr));gap:16px">
      <NuxtLink v-for="s in subjects" :key="s.uid" :to="`/subject/${s.uid}`" class="card" style="padding:20px;color:var(--ink)">
        <div :style="{ height: '120px', borderRadius: '8px', background: coverOf(s), marginBottom: '12px' }" />
        <h2 style="margin:0 0 8px;font-size:18px">{{ s.subjectName }}</h2>
        <p class="muted" style="font-size:14px;line-height:1.6">{{ s.summary }}</p>
        <p class="muted" style="font-size:13px">作者 伟伟 · {{ s.itemsCount ?? '—' }} 篇</p>
      </NuxtLink>
    </div>
    <p v-if="!subjects.length && !error" class="muted">暂无专栏。</p>
  </div>
</template>

<script setup lang="ts">
import type { Subject } from '~/composables/useApi'
import { unpackList, useApi } from '~/composables/useApi'
import { SUBJECT_COVER_FALLBACK, resolveSubjectCover } from '~/utils/subjectCovers'

const { get } = useApi()
const subjects = ref<Subject[]>([])
const error = ref('')

function coverOf(s: Subject) {
  const url = resolveSubjectCover(s)
  return url ? `url(${url}) center/cover` : SUBJECT_COVER_FALLBACK
}

try {
  const { items } = unpackList<Subject>(await get('/subjects'))
  subjects.value = items
  // 篇数由后端列表返回的 itemsCount 提供（只计已发布文章），缺失时展示“—”
} catch (e: any) {
  error.value = '专栏暂时加载不出来：' + (e?.data?.message || e?.message || '后端服务不可用')
}
</script>
