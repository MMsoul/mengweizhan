<template>
  <div class="home-page">
    <h1 class="sr-only">梦伟栈 — 共同学习 · 乐于分享 · 拥抱开源</h1>

    <div class="home-wrap">
      <!-- 首屏严格 8:4 对齐双拼：左完整水墨画框（点画换天色），右站长名片等高并排 -->
      <section v-if="isDefaultHomeView" class="hero-bento" aria-label="站点画卷与站长简介">
        <HeroBanner />
        <div class="paper-card widget profile hero-profile">
          <div>
            <div class="profile-top">
              <img class="profile-avatar" :src="'/avatar.png'" alt="站长头像">
              <div>
                <strong>伟伟爱编程</strong>
                <p>梦伟栈站长 · Java 后端</p>
              </div>
            </div>
            <p class="profile-bio">{{ summary || '共同学习 · 乐于分享 · 拥抱开源。写 Java 后端与 MySQL 原理，折腾好用的 AI 工具，也记点踩坑日记与随笔。' }}</p>
          </div>
          <div>
            <div class="profile-stats">
              <span><b>{{ sideLoaded ? (totalAll || total) : '–' }}</b> 文章</span>
              <span><b>{{ sideLoaded ? totalReads.toLocaleString('en-US') : '–' }}</b> 阅读</span>
              <span><b>{{ sideLoaded ? totalQuestions : '–' }}</b> 问答</span>
            </div>
            <div class="profile-actions">
              <NuxtLink to="/question" class="profile-btn-primary">去问答区聊聊</NuxtLink>
              <button type="button" class="profile-btn-ghost" @click="toggleTheme">换个天色</button>
            </div>
          </div>
        </div>
      </section>

      <div class="home-grid">
        <section class="feed-col">
          <div class="section-head">
            <div class="section-head-left">
              <h2>{{ keyword ? `搜索「${keyword}」` : '近期文章' }}</h2>
              <span class="section-count">共 {{ listReady ? total : '–' }} 篇</span>
              <button v-if="activeTag || keyword" type="button" class="clear-filter-btn" @click="clearAllFilters">
                {{ activeTag ? `标签：${activeTagName} ✕` : '清除搜索 ✕' }}
              </button>
            </div>
            <div class="view-switch" role="group" aria-label="列表布局切换">
              <button type="button" :class="{ active: viewMode === 'list' }" @click="setViewMode('list')">图文列表</button>
              <button type="button" :class="{ active: viewMode === 'grid' }" @click="setViewMode('grid')">双列卡片</button>
            </div>
          </div>

          <div class="chips" role="tablist" aria-label="文章分类筛选">
            <button class="chip" :class="{ active: !activeSort && !activeTag }" @click="filterSort('')">全部</button>
            <button
              v-for="s in visibleSorts"
              :key="s.uid"
              class="chip"
              :class="{ active: activeSort === s.uid }"
              @click="filterSort(s.uid)"
            >
              {{ s.sortName }}
            </button>
          </div>

          <div v-if="error" class="error-box">{{ error }}</div>
          <template v-else>
            <div :class="viewMode === 'list' ? 'post-list' : 'post-grid'">
              <BlogCard
                v-for="(b, i) in blogs"
                :key="b.oid"
                :blog="b"
                :sort-name="sortNameOf(b.blogSortUid)"
                :sort-uid="b.blogSortUid"
                :tag-names="tagNamesOf(b)"
                :index="i"
                :layout="viewMode"
              />
            </div>

            <div v-if="!blogs.length && listReady" class="paper-card empty-state">
              <p class="muted">没有找到符合条件的文章。</p>
              <button v-if="activeSort || activeTag || keyword" type="button" class="btn btn-ghost" @click="clearAllFilters">查看全部文章</button>
            </div>

            <div v-if="total > pageSize" class="pager">
              <button class="btn btn-ghost" :disabled="page <= 1" @click="goPage(page - 1)">上一页</button>
              <span class="muted pager-info">第 {{ page }} 页 / 共 {{ total }} 篇</span>
              <button class="btn btn-ghost" :disabled="page * pageSize >= total" @click="goPage(page + 1)">下一页</button>
            </div>
          </template>
        </section>

        <aside class="sidebar">
          <section v-if="!isDefaultHomeView" class="paper-card widget profile">
            <div class="profile-top">
              <img class="profile-avatar" :src="'/avatar.png'" alt="站长头像">
              <div>
                <strong>伟伟爱编程</strong>
                <p>梦伟栈站长 · Java 后端</p>
              </div>
            </div>
            <p class="profile-bio">{{ summary || '共同学习 · 乐于分享 · 拥抱开源。' }}</p>
            <div class="profile-actions">
              <NuxtLink to="/question" class="profile-btn-primary">去问答区聊聊</NuxtLink>
              <button type="button" class="profile-btn-ghost" @click="toggleTheme">换个天色</button>
            </div>
          </section>

          <section v-if="topSubjects.length" class="paper-card widget">
            <div class="widget-head">
              <h3>精选专栏</h3>
              <NuxtLink to="/subject" class="widget-more">全部 →</NuxtLink>
            </div>
            <div class="subject-mini-list">
              <NuxtLink v-for="s in topSubjects" :key="s.uid" :to="`/subject/${s.uid}`" class="subject-mini-item">
                <div class="subject-mini-text">
                  <strong>{{ s.subjectName }}</strong>
                  <span v-if="s.summary">{{ s.summary }}</span>
                </div>
                <span v-if="s.itemsCount != null" class="subject-mini-count">{{ s.itemsCount }} 篇</span>
              </NuxtLink>
            </div>
          </section>

          <section v-if="topClicked.length" class="paper-card widget">
            <h3>大家常看</h3>
            <ol class="click-list">
              <li v-for="(b, i) in topClicked" :key="b.oid">
                <i class="rank-num" :class="{ hot: i < 3 }">{{ zhNum(i) }}</i>
                <NuxtLink :to="`/info/${b.oid}`">{{ b.blogTitle }}</NuxtLink>
                <span class="rank-reads">{{ b.clickCount ?? 0 }}</span>
              </li>
            </ol>
          </section>

          <section v-if="tags.length" class="paper-card widget">
            <h3>热门标签</h3>
            <div class="tag-cloud">
              <button
                v-for="t in tags"
                :key="t.uid"
                type="button"
                class="tag tag-btn"
                :class="{ active: activeTag === t.uid }"
                @click="filterTag(t.uid)"
              >
                {{ t.content }}
              </button>
            </div>
          </section>

          <section v-if="topQuestions.length" class="paper-card widget">
            <div class="widget-head">
              <h3>最新问答</h3>
              <NuxtLink to="/question" class="widget-more">全部 →</NuxtLink>
            </div>
            <ul class="simple-link-list">
              <li v-for="q in topQuestions" :key="q.uid">
                <NuxtLink :to="`/question/${q.oid ?? q.uid}`">{{ q.title }}</NuxtLink>
              </li>
            </ul>
          </section>

          <section v-if="authorRank.length > 1" class="paper-card widget">
            <h3>作者排行</h3>
            <ol class="rank-list">
              <li v-for="(a, i) in authorRank" :key="a.name">
                <i class="rank-num" :class="{ hot: i < 3 }">{{ zhNum(i) }}</i>
                <span>{{ a.name }}</span>
                <span class="rank-reads">{{ a.count }} 篇</span>
              </li>
            </ol>
          </section>

          <section v-if="links.length" class="paper-card widget">
            <h3>友情链接</h3>
            <div class="tag-cloud">
              <a v-for="l in links" :key="l.uid" :href="l.url" target="_blank" rel="noopener" class="tag">{{ l.title }}</a>
            </div>
          </section>
        </aside>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { BlogListItem, BlogSort, Question, Subject, Tag } from '~/composables/useApi'
