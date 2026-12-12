<template>
  <div class="subpage-wrap narrow">
    <div class="page-intro">
      <h1>分类与归档</h1>
      <p class="muted">按分类、标签或时间轴翻看历年文章。</p>
    </div>

    <div class="chips">
      <NuxtLink
        v-for="s in sorts"
        :key="s.uid"
        :to="{ path: '/', query: { sortUid: s.uid } }"
        class="chip chip-link"
      >
        {{ s.sortName }}（{{ sortCounts[s.uid] ?? 0 }}）
      </NuxtLink>
    </div>

    <div v-if="tags.length" class="tag-cloud archive-tags">
      <NuxtLink
        v-for="t in tags"
        :key="t.uid"
        :to="{ path: '/', query: { tagUid: t.uid } }"
        class="tag"
      >
        {{ t.content }}
      </NuxtLink>
    </div>

    <div v-if="error" class="error-box">{{ error }}</div>
    <div v-else-if="loading && !all.length" class="archive-skeleton" aria-busy="true">
      <section v-for="n in 3" :key="n" class="paper-card archive-month">
        <span class="skel skel-title" style="width: 140px; margin-bottom: 14px" />
        <span class="skel skel-line" />
        <span class="skel skel-line" style="width: 85%" />
        <span class="skel skel-line short" />
      </section>
    </div>
    <template v-else>
      <section v-for="g in groups" :key="g.month" class="paper-card archive-month">
        <h2>{{ g.month }}</h2>
        <ul class="archive-list">
          <li v-for="b in g.items" :key="b.oid">
            <span class="archive-date">{{ formatDate(b.createTime) }}</span>
            <NuxtLink
              :to="`/info/${b.oid}`"
              @mouseenter="prefetchBlog(b.oid)"
              @mouseleave="cancelPrefetchBlog(b.oid)"
            >
              {{ b.blogTitle }}
            </NuxtLink>
          </li>
        </ul>
      </section>
      <div v-if="hasMore" class="archive-more">
        <button class="btn btn-ghost" :disabled="loadingMore" @click="loadMore">
          {{ loadingMore ? '加载中…' : '加载更多归档' }}
        </button>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import type { BlogListItem } from '~/composables/useApi'
import { formatDate } from '~/utils/site'

const {
  sorts,
  tags,
  summary,
  ensureSorts,
  ensureTags,
  ensureSummary,
  getCachedBlogList,
  seedBlogList,
  fetchBlogList,
  prefetchBlog,
  cancelPrefetchBlog,
} = useBlogStore()

const all = ref<BlogListItem[]>([])
const error = ref('')
const page = ref(1)
const hasMore = ref(false)
const loading = ref(false)
const loadingMore = ref(false)

const sortCounts = computed(() => {
  if (summary.value?.sortCounts) return summary.value.sortCounts
  const counts: Record<string, number> = {}
  for (const b of all.value) {
    if (b.blogSortUid) counts[b.blogSortUid] = (counts[b.blogSortUid] ?? 0) + 1
  }
  return counts
})

const groups = computed(() => {
  const map = new Map<string, BlogListItem[]>()
  for (const b of all.value) {
    const d = new Date(b.createTime || '')
    if (Number.isNaN(d.getTime())) continue
    const key = `${d.getFullYear()} 年 ${d.getMonth() + 1} 月`
    if (!map.has(key)) map.set(key, [])
    map.get(key)!.push(b)
  }
  return [...map.entries()].map(([month, items]) => ({ month, items }))
})

const initQuery = { page: 1, size: 100 }
const { data: initData } = await useAsyncData(
  'sort-archive-init',
  async () => {
    const [listRes] = await Promise.all([
      fetchBlogList(initQuery).catch((e: any) => ({ items: [] as BlogListItem[], total: 0, _err: e?.data?.message || e?.message || '后端服务不可用' })),
      ensureSorts().catch(() => []),
      ensureTags().catch(() => []),
      ensureSummary().catch(() => null),
    ])
    return listRes
  },
  {
    lazy: import.meta.client,
    getCachedData: (key, nuxtApp) =>
      getCachedBlogList(initQuery) ?? (nuxtApp.isHydrating ? nuxtApp.payload.data[key] : undefined),
  },
)

function applyFirstPage(val: any) {
  if (!val) return
  if (val._err) {
    error.value = '归档暂时加载不出来：' + val._err
  } else {
    all.value = [...(val.items || [])]
    hasMore.value = all.value.length < (val.total || 0)
    error.value = ''
    seedBlogList(initQuery, { items: val.items || [], total: val.total || 0 })
  }
  loading.value = false
}

if (initData.value) {
  applyFirstPage(initData.value)
} else if (import.meta.client) {
  loading.value = true
}

watch(initData, applyFirstPage)

async function loadMore() {
  if (loadingMore.value) return
  loadingMore.value = true
  try {
    page.value += 1
    const { items, total } = await fetchBlogList({ page: page.value, size: 100 })
    all.value.push(...items)
    hasMore.value = all.value.length < total
  } catch (e: any) {
    error.value = '加载更多归档失败：' + (e?.data?.message || e?.message || '后端服务不可用')
  } finally {
    loadingMore.value = false
  }
}
</script>
