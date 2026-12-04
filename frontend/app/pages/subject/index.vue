<template>
  <div class="subpage-wrap">
    <div class="page-intro">
      <h1>精选专栏</h1>
      <p class="muted">按专题系统梳理，顺着目录读更容易串成体系。</p>
    </div>
    <div v-if="error" class="error-box">{{ error }}</div>
    <div v-else class="subject-grid">
      <NuxtLink v-for="s in subjects" :key="s.uid" :to="`/subject/${s.uid}`" class="paper-card subject-card">
        <div class="subject-cover" :style="{ background: gradientOf(s) }">
          <img v-if="coverUrl(s)" :src="coverUrl(s)" :alt="s.subjectName" loading="lazy" @error="hideImg">
        </div>
        <div class="subject-card-body">
          <h2>{{ s.subjectName }}</h2>
          <p v-if="s.summary" class="muted subject-summary">{{ s.summary }}</p>
          <p class="subject-meta">作者 伟伟 · {{ s.itemsCount ?? '—' }} 篇</p>
        </div>
      </NuxtLink>
    </div>
    <p v-if="!subjects.length && !error" class="muted">暂无专栏。</p>
  </div>
</template>

<script setup lang="ts">
import type { Subject } from '~/composables/useApi'
import { unpackList, useApi } from '~/composables/useApi'
import { resolveSubjectCover, subjectGradient } from '~/utils/subjectCovers'

const { get } = useApi()
const subjects = ref<Subject[]>([])
const error = ref('')

/** 封面图 URL；没有则只显示底下的渐变 */
function coverUrl(s: Subject) {
  return resolveSubjectCover(s)
}

/** 按专栏名取色的渐变：封面缺失或加载失败时兜底，不再留白 */
function gradientOf(s: Subject) {
  return subjectGradient(s.subjectName)
}

/** 图片 404 等加载失败时隐藏 img，露出底下的渐变 */
function hideImg(e: Event) {
  ;(e.target as HTMLImageElement).style.display = 'none'
}

try {
  const { items } = unpackList<Subject>(await get('/subjects'))
  subjects.value = items
  // 篇数由后端列表返回的 itemsCount 提供（只计已发布文章），缺失时展示“—”
} catch (e: any) {
  error.value = '专栏暂时加载不出来：' + (e?.data?.message || e?.message || '后端服务不可用')
}
</script>
