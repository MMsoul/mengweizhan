<template>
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
</template>

<script setup lang="ts">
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
</script>
