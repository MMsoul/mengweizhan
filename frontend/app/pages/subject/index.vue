<template>
  <div class="subpage-wrap">
    <div class="page-intro">
      <h1>精选专栏</h1>
      <p class="muted">按专题系统梳理，顺着目录读更容易串成体系。</p>
    </div>
    <div v-if="error" class="error-box">{{ error }}</div>
    <div v-else-if="loading && !subjects.length" class="subject-grid" aria-busy="true">
      <div v-for="n in 6" :key="n" class="paper-card subject-card">
        <div class="skel" style="height: 146px; border-radius: 0" />
        <div class="subject-card-body">
          <span class="skel skel-title" style="width: 65%" />
          <span class="skel skel-line" />
          <span class="skel skel-sm" style="width: 40%; margin-top: auto" />
        </div>
      </div>
    </div>
    <div v-else class="subject-grid">
      <NuxtLink
        v-for="s in subjects"
        :key="s.uid"
        :to="`/subject/${s.uid}`"
        class="paper-card subject-card"
        @mouseenter="prefetchSubject(s.uid)"
        @focus="prefetchSubject(s.uid)"
      >
        <div class="subject-cover" :style="{ background: gradientOf(s) }">
          <img v-if="coverUrl(s)" :src="coverUrl(s)" :alt="s.subjectName" loading="lazy" decoding="async" @error="hideImg">
          <div class="subject-cover-fallback">
            <span class="cover-fallback-sort">精选专栏</span>
            <strong class="cover-fallback-title">{{ s.subjectName }}</strong>
          </div>
        </div>
        <div class="subject-card-body">
          <h2>{{ s.subjectName }}</h2>
          <p class="muted subject-summary">{{ s.summary || '按专题系统整理的系列文章合集。' }}</p>
          <p class="subject-meta">作者 伟伟 · {{ s.itemsCount ?? '—' }} 篇</p>
        </div>
      </NuxtLink>
    </div>
    <p v-if="!subjects.length && !error && !loading" class="muted">暂无专栏。</p>
  </div>
</template>

<script setup lang="ts">
import type { Subject } from '~/composables/useApi'
import { resolveAssetUrl } from '~/utils/assets'
import { resolveSubjectCover, subjectGradient } from '~/utils/subjectCovers'

const config = useRuntimeConfig()
const { subjects, ensureSubjects, prefetchSubject } = useBlogStore()
const error = ref('')
const loading = ref(false)

/** 封面图 URL；没有则显示底下的诗意渐变与专栏题签 */
function coverUrl(s: Subject) {
  return resolveAssetUrl(resolveSubjectCover(s), String(config.public.assetBase || ''))
}

function gradientOf(s: Subject) {
  return subjectGradient(s.subjectName)
}

function hideImg(e: Event) {
  ;(e.target as HTMLImageElement).style.display = 'none'
}

const { error: loadErr } = await useAsyncData(
  'subjects-list',
  () => ensureSubjects(),
  {
    lazy: import.meta.client,
    getCachedData: (key, nuxtApp) =>
      (subjects.value.length ? subjects.value : (nuxtApp.isHydrating ? nuxtApp.payload.data[key] : undefined)),
  },
)

if (!subjects.value.length && import.meta.client && !loadErr.value) {
  loading.value = true
}

watch(subjects, (val) => {
  if (val.length) loading.value = false
})

watch(loadErr, (e: any) => {
  if (!e) return
  loading.value = false
  error.value = '专栏暂时加载不出来：' + (e?.data?.message || e?.message || '后端服务不可用')
}, { immediate: true })
</script>
