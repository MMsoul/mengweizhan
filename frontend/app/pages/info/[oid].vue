<template>
  <div class="wrap">
    <div class="read-progress" :style="{ transform: `scaleX(${progress / 100})` }" />
    <div class="article-page" :class="{ 'daily-article': blog && isAiDailyTitle(blog.blogTitle) }">
      <div v-if="error" class="error-box">{{ error }}</div>

      <!-- 非阻塞丝滑进场：未命中预取缓存时立刻展示优雅骨架屏，绝不冻住上一页 -->
      <div v-else-if="loading && !blog" class="article-skeleton" aria-busy="true">
        <span class="skel skel-sm" style="width: 84px" />
        <span class="skel skel-h1" />
        <span class="skel skel-line short" style="margin-bottom: 28px" />
        <span class="skel skel-line" />
        <span class="skel skel-line" />
        <span class="skel skel-line" style="width: 82%" />
        <span class="skel skel-block" />
        <span class="skel skel-line" />
        <span class="skel skel-line short" />
      </div>

      <template v-else-if="blog">
        <div class="article-head">
          <NuxtLink v-if="sortName" :to="kickerTo" class="article-kicker">{{ sortName }}</NuxtLink>
          <h1>{{ blog.blogTitle }}</h1>
          <div class="article-meta">
            <span>作者 <b>{{ blog.author || '伟伟爱编程' }}</b></span>
            <span>{{ formatDate(blog.createTime) }}</span>
            <span>阅读 <b>{{ blog.clickCount ?? 0 }}</b></span>
            <span>约 {{ wordCountText }} 字 · {{ minutes }} 分钟读完</span>
          </div>
          <div class="article-head-foot">
            <p v-if="tagNames.length" class="article-tags">
              <span v-for="t in tagNames" :key="t" class="tag">{{ t }}</span>
            </p>
            <div class="article-ai-bar">
              <button type="button" class="article-ai-btn primary" @click="copyForAi(true)">
                {{ aiCopied === 'ai' ? '已复制，直接粘贴给 AI ✓' : '复制全文给 AI' }}
              </button>
              <button type="button" class="article-ai-btn" @click="copyForAi(false)">
                {{ aiCopied === 'md' ? '已复制 Markdown ✓' : '复制 Markdown' }}
              </button>
            </div>
          </div>
        </div>
        <!-- 目录只渲染一处（项 26）：SSR 输出桌面版目录；窄屏客户端挂载后
             按 matchMedia 换成按需展开的移动版目录，不在 HTML 里出现两次。 -->
        <details v-if="toc.length && isNarrow" class="toc-mobile">
          <summary>本页目录（{{ toc.length }} 节）</summary>
          <ul>
            <li v-for="t in toc" :key="t.id" :class="t.level === 3 ? 'l3' : 'l2'">
              <a :href="`#${t.id}`" :class="{ active: activeHeadingId === t.id }">{{ t.text }}</a>
            </li>
          </ul>
        </details>
        <div class="article-layout">
          <div>
            <ArticleBlocks :blocks="blocks" :full-minutes="minutes" :alt-fallback="blog.blogTitle" />
            <p style="text-align:center;color:var(--muted);margin:36px 0 24px">— 本文完 —</p>
            <WechatCard variant="wide" />
            <nav v-if="prevPost || nextPost" class="prev-next" aria-label="上一篇 / 下一篇">
              <NuxtLink
                v-if="prevPost"
                :to="`/info/${prevPost.oid}`"
                class="prev-next-link"
                @mouseenter="prefetchBlog(prevPost.oid)"
              >
                ← 上一篇：{{ prevPost.blogTitle }}
              </NuxtLink>
              <span v-else />
              <NuxtLink
                v-if="nextPost"
                :to="`/info/${nextPost.oid}`"
                class="prev-next-link next"
                @mouseenter="prefetchBlog(nextPost.oid)"
              >
                下一篇：{{ nextPost.blogTitle }} →
              </NuxtLink>
            </nav>
            <section>
              <h2 style="font-size:20px">评论</h2>
              <div v-if="!loggedIn" class="card" style="padding:14px;margin-bottom:12px">
                登录后才能发表评论。<button class="btn" style="margin-left:8px" @click="showLogin = true">登录</button>
              </div>
              <div v-else class="form-row">
                <textarea v-model="commentText" rows="3" placeholder="写下你的想法…" />
                <button class="btn" style="margin-top:8px" @click="submitComment">发表评论</button>
              </div>
              <div v-for="c in comments" :key="c.uid" class="card" style="padding:12px 16px;margin-bottom:10px">
                <p style="margin:0 0 6px">{{ c.content }}</p>
                <p class="muted" style="margin:0;font-size:12.5px">匿名 · {{ formatDate(c.createTime) }}</p>
              </div>
              <p v-if="!comments.length && extrasReady" class="muted">还没有评论。</p>
            </section>
            <section v-if="related.length" style="margin-top:32px">
              <h2 style="font-size:20px">相关文章</h2>
              <BlogCard v-for="b in related" :key="b.oid" :blog="b" :sort-name="sortName" layout="row" />
            </section>
          </div>
          <aside v-if="toc.length && !isNarrow" class="toc" aria-label="本页目录">
            <h3>本页目录</h3>
            <ul>
              <li v-for="t in toc" :key="t.id" :class="t.level === 3 ? 'l3' : 'l2'">
                <a :href="`#${t.id}`" :class="{ active: activeHeadingId === t.id }">{{ t.text }}</a>
              </li>
            </ul>
          </aside>
        </div>
      </template>
      <LoginModal v-if="showLogin" @close="showLogin = false" @logged-in="onLoggedIn" />
    </div>
  </div>
