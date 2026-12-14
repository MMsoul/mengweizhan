<template>
  <div class="home-page">
    <h1 class="sr-only">梦伟栈 — 共同学习 · 乐于分享 · 拥抱开源</h1>

    <div class="home-wrap">
      <!-- 首屏严格 8:4 对齐双拼：仅在关键字搜索时收起，切分类/翻页保持位置稳定不跳动 -->
      <section v-if="!isSearchView" class="hero-bento" aria-label="站点画卷与站长简介">
        <HeroBanner />
        <div class="paper-card widget profile hero-profile">
          <div>
            <div class="profile-top">
              <img class="profile-avatar" :src="'/avatar.png'" alt="站长头像" width="54" height="54" decoding="async">
              <div>
                <strong>伟伟爱编程</strong>
                <p>梦伟栈站长 · Java 后端</p>
              </div>
            </div>
            <p class="profile-bio">{{ siteSummary || '共同学习 · 乐于分享 · 拥抱开源。写 Java 后端与 MySQL 原理，折腾好用的 AI 工具，也记点踩坑日记与随笔。' }}</p>
          </div>
          <div>
            <div class="profile-stats">
              <span><b>{{ sideLoaded ? (totalAll || total) : '–' }}</b> 文章</span>
              <span><b>{{ sideLoaded ? totalReads.toLocaleString('en-US') : '–' }}</b> 阅读</span>
              <span><b>{{ sideLoaded ? subjects.length : '–' }}</b> 专栏</span>
            </div>
            <div class="profile-actions">
              <NuxtLink to="/tools" class="profile-btn-primary">开发工具箱</NuxtLink>
              <button type="button" class="profile-btn-ghost" @click="toggleTheme">换个天色</button>
            </div>
          </div>
        </div>
      </section>

      <div class="home-grid">
        <section id="feed-anchor" ref="feedAnchor" class="feed-col">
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
            <button
              class="chip"
              :class="{ active: !activeSort && !activeTag }"
              @click="filterSort('')"
              @mouseenter="prefetchSort('')"
            >
              全部
            </button>
            <button
              v-for="s in visibleSorts"
              :key="s.uid"
              class="chip"
              :class="{ active: activeSort === s.uid }"
              @click="filterSort(s.uid)"
              @mouseenter="prefetchSort(s.uid)"
            >
              {{ s.sortName }}
            </button>
          </div>

          <div v-if="error" class="error-box">{{ error }}</div>
          <template v-else>
            <!-- 首次或未命中缓存且当前无内容时显示骨架屏 -->
            <div v-if="listLoading && !blogs.length" :class="viewMode === 'list' ? 'post-list' : 'post-grid'" aria-busy="true">
              <div v-for="n in 4" :key="n" class="paper-card skeleton-card" :class="viewMode === 'list' ? 'skeleton-list-card' : 'skeleton-grid-card'">
                <div class="skeleton-lines">
                  <span class="skel skel-sm" />
                  <span class="skel skel-title" />
                  <span class="skel skel-line" />
                  <span class="skel skel-line short" />
                </div>
                <div class="skel skel-cover" />
              </div>
            </div>

            <div
              v-else
              :class="[viewMode === 'list' ? 'post-list' : 'post-grid', { 'is-refreshing': listLoading }]"
            >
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

            <div v-if="!blogs.length && listReady && !listLoading" class="paper-card empty-state">
              <p class="muted">没有找到符合条件的文章。</p>
              <button v-if="activeSort || activeTag || keyword" type="button" class="btn btn-ghost" @click="clearAllFilters">查看全部文章</button>
            </div>

            <div v-if="total > pageSize" class="pager">
              <button
                class="btn btn-ghost"
                :disabled="page <= 1 || listLoading"
                @click="goPage(page - 1)"
                @mouseenter="page > 1 && prefetchPage(page - 1)"
              >
                上一页
              </button>
              <span class="muted pager-info">第 {{ page }} / {{ totalPages }} 页 · 共 {{ total }} 篇</span>
              <button
                class="btn btn-ghost"
                :disabled="page * pageSize >= total || listLoading"
                @click="goPage(page + 1)"
                @mouseenter="page * pageSize < total && prefetchPage(page + 1)"
              >
                下一页
              </button>
            </div>
          </template>
        </section>

        <aside class="sidebar">
          <section v-if="isSearchView" class="paper-card widget profile">
            <div class="profile-top">
              <img class="profile-avatar" :src="'/avatar.png'" alt="站长头像" width="54" height="54" decoding="async">
              <div>
                <strong>伟伟爱编程</strong>
                <p>梦伟栈站长 · Java 后端</p>
              </div>
            </div>
            <p class="profile-bio">{{ siteSummary || '共同学习 · 乐于分享 · 拥抱开源。' }}</p>
            <div class="profile-actions">
              <NuxtLink to="/tools" class="profile-btn-primary">开发工具箱</NuxtLink>
              <button type="button" class="profile-btn-ghost" @click="toggleTheme">换个天色</button>
            </div>
          </section>

          <section v-if="topSubjects.length" class="paper-card widget">
            <div class="widget-head">
              <h3>精选专栏</h3>
              <NuxtLink to="/subject" class="widget-more" @mouseenter="prefetchNav('/subject')">全部 →</NuxtLink>
            </div>
            <div class="subject-mini-list">
              <NuxtLink
                v-for="s in topSubjects"
                :key="s.uid"
                :to="`/subject/${s.uid}`"
                class="subject-mini-item"
                @mouseenter="prefetchSubject(s.uid)"
              >
                <div class="subject-mini-text">
                  <strong>{{ s.subjectName }}</strong>
                  <span v-if="s.summary">{{ s.summary }}</span>
                </div>
                <span v-if="s.itemsCount != null" class="subject-mini-count">{{ s.itemsCount }} 篇</span>
              </NuxtLink>
            </div>
          </section>

          <WechatCard variant="compact" />

          <section v-if="topClicked.length" class="paper-card widget">
            <h3>大家常看</h3>
            <ol class="click-list">
              <li v-for="(b, i) in topClicked" :key="b.oid">
                <i class="rank-num" :class="{ hot: i < 3 }">{{ zhNum(i) }}</i>
                <NuxtLink :to="`/info/${b.oid}`" @mouseenter="prefetchBlog(b.oid)" @mouseleave="cancelPrefetchBlog(b.oid)">{{ b.blogTitle }}</NuxtLink>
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
import type { BlogListItem } from '~/composables/useApi'

