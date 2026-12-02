<template>
  <div class="container">
    <div class="home-grid">
      <main>
        <div class="search-box">
          <input v-model="keyword" placeholder="搜索文章标题或摘要…" @keyup.enter="doSearch">
          <button class="btn" @click="doSearch">搜索</button>
        </div>
        <div class="chips">
          <button class="chip" :class="{ active: !activeSort }" @click="filterSort('')">全部</button>
          <button v-for="s in sorts" :key="s.uid" class="chip" :class="{ active: activeSort === s.uid }" @click="filterSort(s.uid)">{{ s.sortName }}</button>
        </div>
        <div v-if="error" class="error-box">{{ error }}</div>
        <template v-else>
          <BlogCard v-for="b in blogs" :key="b.oid" :blog="b" :sort-name="sortNameOf(b.blogSortUid)" :tag-names="tagNamesOf(b)" />
          <p v-if="!blogs.length" class="muted">没有找到文章。</p>
          <div v-if="total > pageSize" style="display:flex;gap:8px;justify-content:center;margin:20px 0">
            <button class="btn btn-ghost" :disabled="page <= 1" @click="goPage(page - 1)">上一页</button>
            <span class="muted" style="align-self:center">第 {{ page }} 页 / 共 {{ total }} 篇</span>
            <button class="btn btn-ghost" :disabled="page * pageSize >= total" @click="goPage(page + 1)">下一页</button>
          </div>
        </template>
      </main>
      <aside class="sidebar">
        <div class="card">
          <h3>伟伟爱编程</h3>
          <p class="muted" style="font-size:14px;line-height:1.7">{{ summary }}</p>
          <p class="muted" style="font-size:13px">{{ slogan }}</p>
        </div>
        <div class="card">
          <h3>热门标签</h3>
          <span v-for="t in tags" :key="t.uid" class="tag" style="margin:0 6px 6px 0;cursor:pointer" @click="filterTag(t.uid)">{{ t.content }}</span>
        </div>
        <div class="card">
          <h3>热门专栏</h3>
          <p v-for="s in topSubjects" :key="s.uid"><NuxtLink :to="`/subject/${s.uid}`">{{ s.subjectName }}</NuxtLink></p>
        </div>
        <div class="card">
          <h3>热门问答</h3>
          <p v-for="q in topQuestions" :key="q.uid"><NuxtLink :to="`/question/${q.oid ?? q.uid}`">{{ q.title }}</NuxtLink></p>
        </div>
        <div class="card">
          <h3>点击排行</h3>
          <p v-for="(b, i) in topClicked" :key="b.oid">{{ i + 1 }}. <NuxtLink :to="`/info/${b.oid}`">{{ b.blogTitle }}</NuxtLink></p>
        </div>
        <div class="card" v-if="links.length">
          <h3>友情链接</h3>
          <p v-for="l in links" :key="l.uid"><a :href="l.url" target="_blank" rel="noopener">{{ l.title }}</a></p>
        </div>
      </aside>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { BlogListItem, BlogSort, Question, Subject, Tag } from '~/composables/useApi'
import { unpackList, useApi } from '~/composables/useApi'

const { get } = useApi()
const { load, summary, slogan } = useSiteSettings()
const route = useRoute()

const pageSize = 15
const page = ref(1)
const keyword = ref('')
const activeSort = ref('')
const activeTag = ref('')
const blogs = ref<BlogListItem[]>([])
const total = ref(0)
const sorts = ref<BlogSort[]>([])
const tags = ref<Tag[]>([])
const subjects = ref<Subject[]>([])
const topQuestions = ref<Question[]>([])
const topClicked = ref<BlogListItem[]>([])
const links = ref<{ uid: string; title: string; url: string }[]>([])
const error = ref('')

const topSubjects = computed(() => subjects.value.slice(0, 5))

async function loadList() {
  try {
    // 后端分页 + 后端搜索：不照搬“先拉 100 篇再客户端算”
    const query: Record<string, any> = { status: 1, page: page.value, size: pageSize }
    if (activeSort.value) query.sortUid = activeSort.value
    if (activeTag.value) query.tagUid = activeTag.value
    if (keyword.value.trim()) query.keyword = keyword.value.trim()
    const { items, total: t } = unpackList<BlogListItem>(await get(`/blogs`, query))
    blogs.value = items
    total.value = t
    error.value = ''
  } catch (e: any) {
    error.value = '文章列表暂时加载不出来：' + (e?.data?.message || e?.message || '后端服务不可用')
  }
}

async function loadSide() {
  try { const { items } = unpackList<BlogSort>(await get('/sorts')); sorts.value = items } catch { /* 忽略 */ }
  try { const { items } = unpackList<Tag>(await get('/tags')); tags.value = items } catch { /* 忽略 */ }
  try { const { items } = unpackList<Subject>(await get('/subjects')); subjects.value = items } catch { /* 忽略 */ }
  try { const { items } = unpackList<Question>(await get('/questions', { page: 1, size: 5 })); topQuestions.value = items } catch { /* 忽略 */ }
  try {
    const { items } = unpackList<BlogListItem>(await get('/blogs', { status: 1, page: 1, size: 15 }))
    topClicked.value = [...items].sort((a, b) => (b.clickCount ?? 0) - (a.clickCount ?? 0)).slice(0, 8)
  } catch { /* 忽略 */ }
  try { const s = await get<any>('/settings'); links.value = s?.links ?? [] } catch { /* 忽略 */ }
}

function sortNameOf(uid?: string) { return sorts.value.find(s => s.uid === uid)?.sortName }
function tagNamesOf(b: BlogListItem) {
  if (b.tagNames?.length) return b.tagNames
  if (!b.tagUid) return []
  return tags.value.filter(t => b.tagUid!.split(',').includes(t.uid)).map(t => t.content)
}
function filterSort(uid: string) { activeSort.value = uid; activeTag.value = ''; page.value = 1; loadList() }
function filterTag(uid: string) { activeTag.value = uid; page.value = 1; loadList() }
function goPage(p: number) { page.value = p; loadList() }
function doSearch() { page.value = 1; loadList() }

await load()
await Promise.all([loadList(), loadSide()])
</script>
