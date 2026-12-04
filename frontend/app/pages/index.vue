<template>
  <div class="wrap">
    <HeroBanner :article-count="total" :read-count="totalReads" :question-count="totalQuestions" :ready="sideLoaded" />
    <div class="home-grid">
      <main>
        <div class="section-head">
          <h2>发现</h2>
          <span>共 {{ listReady ? total : '–' }} 篇</span>
        </div>
        <div class="chips">
          <button class="chip" :class="{ active: !activeSort }" @click="filterSort('')">全部</button>
          <button v-for="s in visibleSorts" :key="s.uid" class="chip" :class="{ active: activeSort === s.uid }" @click="filterSort(s.uid)">{{ s.sortName }}</button>
        </div>
        <div v-if="error" class="error-box">{{ error }}</div>
        <template v-else>
          <div class="post-grid">
            <BlogCard v-for="(b, i) in blogs" :key="b.oid" :blog="b" :sort-name="sortNameOf(b.blogSortUid)" :sort-uid="b.blogSortUid" :tag-names="tagNamesOf(b)" :index="i" layout="grid" />
          </div>
          <p v-if="!blogs.length" class="muted">没有找到文章。</p>
          <div v-if="total > pageSize" class="pager">
            <button class="btn btn-ghost" :disabled="page <= 1" @click="goPage(page - 1)">上一页</button>
            <span class="muted" style="align-self:center">第 {{ page }} 页 / 共 {{ total }} 篇</span>
            <button class="btn btn-ghost" :disabled="page * pageSize >= total" @click="goPage(page + 1)">下一页</button>
          </div>
        </template>
      </main>
      <aside class="sidebar">
        <section class="widget checkin">
          <h3>每日签到</h3>
          <button class="checkin-btn" type="button">📅 今日签到</button>
        </section>
        <section class="widget profile">
          <div class="profile-top">
            <img class="profile-avatar" src="/avatar.png" alt="站长头像">
            <div>
              <strong>伟伟爱编程</strong>
              <p>梦伟栈站长 · Java 后端</p>
            </div>
          </div>
          <p class="profile-bio">{{ summary }}</p>
          <div class="profile-stats">
            <span><b>{{ total }}</b>文章</span>
            <span><b>{{ totalReads }}</b>阅读</span>
            <span><b>{{ totalQuestions }}</b>问答</span>
          </div>
        </section>
        <section class="widget">
          <h3>热门标签</h3>
          <span v-for="t in tags" :key="t.uid" class="tag" style="margin:0 6px 6px 0;cursor:pointer" @click="filterTag(t.uid)">{{ t.content }}</span>
        </section>
        <section class="widget">
          <h3>热门专栏</h3>
          <p v-for="s in topSubjects" :key="s.uid"><NuxtLink :to="`/subject/${s.uid}`">{{ s.subjectName }}</NuxtLink></p>
        </section>
        <section class="widget">
          <h3>热门问答</h3>
          <p v-for="q in topQuestions" :key="q.uid"><NuxtLink :to="`/question/${q.oid ?? q.uid}`">{{ q.title }}</NuxtLink></p>
        </section>
        <section v-if="authorRank.length" class="widget">
          <h3>作者排行</h3>
          <ol class="rank-list">
            <li v-for="(a, i) in authorRank" :key="a.name">
              <i class="rank-num" :class="{ hot: i < 3 }">{{ i + 1 }}</i>
              <span>{{ a.name }}</span>
              <span class="rank-reads">{{ a.count }} 篇</span>
            </li>
          </ol>
        </section>
        <section class="widget">
          <h3>点击排行</h3>
          <ol class="click-list">
            <li v-for="(b, i) in topClicked" :key="b.oid">
              <i class="rank-num" :class="{ hot: i < 3 }">{{ i + 1 }}</i>
              <NuxtLink :to="`/info/${b.oid}`">{{ b.blogTitle }}</NuxtLink>
              <span class="rank-reads">{{ b.clickCount ?? 0 }}</span>
            </li>
          </ol>
        </section>
        <section class="widget" v-if="links.length">
          <h3>友情链接</h3>
          <p v-for="l in links" :key="l.uid"><a :href="l.url" target="_blank" rel="noopener">{{ l.title }}</a></p>
        </section>
      </aside>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { BlogListItem, BlogSort, Question, Subject, Tag } from '~/composables/useApi'
import { unpackList, useApi } from '~/composables/useApi'

