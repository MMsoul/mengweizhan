<template>
  <div class="hero-wrap" :class="{ 'has-daily': !!latestIssue }">
    <button
      ref="stageRef"
      type="button"
      class="hero-frame"
      :aria-label="theme === 'night' ? '梦伟栈月夜水阁画卷，点击切换晨雾宣纸' : '梦伟栈晨雾宣纸画卷，点击切换月夜水阁'"
      @click="toggleTheme"
      @mousemove="onMove"
      @mouseleave="onLeave"
    >
      <span class="hero-art hero-art-night" :style="parallaxStyle" aria-hidden="true" />
      <span class="hero-art hero-art-dawn" :style="parallaxStyle" aria-hidden="true" />
      <span class="hero-frame-vignette" aria-hidden="true" />
      <span class="hero-frame-caption">
        <span class="hero-seal" aria-hidden="true">梦</span>
        <span>{{ theme === 'night' ? '月夜水阁 · 点画换天色' : '晨雾宣纸 · 点画换天色' }}</span>
      </span>
    </button>

    <!-- AI 日报浮层卡（2026-12-14 改版）：只显示最新一期、不轮播，左下小号毛玻璃卡；
         卡外点击仍触发点画换天色，卡片点击进 /daily 日报专属页 -->
    <NuxtLink
      v-if="latestIssue"
      class="hero-daily-card"
      to="/daily"
      :aria-label="`AI 日报 ${latestIssue.dateLabel}：${latestIssue.headline}，点击查看今日日报`"
    >
      <span class="hero-daily-label">
        <span class="hero-daily-live-dot" aria-hidden="true" />
        AI 日报 · {{ latestIssue.dateLabel }}
      </span>
      <span class="hero-daily-headline">{{ latestIssue.headline }}</span>
      <span class="hero-daily-foot">今日动态 · 3 分钟读完 →</span>
    </NuxtLink>
  </div>
</template>

<script setup lang="ts">
import { AI_DAILY_SUBJECT_UID, parseDailyTitle } from '~/utils/aiDaily'

const { theme, toggleTheme } = useTheme()

const stageRef = ref<HTMLElement | null>(null)
const offset = ref({ x: 0, y: 0, active: false })
const reducedMotion = ref(false)

onMounted(() => {
  reducedMotion.value = window.matchMedia('(prefers-reduced-motion: reduce)').matches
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

/* ---------- AI 日报浮层卡（只显示最新一期） ----------
 * 数据：AI 日报专栏最新一期，标题解析日期与主头条（兼容拼三条头条的新格式，
 * 只取第一条）。SSR 渲染，无布局抖动；拉取失败或最新一期距今超过 3 天时
 * 整卡不显示，只剩水墨画。卡片点击进 /daily。 */
interface DailyIssue {
  oid: number
  dateLabel: string
  headline: string
}

const { data: dailyData } = await useAsyncData<DailyIssue | null>('hero-ai-daily', async () => {
  try {
    const api = useApi()
    const res = await api.get<any>(`/subjects/${AI_DAILY_SUBJECT_UID}`)
    const items: any[] = Array.isArray(res?.items) ? res.items : []
    const latest = items
      .filter(it => Number(it.blogOid) > 0 && (it.title || it.blogTitle))
      .sort((a, b) => Number(b.blogOid) - Number(a.blogOid))[0]
    if (!latest) return null

    const parsed = parseDailyTitle(String(latest.title || latest.blogTitle))

    // 防停更显旧：最新一期距今（Asia/Shanghai 日历日）超过 3 天则整卡隐藏
    if (parsed.date) {
      const today = new Intl.DateTimeFormat('en-CA', {
        timeZone: 'Asia/Shanghai',
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
      }).format(new Date())
      const diffDays = Math.round(
        (Date.parse(`${today}T00:00:00Z`) - Date.parse(`${parsed.date}T00:00:00Z`)) / 86400000,
      )
      if (diffDays > 3) return null
    }

    return { oid: Number(latest.blogOid), dateLabel: parsed.dateLabel, headline: parsed.headline }
  }
  catch {
    return null
  }
})

const latestIssue = computed<DailyIssue | null>(() => dailyData.value || null)
</script>
