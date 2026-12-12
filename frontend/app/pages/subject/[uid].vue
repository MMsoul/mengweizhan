<template>
  <div class="subpage-wrap narrow">
    <div v-if="error" class="error-box">{{ error }}</div>
    <div v-else-if="loading && !subject" class="archive-skeleton" aria-busy="true">
      <span class="skel skel-sm" style="width: 110px; margin-bottom: 14px" />
      <span class="skel skel-h1" style="width: 55%" />
      <span class="skel skel-line short" style="margin-bottom: 24px" />
      <div v-for="n in 5" :key="n" class="paper-card chapter-item">
        <span class="skel skel-line" style="margin: 0; width: 70%" />
      </div>
    </div>
    <template v-else-if="subject">
      <div class="page-intro">
        <NuxtLink to="/subject" class="back-link" @mouseenter="prefetchNav('/subject')">← 返回全部专栏</NuxtLink>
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
          @mouseenter="it.blogOid && prefetchBlog(it.blogOid)"
          @mouseleave="it.blogOid && cancelPrefetchBlog(it.blogOid)"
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

const route = useRoute()
const uid = computed(() => String(route.params.uid || ''))
const {
  getCachedSubjectDetail,
  seedSubjectDetail,
  fetchSubjectDetail,
  prefetchBlog,
  cancelPrefetchBlog,
  prefetchNav,
} = useBlogStore()

const subject = ref<Subject | null>(null)
const items = ref<SubjectBlogItem[]>([])
const error = ref('')
const loading = ref(false)

const currentUid = uid.value
const { data, error: fetchErr } = await useAsyncData(
  `subject-detail-${currentUid}`,
  () => fetchSubjectDetail(currentUid),
  {
    lazy: import.meta.client,
    getCachedData: (key, nuxtApp) =>
      getCachedSubjectDetail(currentUid) ?? (nuxtApp.isHydrating ? nuxtApp.payload.data[key] : undefined),
  },
)

if (fetchErr.value) {
  const e: any = fetchErr.value
  if (e?.statusCode === 404 || e?.status === 404) {
    throw createError({ statusCode: 404, statusMessage: '没有找到这个专栏' })
  }
  error.value = '专栏暂时加载不出来：' + (e?.data?.message || e?.message || '后端服务不可用')
} else if (data.value) {
  subject.value = data.value.subject
  items.value = data.value.items ?? []
  seedSubjectDetail(currentUid, data.value)
} else if (import.meta.client) {
  loading.value = true
}

watch(data, (val) => {
  if (!val) return
  subject.value = val.subject
  items.value = val.items ?? []
  loading.value = false
  error.value = ''
  seedSubjectDetail(uid.value, val)
})

watch(fetchErr, (err: any) => {
  if (!err) return
  loading.value = false
  if (err?.statusCode === 404 || err?.status === 404) {
    showError(createError({ statusCode: 404, statusMessage: '没有找到这个专栏' }))
    return
  }
  error.value = '专栏暂时加载不出来：' + (err?.data?.message || err?.message || '后端服务不可用')
})
</script>