</template>

<script setup lang="ts">
import type { BlogDetail, CommentView } from '~/composables/useApi'
import { isLoggedIn, unpackList, useApi } from '~/composables/useApi'
import { buildArticleMarkdown } from '~/utils/articleMarkdown'
import { isAiDailyTitle } from '~/utils/aiDaily'
import { resolveAssetUrl } from '~/utils/assets'
import { parseBlocksHtml, tocFromBlocks } from '~/utils/contentBlocks'
import { resolveCover } from '~/utils/covers'
import { formatDate, formatWordCount, readingMinutes, stripHtml, truncateAtSentence, wordCount } from '~/utils/site'

const route = useRoute()
const { get, post } = useApi()
const {
  sorts,
  tags,
  ensureSorts,
  ensureTags,
  getCachedBlogDetail,
  seedBlogDetail,
  fetchBlogDetail,
  getCachedNeighbors,
  fetchNeighbors,
  fetchBlogList,
  prefetchBlog,
} = useBlogStore()

const oid = computed(() => String(route.params.oid || ''))
const blog = ref<BlogDetail | null>(null)
const comments = ref<CommentView[]>([])
const related = ref<any[]>([])
const prevPost = ref<{ oid: number; blogTitle: string } | null>(null)
const nextPost = ref<{ oid: number; blogTitle: string } | null>(null)
const error = ref('')
const loading = ref(false)
const extrasReady = ref(false)
const progress = ref(0)
const activeHeadingId = ref('')
const showLogin = ref(false)
const loggedIn = ref(false)
const commentText = ref('')
const isNarrow = ref(false)
const aiCopied = ref<'' | 'ai' | 'md'>('')
let aiCopyTimer: ReturnType<typeof setTimeout> | null = null
let tocObserver: IntersectionObserver | null = null

const blocks = computed(() => blog.value ? parseBlocksHtml(blog.value.blogContent || '', blog.value.blogTitle || '') : [])
const toc = computed(() => tocFromBlocks(blocks.value))
const minutes = computed(() => blog.value ? readingMinutes(blog.value.blogContent || '') : 1)
const wordCountText = computed(() => blog.value ? formatWordCount(wordCount(blog.value.blogContent || '')) : '0')

const sortName = computed(() => {
  if (!blog.value?.blogSortUid) return ''
  return sorts.value.find(s => s.uid === blog.value!.blogSortUid)?.sortName || blog.value.sortName || ''
})

