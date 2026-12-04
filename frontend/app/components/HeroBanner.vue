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
      <div class="hero-copy">
        <div class="hero-title-row">
          <h1 class="hero-title">梦伟栈</h1>
          <span class="hero-seal" aria-hidden="true">栈</span>
          <span v-if="compact" class="hero-compact-slogan">共同学习 · 乐于分享 · 拥抱开源</span>
        </div>

        <template v-if="!compact">
          <p class="hero-slogan">共同学习 · 乐于分享 · 拥抱开源</p>
          <p class="hero-lead">
            写 Java 后端与 MySQL 原理，折腾好用的 AI 工具，也记点踩坑日记、电子小玩意与随笔。
          </p>
        </template>

        <div class="hero-bottom-row">
          <form class="hero-search" role="search" @submit.prevent="submitHeroSearch">
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><circle cx="11" cy="11" r="8" /><path d="m21 21-4.3-4.3" /></svg>
            <input
              v-model="searchText"
              type="search"
              placeholder="搜索文章、专栏或标签，如「MySQL」「AI」…"
              aria-label="搜索全站文章"
            >
            <button type="submit">搜索</button>
          </form>

          <p v-if="!compact" class="hero-stats">
            <span><b>{{ ready ? articleCount : '–' }}</b> 篇文章</span>
            <i aria-hidden="true">·</i>
            <span><b>{{ ready ? formatNum(readCount) : '–' }}</b> 次阅读</span>
            <i aria-hidden="true">·</i>
            <span><b>{{ ready ? questionCount : '–' }}</b> 条问答</span>
          </p>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
withDefaults(defineProps<{
  articleCount: number
  readCount: number
  questionCount: number
  ready?: boolean
  compact?: boolean
}>(), { ready: true, compact: false })

const route = useRoute()
const searchText = ref(String(route.query.keyword || ''))
const stageRef = ref<HTMLElement | null>(null)
const offset = ref({ x: 0, y: 0, active: false })
const reducedMotion = ref(false)

onMounted(() => {
  reducedMotion.value = window.matchMedia('(prefers-reduced-motion: reduce)').matches
})

watch(() => route.query.keyword, (val) => {
  searchText.value = String(val || '')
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

function submitHeroSearch() {
  navigateTo({ path: '/', query: searchText.value.trim() ? { keyword: searchText.value.trim() } : {} })
}

function formatNum(n: number) {
  return (n ?? 0).toLocaleString('en-US')
}
</script>
