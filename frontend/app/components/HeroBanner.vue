<template>
  <section
    ref="stageRef"
    class="hero-stage"
    :class="{ compact }"
    aria-label="梦伟栈"
    @mousemove="onMove"
    @mouseleave="onLeave"
  >
    <div class="hero-art hero-art-night" :style="parallaxStyle" aria-hidden="true" />
    <div class="hero-art hero-art-dawn" :style="parallaxStyle" aria-hidden="true" />
    <div class="hero-scrim" aria-hidden="true" />

    <div class="hero-content">
      <!-- 保留唯一语义 h1 给搜索引擎，视觉上不再与顶栏品牌名重复 -->
      <h1 class="sr-only">梦伟栈 — 共同学习 · 乐于分享 · 拥抱开源</h1>

      <div class="hero-copy">
        <!-- B：今日日历题签 + 每日一签（点击可轻换一签） -->
        <div class="hero-sign-bar">
          <span class="hero-seal" aria-hidden="true">栈</span>
          <span class="hero-date">{{ dateLabel }}</span>
          <i class="hero-sep" aria-hidden="true">·</i>
          <button
            type="button"
            class="hero-quote-btn"
            title="点击换一签"
            @click="nextQuote"
          >
            {{ currentQuote }}
          </button>
        </div>

        <!-- A：常规首页将最新一篇文章直接融进画卷作为本期头条 -->
        <template v-if="!compact && featured">
          <div class="hero-featured-meta">
            <span class="hero-badge">最新更新</span>
            <NuxtLink
              v-if="featuredSortName && featured.blogSortUid"
              :to="{ path: '/', query: { sortUid: featured.blogSortUid } }"
              class="hero-sort-link"
            >
              {{ featuredSortName }}
            </NuxtLink>
            <span v-else-if="featuredSortName" class="hero-sort-link">{{ featuredSortName }}</span>
            <span class="hero-sep" aria-hidden="true">·</span>
            <span>{{ formatDate(featured.createTime) }}</span>
          </div>

          <h2 class="hero-headline">
            <NuxtLink :to="`/info/${featured.oid}`">{{ featured.blogTitle }}</NuxtLink>
          </h2>

          <p v-if="featured.blogSummary" class="hero-lead">{{ featured.blogSummary }}</p>

          <div class="hero-bottom-row">
            <NuxtLink :to="`/info/${featured.oid}`" class="hero-read-btn">读这一篇 →</NuxtLink>
            <p class="hero-stats">
              <span><b>{{ ready ? articleCount : '–' }}</b> 篇文章</span>
              <i aria-hidden="true">·</i>
              <span><b>{{ ready ? formatNum(readCount) : '–' }}</b> 次阅读</span>
              <i aria-hidden="true">·</i>
              <span><b>{{ ready ? questionCount : '–' }}</b> 条问答</span>
            </p>
          </div>
        </template>

        <!-- 无文章或搜索/筛选紧凑态 -->
        <template v-else>
          <p class="hero-fallback-title">共同学习 · 乐于分享 · 拥抱开源</p>
          <p class="hero-stats">
            <span><b>{{ ready ? articleCount : '–' }}</b> 篇文章</span>
            <i aria-hidden="true">·</i>
            <span><b>{{ ready ? formatNum(readCount) : '–' }}</b> 次阅读</span>
            <i aria-hidden="true">·</i>
            <span><b>{{ ready ? questionCount : '–' }}</b> 条问答</span>
          </p>
        </template>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import type { BlogListItem } from '~/composables/useApi'
import { formatDate } from '~/utils/site'

withDefaults(defineProps<{
  articleCount: number
  readCount: number
  questionCount: number
  ready?: boolean
  compact?: boolean
  featured?: BlogListItem | null
  featuredSortName?: string
}>(), { ready: true, compact: false, featured: null, featuredSortName: '' })

const DAILY_QUOTES = [
  '行到水穷处，坐看云起时。',
  '把复杂的事做简单，把简单的事写清楚。',
  '山中何事？松花酿酒，春水煎茶。',
  '慢一点没关系，把每一步原理弄透最重要。',
  '长风破浪会有时，直挂云帆济沧海。',
  '好代码像好文章，写给机器跑，更写给人读。',
  '一蓑烟雨任平生，也无风雨也无晴。',
  '记录一次真实的踩坑，胜过背十遍八股。',
  '醉后不知天在水，满船清梦压星河。',
  '工具日新月异，底层直觉历久弥新。',
  '晚来天欲雪，能饮一杯无？',
  '写下来，才算真正把知识装进了口袋。',
  '青山一道同云雨，明月何曾是两乡。',
  '纸上得来终觉浅，绝知此事要躬行。',
  '松风吹解带，山月照弹琴。',
  '保持好奇心，也保留一点慢慢折腾的耐心。',
]

function buildDateInfo(d: Date) {
  const m = d.getMonth() + 1
  const day = d.getDate()
  const h = d.getHours()
  let period = '深夜'
  if (h >= 6 && h < 9) period = '清晨'
  else if (h >= 9 && h < 12) period = '上午'
  else if (h >= 12 && h < 18) period = '午后'
  else if (h >= 18 && h < 20) period = '傍晚'
  const startOfYear = new Date(d.getFullYear(), 0, 0)
  const dayOfYear = Math.floor((d.getTime() - startOfYear.getTime()) / 86_400_000)
  return {
    label: `${m}月${day}日 · ${period}`,
    quoteIndex: Math.abs(dayOfYear) % DAILY_QUOTES.length,
  }
}

// SSR 阶段统一按东八区计算，客户端挂载后再按访客本地时间微调，避免水合闪烁
function getBeijingNow() {
  const now = new Date()
  const utcMs = now.getTime() + now.getTimezoneOffset() * 60_000
  return new Date(utcMs + 8 * 3_600_000)
}

const initial = buildDateInfo(getBeijingNow())
const dateLabel = ref(initial.label)
const quoteIdx = ref(initial.quoteIndex)
const currentQuote = computed(() => DAILY_QUOTES[quoteIdx.value % DAILY_QUOTES.length])

function nextQuote() {
  quoteIdx.value = (quoteIdx.value + 1) % DAILY_QUOTES.length
}

const stageRef = ref<HTMLElement | null>(null)
const offset = ref({ x: 0, y: 0, active: false })
const reducedMotion = ref(false)

onMounted(() => {
  reducedMotion.value = window.matchMedia('(prefers-reduced-motion: reduce)').matches
  const local = buildDateInfo(new Date())
  dateLabel.value = local.label
  quoteIdx.value = local.quoteIndex
})

const parallaxStyle = computed(() => {
  if (reducedMotion.value || !offset.value.active) return {}
  return {
    transform: `translate3d(${offset.value.x}px, ${offset.value.y}px, 0) scale(1.03)`,
  }
})

function onMove(e: MouseEvent) {
  if (reducedMotion.value || !stageRef.value) return
  const r = stageRef.value.getBoundingClientRect()
  const nx = (e.clientX - r.left) / r.width - 0.5
  const ny = (e.clientY - r.top) / r.height - 0.5
  offset.value = { x: Number((-nx * 12).toFixed(1)), y: Number((-ny * 8).toFixed(1)), active: true }
}

function onLeave() {
  offset.value = { x: 0, y: 0, active: false }
}

function formatNum(n: number) {
  return (n ?? 0).toLocaleString('en-US')
}
</script>