const tagNames = computed(() => {
  if (!blog.value) return []
  if (blog.value.tagNames?.length) return blog.value.tagNames
  const wanted = (blog.value.tagUid || '').split(',').map(s => s.trim()).filter(Boolean)
  if (!wanted.length) return []
  const byUid = new Map(tags.value.map(t => [t.uid, t.content]))
  return wanted.map(uid => byUid.get(uid)).filter((v): v is string => !!v)
})

// 分类 kicker 链向该分类的文章列表（首页按分类过滤），不是通用 /sort（项 17）
const kickerTo = computed(() => {
  const uid = blog.value?.blogSortUid
  return uid ? { path: '/', query: { sortUid: uid } } : '/sort'
})

function applySeo(data: BlogDetail) {
  const config = useRuntimeConfig()
  const site = String(config.public.siteUrl || 'https://www.mengweizhan.com').replace(/\/$/, '')
  const plain = stripHtml(data.blogContent || '').replace(/\s+/g, ' ').trim()
  const desc = truncateAtSentence(plain, 150)
  const coverUrl = resolveAssetUrl(resolveCover(data), String(config.public.assetBase || ''))
  useSeoMeta({
    title: `${data.blogTitle} - 梦伟栈`,
    description: desc,
    ogTitle: `${data.blogTitle} - 梦伟栈`,
    ogDescription: desc,
    ogType: 'article',
    ogUrl: `${site}/info/${oid.value}`,
    ...(coverUrl ? { ogImage: coverUrl.startsWith('http') ? coverUrl : `${site}${coverUrl}` } : {}),
  })
}

// 评论、相关文章、上下篇全部并行异步加载，绝不阻塞正文首屏与路由切换
async function loadExtras(targetOid: string, targetBlog: BlogDetail) {
  extrasReady.value = false
  const cachedNav = getCachedNeighbors(targetOid)
  if (cachedNav) {
    prevPost.value = cachedNav.prev
    nextPost.value = cachedNav.next
  }
  const [commentsR, relatedR, navR] = await Promise.allSettled([
    get('/comments', { blogOid: targetOid }),
    targetBlog.blogSortUid
      ? fetchBlogList({ sortUid: targetBlog.blogSortUid, page: 1, size: 5 })
      : Promise.resolve({ items: [], total: 0 }),
    fetchNeighbors(targetOid),
    ensureSorts(),
    ensureTags(),
  ])
  if (oid.value !== targetOid) return
  if (commentsR.status === 'fulfilled') comments.value = unpackList<CommentView>(commentsR.value).items
  if (relatedR.status === 'fulfilled') {
    related.value = (relatedR.value.items || []).filter((b: any) => String(b.oid) !== targetOid).slice(0, 4)
  }
  if (navR.status === 'fulfilled') {
    prevPost.value = navR.value.prev
    nextPost.value = navR.value.next
  }
  extrasReady.value = true
}

function setupTocObserver() {
  if (!import.meta.client) return
  tocObserver?.disconnect()
  tocObserver = null
  nextTick(() => {
    const ids = toc.value.map(t => t.id)
    if (!ids.length) return
    const headings = ids.map(id => document.getElementById(id)).filter((el): el is HTMLElement => !!el)
    if (!headings.length) return
    activeHeadingId.value = headings[0]?.id || ''
    tocObserver = new IntersectionObserver(
      (entries) => {
        const visible = entries.filter(e => e.isIntersecting).sort((a, b) => a.boundingClientRect.top - b.boundingClientRect.top)
        if (visible.length && visible[0]?.target?.id) {
          activeHeadingId.value = visible[0].target.id
        }
      },
      { rootMargin: '-84px 0px -65% 0px', threshold: 0 },
    )
    headings.forEach(h => tocObserver?.observe(h))
  })
}

