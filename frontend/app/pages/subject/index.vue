<template>
  <div class="container" style="padding:24px 20px">
    <h1>专栏</h1>
    <div v-if="error" class="error-box">{{ error }}</div>
    <div v-else style="display:grid;grid-template-columns:repeat(auto-fill,minmax(280px,1fr));gap:16px">
      <NuxtLink v-for="s in subjects" :key="s.uid" :to="`/subject/${s.uid}`" class="card" style="padding:20px;color:var(--ink)">
        <div :style="{ height: '120px', borderRadius: '8px', background: coverOf(s), marginBottom: '12px' }" />
        <h2 style="margin:0 0 8px;font-size:18px">{{ s.subjectName }}</h2>
        <p class="muted" style="font-size:14px;line-height:1.6">{{ s.summary }}</p>
        <p class="muted" style="font-size:13px">作者 伟伟 · {{ counts[s.uid] ?? '—' }} 篇</p>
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
const counts = ref<Record<string, number>>({})
const error = ref('')

function coverOf(s: Subject) {
  const url = resolveSubjectCover(s)
  return url ? `url(${url}) center/cover` : SUBJECT_COVER_FALLBACK
}

try {
  const { items } = unpackList<Subject>(await get('/subjects'))
  subjects.value = items
  // 列表页不再为每个专栏单独调详情取篇数：篇数以后端列表返回为准，缺失时展示“—”
  // （后端列表若不返回篇数，可在重建后端时补 itemsCount 字段）
} catch (e: any) {
  error.value = '专栏暂时加载不出来：' + (e?.data?.message || e?.message || '后端服务不可用')
}
</script>
