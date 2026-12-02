<template>
  <section class="hero banner" aria-label="梦伟栈">
    <div class="banner-aurora" aria-hidden="true" />
    <div class="banner-stars" aria-hidden="true" />
    <canvas ref="rainRef" class="banner-rain" aria-hidden="true" />
    <div class="banner-inner">
      <h1 class="banner-title">梦伟栈</h1>
      <p class="banner-slogan">共同学习 · 乐于分享 · 拥抱开源</p>
      <p class="banner-stats">
        <span><b>{{ articleCount }}</b> 篇文章</span>
        <span><b>{{ readCount }}</b> 阅读</span>
        <span><b>{{ questionCount }}</b> 问答</span>
      </p>
    </div>
    <svg class="hero-wave" viewBox="0 0 1440 60" preserveAspectRatio="none" aria-hidden="true">
      <path d="M0,32 C240,62 480,2 720,32 C960,62 1200,2 1440,32 L1440,60 L0,60 Z" fill="#ffffff" />
    </svg>
  </section>
</template>

<script setup lang="ts">
defineProps<{ articleCount: number; readCount: number; questionCount: number }>()

const rainRef = ref<HTMLCanvasElement | null>(null)

onMounted(() => {
  // 减弱动效偏好时不画雨（CSS 也会把 canvas 藏掉）
  if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return
  const canvas = rainRef.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  if (!ctx) return
  let raf = 0
  let drops: { x: number; y: number; len: number; speed: number; opacity: number }[] = []
  const resize = () => {
    const rect = canvas.getBoundingClientRect()
    canvas.width = Math.max(1, Math.floor(rect.width))
    canvas.height = Math.max(1, Math.floor(rect.height))
    drops = Array.from({ length: 70 }, () => ({
      x: Math.random() * canvas.width,
      y: Math.random() * canvas.height,
      len: 10 + Math.random() * 14,
      speed: 3 + Math.random() * 4,
      opacity: 0.15 + Math.random() * 0.35,
    }))
  }
  const tick = () => {
    ctx.clearRect(0, 0, canvas.width, canvas.height)
    ctx.lineWidth = 1
    for (const d of drops) {
      ctx.strokeStyle = `rgba(255,255,255,${d.opacity})`
      ctx.beginPath()
      ctx.moveTo(d.x, d.y)
      ctx.lineTo(d.x - 2, d.y + d.len)
      ctx.stroke()
      d.y += d.speed
      d.x -= 0.6
      if (d.y > canvas.height) { d.y = -d.len; d.x = Math.random() * (canvas.width + 40) }
      if (d.x < -10) d.x = canvas.width + 10
    }
    raf = requestAnimationFrame(tick)
  }
  resize()
  tick()
  window.addEventListener('resize', resize)
  onUnmounted(() => { cancelAnimationFrame(raf); window.removeEventListener('resize', resize) })
})
</script>