async function copyForAi(withAiPrompt: boolean) {
  if (!blog.value) return
  const config = useRuntimeConfig()
  const site = String(config.public.siteUrl || 'https://www.mengweizhan.com').replace(/\/$/, '')
  const md = buildArticleMarkdown({
    title: blog.value.blogTitle || '梦伟栈文章',
    url: `${site}/info/${oid.value}`,
    author: blog.value.author || '伟伟爱编程',
    date: formatDate(blog.value.createTime),
    sortName: sortName.value,
    html: blog.value.blogContent || '',
    withAiPrompt,
  })
  try {
    await navigator.clipboard.writeText(md)
    aiCopied.value = withAiPrompt ? 'ai' : 'md'
    if (aiCopyTimer) clearTimeout(aiCopyTimer)
    aiCopyTimer = setTimeout(() => { aiCopied.value = '' }, 2200)
  } catch { /* 浏览器不支持剪贴板时静默忽略 */ }
}

// SSR 端等待正文 + 分类标签并行完成（保 SEO）；客户端切路由走缓存 0ms 瞬开，未命中则立展骨架
const currentOid = oid.value
const { data: initialBlog, error: initialErr } = await useAsyncData(
  `blog-detail-${currentOid}`,
  async () => {
    const [detail] = await Promise.all([
      fetchBlogDetail(currentOid),
      ensureSorts().catch(() => []),
      ensureTags().catch(() => []),
    ])
    return detail
  },
  {
    lazy: import.meta.client,
    getCachedData: (key, nuxtApp) =>
      getCachedBlogDetail(currentOid) ?? (nuxtApp.isHydrating ? nuxtApp.payload.data[key] : undefined),
  },
)

if (initialErr.value) {
  const e: any = initialErr.value
  if (e?.statusCode === 404 || e?.status === 404) {
    throw createError({ statusCode: 404, statusMessage: '没有找到这篇文章' })
  }
  error.value = '这篇文章暂时加载不出来：' + (e?.data?.message || e?.message || '后端服务不可用')
} else if (initialBlog.value) {
  blog.value = initialBlog.value
  seedBlogDetail(currentOid, initialBlog.value)
  applySeo(initialBlog.value)
} else if (import.meta.client) {
  loading.value = true
}

watch(initialBlog, (val) => {
  if (!val) return
  blog.value = val
  loading.value = false
  error.value = ''
  seedBlogDetail(oid.value, val)
  applySeo(val)
  if (import.meta.client) {
    loadExtras(oid.value, val)
    setupTocObserver()
  }
})

watch(initialErr, (err) => {
  if (!err) return
  loading.value = false
  const e: any = err
  if (e?.statusCode === 404 || e?.status === 404) {
    showError(createError({ statusCode: 404, statusMessage: '没有找到这篇文章' }))
    return
  }
  error.value = '这篇文章暂时加载不出来：' + (e?.data?.message || e?.message || '后端服务不可用')
})

onMounted(() => {
  loggedIn.value = isLoggedIn()
  if (blog.value) {
    loadExtras(oid.value, blog.value)
    setupTocObserver()
  }
  const mq = window.matchMedia('(max-width: 1100px)')
  const sync = () => { isNarrow.value = mq.matches }
  sync()
  mq.addEventListener('change', sync)
  let rafId = 0
  const onScroll = () => {
    if (rafId) return
    rafId = requestAnimationFrame(() => {
      rafId = 0
      const el = document.documentElement
      const max = el.scrollHeight - el.clientHeight
      progress.value = max > 0 ? Math.min(100, (el.scrollTop / max) * 100) : 0
    })
  }
  window.addEventListener('scroll', onScroll, { passive: true })
  onUnmounted(() => {
    if (rafId) cancelAnimationFrame(rafId)
    tocObserver?.disconnect()
    window.removeEventListener('scroll', onScroll)
    mq.removeEventListener('change', sync)
  })
})

function onLoggedIn() { showLogin.value = false; loggedIn.value = true }
async function submitComment() {
  if (!commentText.value.trim()) return
  try {
    const c = await post<CommentView>('/comments', { blog_oid: Number(oid.value), content: commentText.value.trim() })
    comments.value.unshift(c)
    commentText.value = ''
  } catch (e: any) {
    error.value = '发表评论失败：' + (e?.data?.message || e?.message || '')
  }
}
</script>