const { get } = useApi()
const { load, summary } = useSiteSettings()
const route = useRoute()

const pageSize = 15
const page = ref(1)
const keyword = ref(String(route.query.keyword || ''))
const activeSort = ref(String(route.query.sortUid || ''))
const activeTag = ref(String(route.query.tagUid || ''))
const blogs = ref<BlogListItem[]>([])
const total = ref(0)
const totalReads = ref(0)
const totalQuestions = ref(0)
const authorRank = ref<{ name: string; count: number }[]>([])
const sorts = ref<BlogSort[]>([])
// 各分类已发布文章数（由 loadSide 的 size=200 全量列表汇总；项 23：0 篇的分类不在 pill 里显示）
const sortCounts = ref<Record<string, number>>({})
const visibleSorts = computed(() => sideLoaded.value ? sorts.value.filter(s => (sortCounts.value[s.uid] ?? 0) > 0 || activeSort.value === s.uid) : sorts.value)
const tags = ref<Tag[]>([])
const subjects = ref<Subject[]>([])
const topQuestions = ref<Question[]>([])
const topClicked = ref<BlogListItem[]>([])
const links = ref<{ uid: string; title: string; url: string }[]>([])
const error = ref('')
// 加载完成标志：Hero 统计与“共 X 篇”在数据回来前显示 “–”，不先闪 0（项 20）
const sideLoaded = ref(false)
const listReady = ref(false)

const topSubjects = computed(() => subjects.value.slice(0, 5))

async function loadList() {
  try {
    // 后端分页 + 后端搜索：主列表不照搬“先拉 100 篇再客户端算”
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
  } finally {
    listReady.value = true
  }
}

async function loadSide() {
  // 项 20：原来 6 个 await 串行，改成并行；每路独立容错，
  // 一路失败不拖垮其余（Promise.allSettled + 逐项取值）。
  const [sortsR, tagsR, subjectsR, questionsR, blogsR, settingsR] = await Promise.allSettled([
    get('/sorts'),
    get('/tags'),
    get('/subjects'),
    get('/questions', { page: 1, size: 5 }),
    // 聚合数据（Hero 统计、作者排行、点击排行）后端没有聚合接口，
    // 用一次 size=200 的列表请求汇总；站内现有 157 篇，超过 200 篇后需改后端聚合接口。
    get('/blogs', { status: 1, page: 1, size: 200 }),
    get<any>('/settings'),
  ])
  try {
    if (sortsR.status === 'fulfilled') sorts.value = unpackList<BlogSort>(sortsR.value).items
    if (tagsR.status === 'fulfilled') tags.value = unpackList<Tag>(tagsR.value).items
    if (subjectsR.status === 'fulfilled') subjects.value = unpackList<Subject>(subjectsR.value).items
    if (questionsR.status === 'fulfilled') {
      const { items, total: t } = unpackList<Question>(questionsR.value)
      topQuestions.value = items
      totalQuestions.value = t
    }
    if (blogsR.status === 'fulfilled') {
      const { items } = unpackList<BlogListItem>(blogsR.value)
      const counts = new Map<string, number>()
      for (const b of items) counts.set(b.blogSortUid || '', (counts.get(b.blogSortUid || '') ?? 0) + 1)
      sortCounts.value = Object.fromEntries(counts)
      totalReads.value = items.reduce((sum, b) => sum + (b.clickCount ?? 0), 0)
      topClicked.value = [...items].sort((a, b) => (b.clickCount ?? 0) - (a.clickCount ?? 0)).slice(0, 8)
      const byAuthor = new Map<string, number>()
      for (const b of items) byAuthor.set(b.author || '伟伟', (byAuthor.get(b.author || '伟伟') ?? 0) + 1)
      authorRank.value = [...byAuthor.entries()]
        .map(([name, count]) => ({ name, count }))
        .sort((a, b) => b.count - a.count)
        .slice(0, 5)
    }
    if (settingsR.status === 'fulfilled') links.value = (settingsR.value as any)?.links ?? []
  } finally {
    sideLoaded.value = true
  }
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

// 顶栏搜索跳回首页时（/?keyword=...），跟随路由参数重新查
watch(() => route.query, (q) => {
  keyword.value = String(q.keyword || '')
  activeTag.value = String(q.tagUid || '')
  activeSort.value = String(q.sortUid || '')
  page.value = 1
  loadList()
})

await load()
await Promise.all([loadList(), loadSide()])
</script>