const { settings, load: loadSettings, summary: siteSummary } = useSiteSettings()
const { toggleTheme } = useTheme()
const {
  sorts,
  tags,
  subjects,
  summary: stats,
  ensureSorts,
  ensureTags,
  ensureSubjects,
  ensureSummary,
  getCachedBlogList,
  seedBlogList,
  fetchBlogList,
  prefetchBlog,
  cancelPrefetchBlog,
  prefetchSubject,
  prefetchNav,
} = useBlogStore()

const route = useRoute()
const router = useRouter()

const pageSize = 15
const parsePage = (v: unknown) => {
  const n = Number(v)
  return Number.isInteger(n) && n > 0 ? n : 1
}

const page = ref(parsePage(route.query.page))
const keyword = ref(String(route.query.keyword || ''))
const activeSort = ref(String(route.query.sortUid || ''))
const activeTag = ref(String(route.query.tagUid || ''))
const viewMode = ref<'list' | 'grid'>('list')
const feedAnchor = ref<HTMLElement | null>(null)

const blogs = ref<BlogListItem[]>([])
const total = ref(0)
const error = ref('')
const listReady = ref(false)
const listLoading = ref(false)
let listReqSeq = 0

const sideLoaded = computed(() => !!stats.value)
const totalAll = computed(() => stats.value?.total ?? 0)
const totalReads = computed(() => stats.value?.totalReads ?? 0)
const sortCounts = computed(() => stats.value?.sortCounts ?? {})
const topClicked = computed(() => stats.value?.topClicked ?? [])
const authorRank = computed(() => stats.value?.authorRank ?? [])
const links = computed(() => settings.value?.links ?? [])
const visibleSorts = computed(() =>
  sideLoaded.value
    ? sorts.value.filter(s => (sortCounts.value[s.uid] ?? 0) > 0 || activeSort.value === s.uid)
    : sorts.value,
)
const topSubjects = computed(() => subjects.value.slice(0, 4))
const isSearchView = computed(() => !!keyword.value.trim())
const activeTagName = computed(() => tags.value.find(t => t.uid === activeTag.value)?.content || '标签')
const totalPages = computed(() => Math.max(1, Math.ceil(total.value / pageSize)))

const ZH_NUMS = ['一', '二', '三', '四', '五', '六', '七', '八', '九', '十']
function zhNum(i: number) { return ZH_NUMS[i] || String(i + 1) }

function currentParams() {
  return {
    sortUid: activeSort.value,
    tagUid: activeTag.value,
    keyword: keyword.value.trim(),
    page: page.value,
    size: pageSize,
    // 首页列表隐藏 AI 日报（专属入口在顶栏 + Hero 卡）；搜索时不隐藏，仍可搜到日报
    excludeDaily: !keyword.value.trim(),
  }
}

function setViewMode(mode: 'list' | 'grid') {
  viewMode.value = mode
  if (import.meta.client) {
    try { localStorage.setItem('mwz_view_mode', mode) } catch {}
  }
}

function syncUrl() {
  if (!import.meta.client) return
  const query: Record<string, string> = {}
  if (activeSort.value) query.sortUid = activeSort.value
  if (activeTag.value) query.tagUid = activeTag.value
  if (keyword.value.trim()) query.keyword = keyword.value.trim()
  if (page.value > 1) query.page = String(page.value)
  router.replace({ path: '/', query })
}

