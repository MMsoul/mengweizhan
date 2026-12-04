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
    <template v-else>
      <section v-for="g in groups" :key="g.month" class="paper-card archive-month">
        <h2>{{ g.month }}</h2>
        <ul class="archive-list">
          <li v-for="b in g.items" :key="b.oid">
            <span class="archive-date">{{ formatDate(b.createTime) }}</span>
            <NuxtLink :to="`/info/${b.oid}`">{{ b.blogTitle }}</NuxtLink>
          </li>
        </ul>
      </section>
      <div v-if="hasMore" class="archive-more">
        <button class="btn btn-ghost" @click="loadMore">加载更多归档</button>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import type { BlogListItem, BlogSort, Tag } from '~/composables/useApi'
import { unpackList, useApi } from '~/composables/useApi'
import { formatDate } from '~/utils/site'

const { get } = useApi()
const sorts = ref<BlogSort[]>([])
const tags = ref<Tag[]>([])
const all = ref<BlogListItem[]>([])
const error = ref('')
const page = ref(1)
const hasMore = ref(false)
const sortCounts = ref<Record<string, number>>({})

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

async function loadPage(p: number) {
  const { items, total } = unpackList<BlogListItem>(await get('/blogs', { status: 1, page: p, size: 100 }))
  all.value.push(...items)
  hasMore.value = all.value.length < total
  for (const b of items) {
    if (b.blogSortUid) sortCounts.value[b.blogSortUid] = (sortCounts.value[b.blogSortUid] ?? 0) + 1
  }
}

try {
  const [s, t] = await Promise.all([
    get<any>('/sorts').then(r => unpackList<BlogSort>(r).items).catch(() => []),
    get<any>('/tags').then(r => unpackList<Tag>(r).items).catch(() => []),
  ])
  sorts.value = s
  tags.value = t
  await loadPage(1)
} catch (e: any) {
  error.value = '归档暂时加载不出来：' + (e?.data?.message || e?.message || '后端服务不可用')
}

async function loadMore() { page.value += 1; await loadPage(page.value) }
</script>
