<template>
  <div class="wrap">
    <div class="read-progress" :style="{ width: progress + '%' }" />
    <div class="article-page">
      <div v-if="error" class="error-box">{{ error }}</div>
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
              <a :href="`#${t.id}`">{{ t.text }}</a>
            </li>
          </ul>
        </details>
        <div class="article-layout">
          <div>
            <ArticleBlocks :blocks="blocks" :full-minutes="minutes" :alt-fallback="blog.blogTitle" />
            <p style="text-align:center;color:var(--muted);margin:36px 0 24px">— 本文完 —</p>
            <WechatCard variant="wide" />
            <nav v-if="prevPost || nextPost" class="prev-next" aria-label="上一篇 / 下一篇">
              <NuxtLink v-if="prevPost" :to="`/info/${prevPost.oid}`" class="prev-next-link">← 上一篇：{{ prevPost.blogTitle }}</NuxtLink>
              <span v-else />
              <NuxtLink v-if="nextPost" :to="`/info/${nextPost.oid}`" class="prev-next-link next">下一篇：{{ nextPost.blogTitle }} →</NuxtLink>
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
              <p v-if="!comments.length" class="muted">还没有评论。</p>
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
                <a :href="`#${t.id}`">{{ t.text }}</a>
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
import { parseBlocksHtml, tocFromBlocks } from '~/utils/contentBlocks'
import { resolveCover } from '~/utils/covers'
import { formatDate, formatWordCount, readingMinutes, stripHtml, truncateAtSentence, wordCount } from '~/utils/site'

const route = useRoute()
const { get, post } = useApi()
const oid = route.params.oid as string

const blog = ref<BlogDetail | null>(null)
const comments = ref<CommentView[]>([])
const related = ref<any[]>([])
const prevPost = ref<any | null>(null)
const nextPost = ref<any | null>(null)
const error = ref('')
const progress = ref(0)
const showLogin = ref(false)
const loggedIn = ref(false)
const commentText = ref('')
const isNarrow = ref(false)
const aiCopied = ref<'' | 'ai' | 'md'>('')
let aiCopyTimer: ReturnType<typeof setTimeout> | null = null

async function copyForAi(withAiPrompt: boolean) {
  if (!blog.value) return
  const config = useRuntimeConfig()
  const site = String(config.public.siteUrl || 'https://www.mengweizhan.com').replace(/\/$/, '')
  const md = buildArticleMarkdown({
    title: blog.value.blogTitle || '梦伟栈文章',
    url: `${site}/info/${oid}`,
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

const blocks = computed(() => blog.value ? parseBlocksHtml(blog.value.blogContent || '', blog.value.blogTitle || '') : [])
const toc = computed(() => tocFromBlocks(blocks.value))
const minutes = computed(() => blog.value ? readingMinutes(blog.value.blogContent || '') : 1)
const wordCountText = computed(() => blog.value ? formatWordCount(wordCount(blog.value.blogContent || '')) : '0')
const sortName = ref('')
const tagNames = ref<string[]>([])
// 分类 kicker 链向该分类的文章列表（首页按分类过滤），不是通用 /sort（项 17）
const kickerTo = computed(() => {
  const uid = blog.value?.blogSortUid
  return uid ? { path: '/', query: { sortUid: uid } } : '/sort'
})

try {
  const data = await get<BlogDetail>(`/blogs/${oid}`)
  blog.value = data
  // 文章页独立 SEO：标题 + 按句子边界截断的摘要（项 10，不截半句）+ OG
  const config = useRuntimeConfig()
  const site = String(config.public.siteUrl || 'https://www.mengweizhan.com').replace(/\/$/, '')
  const plain = stripHtml(data.blogContent || '').replace(/\s+/g, ' ').trim()
  const desc = truncateAtSentence(plain, 150)
  const coverUrl = resolveCover(data)
  useSeoMeta({
    title: `${data.blogTitle} - 梦伟栈`,
    description: desc,
    ogTitle: `${data.blogTitle} - 梦伟栈`,
    ogDescription: desc,
    ogType: 'article',
    ogUrl: `${site}/info/${oid}`,
    ...(coverUrl ? { ogImage: coverUrl.startsWith('http') ? coverUrl : `${site}${coverUrl}` } : {}),
  })
} catch (e: any) {
  if (e?.status === 404) throw createError({ statusCode: 404, statusMessage: '没有找到这篇文章' })
  error.value = '这篇文章暂时加载不出来：' + (e?.data?.message || e?.message || '后端服务不可用')
}

if (blog.value) {
  try { const { items } = unpackList<CommentView>(await get('/comments', { blogOid: oid })); comments.value = items } catch { /* 忽略 */ }
  try {
    const { items } = unpackList<any>(await get('/sorts'))
    sortName.value = items.find((s: any) => s.uid === blog.value!.blogSortUid)?.sortName || ''
  } catch { /* 忽略 */ }
  try {
    const { items } = unpackList<any>(await get('/tags'))
    const wanted = new Set((blog.value.tagUid || '').split(',').map(s => s.trim()).filter(Boolean))
    const byUid = new Map(items.map((t: any) => [t.uid, t.content]))
    tagNames.value = blog.value.tagNames?.length
      ? blog.value.tagNames
      : [...wanted].map(uid => byUid.get(uid)).filter(Boolean)
  } catch { /* 忽略 */ }
  try {
    const { items } = unpackList<any>(await get('/blogs', { status: 1, page: 1, size: 5, sortUid: blog.value.blogSortUid }))
    related.value = items.filter((b: any) => String(b.oid) !== String(oid)).slice(0, 4)
  } catch { /* 忽略 */ }
  try {
    // 上一篇 / 下一篇：按发布时间相邻的两篇（项 17）
    const { items } = unpackList<any>(await get('/blogs', { status: 1, page: 1, size: 200 }))
    const sorted = [...items].sort((a, b) => new Date(b.createTime || 0).getTime() - new Date(a.createTime || 0).getTime())
    const idx = sorted.findIndex((b: any) => String(b.oid) === String(oid))
    if (idx >= 0) {
      prevPost.value = sorted[idx - 1] ?? null // 更新的一篇
      nextPost.value = sorted[idx + 1] ?? null // 更早的一篇
    }
  } catch { /* 忽略 */ }
}

onMounted(() => {
  loggedIn.value = isLoggedIn()
  const mq = window.matchMedia('(max-width: 1100px)')
  const sync = () => { isNarrow.value = mq.matches }
  sync()
  mq.addEventListener('change', sync)
  const onScroll = () => {
    const el = document.documentElement
    const max = el.scrollHeight - el.clientHeight
    progress.value = max > 0 ? Math.min(100, (el.scrollTop / max) * 100) : 0
  }
  window.addEventListener('scroll', onScroll, { passive: true })
  onUnmounted(() => {
    window.removeEventListener('scroll', onScroll)
    mq.removeEventListener('change', sync)
  })
})

function onLoggedIn() { showLogin.value = false; loggedIn.value = true }
async function submitComment() {
  if (!commentText.value.trim()) return
  try {
    const c = await post<CommentView>('/comments', { blog_oid: Number(oid), content: commentText.value.trim() })
    comments.value.push(c)
    commentText.value = ''
  } catch (e: any) {
    error.value = '发表评论失败：' + (e?.data?.message || e?.message || '')
  }
}
</script>
