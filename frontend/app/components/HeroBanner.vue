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
        <p class="hero-kicker">{{ dateLabel }}</p>

        <div class="hero-quote-row">
          <button
            type="button"
            class="hero-quote-main"
            title="点击换一签"
            @click="nextQuote"
          >
            {{ currentQuote }}
          </button>
          <span class="hero-seal" aria-hidden="true">栈</span>
        </div>

        <NuxtLink
          v-if="!compact && featured"
          :to="`/info/${featured.oid}`"
          class="hero-latest-pill"
        >
          <span class="hero-latest-tag">最新</span>
          <span class="hero-latest-title">{{ featured.blogTitle }}</span>
          <span class="hero-latest-arrow" aria-hidden="true">→</span>
        </NuxtLink>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import type { BlogListItem } from '~/composables/useApi'

withDefaults(defineProps<{
  compact?: boolean
  featured?: BlogListItem | null
}>(), { compact: false, featured: null })

const DAILY_QUOTES = [
  '山中何事？松花酿酒，春水煎茶。',
  '行到水穷处，坐看云起时。',
  '把复杂的事做简单，把简单的事写清楚。',
  '慢一点没关系，把每一步原理弄透最重要。',
  '一蓑烟雨任平生，也无风雨也无晴。',
  '好代码像好文章，写给机器跑，更写给人读。',
  '醉后不知天在水，满船清梦压星河。',
  '记录一次真实的踩坑，胜过背十遍八股。',
  '松风吹解带，山月照弹琴。',
  '工具日新月异，底层直觉历久弥新。',
  '晚来天欲雪，能饮一杯无？',
  '写下来，才算真正把知识装进了口袋。',
  '青山一道同云雨，明月何曾是两乡。',
  '纸上得来终觉浅，绝知此事要躬行。',
  '长风破浪会有时，直挂云帆济沧海。',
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
  offset.value = { x: Number((-nx * 10).toFixed(1)), y: Number((-ny * 7).toFixed(1)), active: true }
}

function onLeave() {
  offset.value = { x: 0, y: 0, active: false }
}
</script>
