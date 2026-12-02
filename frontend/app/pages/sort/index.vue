<template>
  <div class="container" style="padding:24px 20px">
    <h1>分类与归档</h1>
    <div class="chips">
      <span v-for="s in sorts" :key="s.uid" class="chip">{{ s.sortName }}（{{ sortCounts[s.uid] ?? 0 }}）</span>
    </div>
    <div class="chips">
      <span v-for="t in tags" :key="t.uid" class="tag">{{ t.content }}</span>
    </div>
    <div v-if="error" class="error-box">{{ error }}</div>
    <template v-else>
      <section v-for="g in groups" :key="g.month" class="card" style="padding:18px 20px;margin-bottom:16px">
        <h2 style="margin:0 0 10px;font-size:18px">{{ g.month }}</h2>
        <p v-for="b in g.items" :key="b.oid" style="margin:6px 0">
          <span class="muted">{{ formatDate(b.createTime) }}</span>
          <NuxtLink :to="`/info/${b.oid}`" style="margin-left:10px;color:var(--ink)">{{ b.blogTitle }}</NuxtLink>
        </p>
      </section>
      <div v-if="hasMore" style="text-align:center;margin:20px 0">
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
  // 后端分页拉全量归档，不照搬 size=100 客户端分组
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