import { unpackList, useApi } from '~/composables/useApi'

const { get } = useApi()
const { load, summary } = useSiteSettings()
const { toggleTheme } = useTheme()
const route = useRoute()

const pageSize = 15
const page = ref(1)
const keyword = ref(String(route.query.keyword || ''))
const activeSort = ref(String(route.query.sortUid || ''))
const activeTag = ref(String(route.query.tagUid || ''))
const viewMode = ref<'list' | 'grid'>('list')
const blogs = ref<BlogListItem[]>([])
const total = ref(0)
const totalAll = ref(0)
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

const topSubjects = computed(() => subjects.value.slice(0, 4))
const isDefaultHomeView = computed(() => page.value === 1 && !activeSort.value && !activeTag.value && !keyword.value.trim())
const activeTagName = computed(() => tags.value.find(t => t.uid === activeTag.value)?.content || '标签')

const ZH_NUMS = ['一', '二', '三', '四', '五', '六', '七', '八', '九', '十']
function zhNum(i: number) { return ZH_NUMS[i] || String(i + 1) }

function setViewMode(mode: 'list' | 'grid') {
  viewMode.value = mode
  if (import.meta.client) {
    try { localStorage.setItem('mwz_view_mode', mode) } catch {}
  }
}

onMounted(() => {
  try {
    const saved = localStorage.getItem('mwz_view_mode')
    if (saved === 'list' || saved === 'grid') viewMode.value = saved
  } catch {}
})

async function loadList() {
  try {
    const query: Record<string, any> = { status: 1, page: page.value, size: pageSize }
    if (activeSort.value) query.sortUid = activeSort.value
    if (activeTag.value) query.tagUid = activeTag.value
    if (keyword.value.trim()) query.keyword = keyword.value.trim()
    const { items, total: t } = unpackList<BlogListItem>(await get('/blogs', query))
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
  const [sortsR, tagsR, subjectsR, questionsR, blogsR, settingsR] = await Promise.allSettled([
    get('/sorts'),
    get('/tags'),
    get('/subjects'),
    get('/questions', { page: 1, size: 5 }),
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
      const { items, total: t } = unpackList<BlogListItem>(blogsR.value)
      totalAll.value = t || items.length
      const counts = new Map<string, number>()
      for (const b of items) counts.set(b.blogSortUid || '', (counts.get(b.blogSortUid || '') ?? 0) + 1)
      sortCounts.value = Object.fromEntries(counts)
      totalReads.value = items.reduce((sum, b) => sum + (b.clickCount ?? 0), 0)
      topClicked.value = [...items].sort((a, b) => (b.clickCount ?? 0) - (a.clickCount ?? 0)).slice(0, 6)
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
function filterTag(uid: string) { activeTag.value = activeTag.value === uid ? '' : uid; page.value = 1; loadList() }
function clearAllFilters() {
  activeSort.value = ''
  activeTag.value = ''
  keyword.value = ''
  page.value = 1
  navigateTo({ path: '/' })
  loadList()
}
function goPage(p: number) {
  page.value = p
  loadList()
  if (import.meta.client) window.scrollTo({ top: 160, behavior: 'smooth' })
}

// 顶栏/Hero 搜索跳回首页时（/?keyword=...），跟随路由参数重新查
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
