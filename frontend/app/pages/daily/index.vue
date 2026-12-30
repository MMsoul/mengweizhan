<template>
  <div class="wrap">
    <div class="article-page daily-page">
      <div class="page-intro">
        <h1>AI 日报</h1>
        <p class="muted">每天 3 分钟，只看对开发者有用的 AI 动态——后端工程师视角的情报过滤。</p>
      </div>

      <div v-if="loading && !latest" class="article-skeleton" aria-busy="true">
        <span class="skel skel-sm" style="width: 120px" />
        <span class="skel skel-h1" />
        <span class="skel skel-line" />
        <span class="skel skel-line" style="width: 82%" />
        <span class="skel skel-block" />
      </div>

      <div v-else-if="!latest" class="paper-card daily-empty">
        <p>日报还在路上，第一期马上就来。</p>
        <p class="muted">先看看 <NuxtLink to="/subject">专栏</NuxtLink> 里的深度文章吧。</p>
      </div>

      <template v-else>
        <NuxtLink
          :to="`/info/${latest.oid}`"
          class="paper-card daily-latest-card"
          @mouseenter="prefetchBlog(latest.oid)"
          @mouseleave="cancelPrefetchBlog(latest.oid)"
        >
          <span class="daily-latest-label">最新一期 · {{ latestParsed.dateLabel }}</span>
          <h2 class="daily-latest-title">{{ latestParsed.fullHeadline }}</h2>
          <ul v-if="summaryPoints.length" class="daily-latest-points">
            <li v-for="(point, i) in summaryPoints" :key="i">{{ point }}</li>
          </ul>
          <span class="daily-latest-more">阅读全文 →</span>
        </NuxtLink>

        <WechatCard variant="wide" />

        <section v-if="archive.length" class="daily-archive">
          <h2>往期日报</h2>
          <div class="chapter-list">
            <NuxtLink
              v-for="it in archive"
              :key="it.oid"
              :to="`/info/${it.oid}`"
              class="paper-card chapter-item"
              @mouseenter="prefetchBlog(it.oid)"
              @mouseleave="cancelPrefetchBlog(it.oid)"
            >
              <span class="daily-archive-date">{{ it.dateLabel || it.date }}</span>
              <span class="chapter-title">{{ it.headline }}</span>
              <span class="chapter-arrow" aria-hidden="true">→</span>
            </NuxtLink>
          </div>
        </section>
      </template>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { BlogDetail } from '~/composables/useApi'
import { AI_DAILY_SUBJECT_UID, parseDailyTitle } from '~/utils/aiDaily'

useSeoMeta({
  title: 'AI 日报 - 梦伟栈',
  description: '梦伟栈 AI 日报：每天 3 分钟，后端工程师视角过滤 AI 动态，模型发布、编程工具与行业变化。',
  ogTitle: 'AI 日报 - 梦伟栈',
  ogDescription: '每天 3 分钟，只看对开发者有用的 AI 动态。',
  ogType: 'website',
  ogUrl: 'https://www.mengweizhan.com/daily',
})

const { fetchSubjectDetail, fetchBlogDetail, prefetchBlog, cancelPrefetchBlog } = useBlogStore()

interface DailyArchiveItem {
  oid: number
  date: string
  dateLabel: string
  headline: string
}

interface DailyLatest {
  oid: number
  blogTitle: string
  blogSummary: string
}

interface DailyPageData {
  latest: DailyLatest | null
  archive: DailyArchiveItem[]
}

async function loadDaily(): Promise<DailyPageData> {
  try {
    const detail = await fetchSubjectDetail(AI_DAILY_SUBJECT_UID)
    const items = (detail.items ?? [])
      .filter(it => Number(it.blogOid) > 0 && (it.title || it.blogTitle))
      .sort((a, b) => Number(b.blogOid) - Number(a.blogOid))
    if (!items.length) return { latest: null, archive: [] }

    const archive = items.slice(1).map((it) => {
      const parsed = parseDailyTitle(String(it.title || it.blogTitle))
      return {
        oid: Number(it.blogOid),
        date: parsed.date,
        dateLabel: parsed.dateLabel,
        headline: parsed.fullHeadline,
      }
    })

    const latestOid = Number(items[0].blogOid)
    let summary = ''
    try {
      const blog: BlogDetail = await fetchBlogDetail(latestOid)
      summary = blog.blogSummary || ''
    }
    catch {
      summary = ''
    }
    return {
      latest: {
        oid: latestOid,
        blogTitle: String(items[0].title || items[0].blogTitle),
        blogSummary: summary,
      },
      archive,
    }
  }
  catch {
    return { latest: null, archive: [] }
  }
}

const loading = ref(false)
const pageData = ref<DailyPageData>({ latest: null, archive: [] })

const { data } = await useAsyncData<DailyPageData>('ai-daily-page', loadDaily, {
  lazy: import.meta.client,
  getCachedData: (key, nuxtApp) => (nuxtApp.isHydrating ? nuxtApp.payload.data[key] : undefined),
})

if (data.value) {
  pageData.value = data.value
}
else if (import.meta.client) {
  loading.value = true
}

watch(data, (val) => {
  if (!val) return
  pageData.value = val
  loading.value = false
})

const latest = computed(() => pageData.value.latest)
const archive = computed(() => pageData.value.archive)
const latestParsed = computed(() => parseDailyTitle(latest.value?.blogTitle || ''))
const summaryPoints = computed(() =>
  (latest.value?.blogSummary || '')
    .split(/[；;]/)
    .map(s => s.trim())
    .filter(Boolean),
)
</script>