async function loadList() {
  const params = currentParams()
  const seq = ++listReqSeq
  const cached = getCachedBlogList(params)
  if (cached) {
    blogs.value = cached.items
    total.value = cached.total
    error.value = ''
    listReady.value = true
    listLoading.value = false
    return
  }
  listLoading.value = true
  try {
    const res = await fetchBlogList(params)
    if (seq !== listReqSeq) return
    blogs.value = res.items
    total.value = res.total
    error.value = ''
  } catch (e: any) {
    if (seq !== listReqSeq) return
    error.value = '文章列表暂时加载不出来：' + (e?.data?.message || e?.message || '后端服务不可用')
  } finally {
    if (seq === listReqSeq) {
      listReady.value = true
      listLoading.value = false
    }
  }
}

function prefetchSort(uid: string) {
  fetchBlogList({ sortUid: uid, tagUid: '', keyword: keyword.value.trim(), page: 1, size: pageSize, excludeDaily: !keyword.value.trim() }).catch(() => {})
}

function prefetchPage(p: number) {
  fetchBlogList({ sortUid: activeSort.value, tagUid: activeTag.value, keyword: keyword.value.trim(), page: p, size: pageSize, excludeDaily: !keyword.value.trim() }).catch(() => {})
}

function sortNameOf(uid?: string) { return sorts.value.find(s => s.uid === uid)?.sortName }
function tagNamesOf(b: BlogListItem) {
  if (b.tagNames?.length) return b.tagNames
  if (!b.tagUid) return []
  return tags.value.filter(t => b.tagUid!.split(',').includes(t.uid)).map(t => t.content)
}

function filterSort(uid: string) {
  if (activeSort.value === uid && !activeTag.value && page.value === 1) return
  activeSort.value = uid
  activeTag.value = ''
  page.value = 1
  syncUrl()
  loadList()
}

function filterTag(uid: string) {
  activeTag.value = activeTag.value === uid ? '' : uid
  page.value = 1
  syncUrl()
  loadList()
}

function clearAllFilters() {
  activeSort.value = ''
  activeTag.value = ''
  keyword.value = ''
  page.value = 1
  syncUrl()
  loadList()
}

function goPage(p: number) {
  if (p === page.value || p < 1 || p > totalPages.value) return
  page.value = p
  syncUrl()
  loadList()
  if (import.meta.client) {
    feedAnchor.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }
}

// 顶栏搜索或浏览器前进/后退时跟随路由参数
watch(() => route.query, (q) => {
  const nextKw = String(q.keyword || '')
  const nextSort = String(q.sortUid || '')
  const nextTag = String(q.tagUid || '')
  const nextPage = parsePage(q.page)
  if (nextKw === keyword.value && nextSort === activeSort.value && nextTag === activeTag.value && nextPage === page.value) {
    return
  }
  keyword.value = nextKw
  activeSort.value = nextSort
  activeTag.value = nextTag
  page.value = nextPage
  loadList()
})

// SSR 阶段用 useAsyncData 写入 payload，避免水合时重复拉取；客户端切回首页优先走内存 SWR 秒开
const initParams = currentParams()
const { data: initialData } = await useAsyncData(
  `home-init-${initParams.sortUid}-${initParams.tagUid}-${initParams.keyword}-${initParams.page}`,
  async () => {
    const [listRes] = await Promise.all([
      fetchBlogList(initParams).catch((e: any) => ({ items: [] as BlogListItem[], total: 0, _err: e?.data?.message || e?.message || '后端服务不可用' })),
      loadSettings(),
      ensureSorts().catch(() => []),
      ensureTags().catch(() => []),
      ensureSubjects().catch(() => []),
      ensureSummary().catch(() => null),
    ])
    return listRes
  },
  {
    // 客户端再次导航回首页时不阻塞路由切换：水合期优先复用 SSR payload（零水合冲突），之后走内存 SWR 秒开
    lazy: import.meta.client,
    getCachedData: (key, nuxtApp) =>
      getCachedBlogList(initParams) ?? (nuxtApp.isHydrating ? nuxtApp.payload.data[key] : undefined),
  },
)

if (initialData.value) {
  const res = initialData.value as any
  if (res._err) {
    error.value = '文章列表暂时加载不出来：' + res._err
  } else {
    blogs.value = res.items || []
    total.value = res.total || 0
    seedBlogList(initParams, { items: blogs.value, total: total.value })
  }
  listReady.value = true
} else if (import.meta.client) {
  listLoading.value = true
}

watch(initialData, (val) => {
  if (!val) return
  const res = val as any
  if (res._err) {
    error.value = '文章列表暂时加载不出来：' + res._err
  } else {
    blogs.value = res.items || []
    total.value = res.total || 0
    error.value = ''
    seedBlogList(initParams, { items: blogs.value, total: total.value })
  }
  listReady.value = true
  listLoading.value = false
})

onMounted(() => {
  try {
    const saved = localStorage.getItem('mwz_view_mode')
    if (saved === 'list' || saved === 'grid') viewMode.value = saved
  } catch {}
  // 后台静默预热下一页，翻页也丝滑
  if (total.value > page.value * pageSize) {
    prefetchPage(page.value + 1)
  }
})
</script>
