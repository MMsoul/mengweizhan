<template>
  <div class="wrap">
    <div class="read-progress" :style="{ width: progress + '%' }" />
    <div class="article-page">
      <div v-if="error" class="error-box">{{ error }}</div>
      <template v-else-if="blog">
        <div class="article-head">
          <NuxtLink v-if="sortName" to="/sort" class="article-kicker">{{ sortName }}</NuxtLink>
          <h1>{{ blog.blogTitle }}</h1>
          <div class="article-meta">
            <span>{{ formatDate(blog.createTime) }}</span>
            <span>阅读 <b>{{ blog.clickCount ?? 0 }}</b></span>
            <span>约 {{ wordCountText }} 字 · {{ minutes }} 分钟读完</span>
          </div>
        </div>
        <details v-if="toc.length" class="toc-mobile">
          <summary>本页目录（{{ toc.length }} 节）</summary>
          <ul>
            <li v-for="t in toc" :key="t.id" :class="t.level === 3 ? 'l3' : 'l2'">
              <a :href="`#${t.id}`">{{ t.text }}</a>
            </li>
          </ul>
        </details>
        <div class="article-layout">
          <div>
            <ArticleBlocks :blocks="blocks" :full-minutes="minutes" />
            <p style="text-align:center;color:var(--muted);margin:36px 0">— 本文完 —</p>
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
          <aside class="toc" aria-label="本页目录">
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
import { parseBlocksHtml, tocFromBlocks } from '~/utils/contentBlocks'
import { resolveCover } from '~/utils/covers'
import { formatDate, formatWordCount, readingMinutes, stripHtml, wordCount } from '~/utils/site'

const route = useRoute()
const { get, post } = useApi()
const oid = route.params.oid as string

const blog = ref<BlogDetail | null>(null)
const comments = ref<CommentView[]>([])
const related = ref<any[]>([])
const error = ref('')
const progress = ref(0)
const showLogin = ref(false)
const loggedIn = ref(false)
const commentText = ref('')

const blocks = computed(() => blog.value ? parseBlocksHtml(blog.value.blogContent || '') : [])
const toc = computed(() => tocFromBlocks(blocks.value))
const minutes = computed(() => blog.value ? readingMinutes(blog.value.blogContent || '') : 1)
const wordCountText = computed(() => blog.value ? formatWordCount(wordCount(blog.value.blogContent || '')) : '0')
const sortName = ref('')

try {
  const data = await get<BlogDetail>(`/blogs/${oid}`)
  blog.value = data
  // 文章页独立 SEO：标题 + 正文前 ~150 字摘要 + OG（生产站原样）
  const config = useRuntimeConfig()
  const site = String(config.public.siteUrl || 'https://www.mengweizhan.com').replace(/\/$/, '')
  const plain = stripHtml(data.blogContent || '').replace(/\s+/g, ' ').trim()
  const desc = plain.slice(0, 150)
  const cover = resolveCover(data)
  useSeoMeta({
    title: `${data.blogTitle} - 梦伟栈`,
    description: desc,
    ogTitle: `${data.blogTitle} - 梦伟栈`,
    ogDescription: desc,
    ogType: 'article',
    ogUrl: `${site}/info/${oid}`,
    ...(cover ? { ogImage: cover.startsWith('http') ? cover : `${site}${cover}` } : {}),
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
    const { items } = unpackList<any>(await get('/blogs', { status: 1, page: 1, size: 5, sortUid: blog.value.blogSortUid }))
    related.value = items.filter((b: any) => String(b.oid) !== String(oid)).slice(0, 4)
  } catch { /* 忽略 */ }
}

onMounted(() => {
  loggedIn.value = isLoggedIn()
  const onScroll = () => {
    const el = document.documentElement
    const max = el.scrollHeight - el.clientHeight
    progress.value = max > 0 ? Math.min(100, (el.scrollTop / max) * 100) : 0
  }
  window.addEventListener('scroll', onScroll, { passive: true })
  onUnmounted(() => window.removeEventListener('scroll', onScroll))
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
