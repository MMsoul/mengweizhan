<template>
  <section class="hero banner" aria-label="梦伟栈">
    <div class="banner-aurora" aria-hidden="true" />
    <div class="banner-stars" aria-hidden="true" />
    <canvas ref="rainRef" class="banner-rain" aria-hidden="true" />
    <div class="banner-inner">
      <h1 class="banner-title">梦伟栈</h1>
      <p class="banner-slogan">共同学习 · 乐于分享 · 拥抱开源</p>
      <p class="banner-stats">
        <span><b>{{ ready ? articleCount : '–' }}</b> 篇文章</span>
        <span><b>{{ ready ? readCount : '–' }}</b> 阅读</span>
        <span><b>{{ ready ? questionCount : '–' }}</b> 问答</span>
      </p>
    </div>
    <svg class="hero-wave" viewBox="0 0 1440 60" preserveAspectRatio="none" aria-hidden="true">
      <path d="M0,32 C240,62 480,2 720,32 C960,62 1200,2 1440,32 L1440,60 L0,60 Z" fill="#ffffff" />
    </svg>
  </section>
</template>

<script setup lang="ts">
withDefaults(defineProps<{ articleCount: number; readCount: number; questionCount: number; ready?: boolean }>(), { ready: true })

// ready 为 false 时统计位显示 “–” 占位，不先闪 0（项 20）；
// 首页 SSR 会等 loadSide() 完成再渲染，首屏直出即为真实数字。

const rainRef = ref<HTMLCanvasElement | null>(null)

onMounted(() => {
  // 生产站原样：矩阵字符雨（蓝色等宽字符逐列下落，带拖尾淡化）
  // 参数全部照原站：列宽 22px、字号 14px、字符集 01<>/#{}[]$%&@abcdef、
  // 字符色 rgba(147,197,253,.5)、拖尾 rgba(10,22,40,.14)、节流 66ms、DPR 上限 1.5
  if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) return
  const canvas = rainRef.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  if (!ctx) return
  const dpr = Math.min(window.devicePixelRatio || 1, 1.5)
  const colW = 22 * dpr
  const fontPx = 14 * dpr
  const chars = '01<>/#{}[]$%&@abcdef'
  let cols = 0
  let drops: number[] = []
  let raf = 0
  let last = 0
  let visible = true
  let observer: IntersectionObserver | null = null
  const rows = () => Math.max(1, Math.ceil(canvas.height / fontPx))
  const resize = () => {
    const rect = canvas.getBoundingClientRect()
    canvas.width = Math.max(1, Math.floor(rect.width * dpr))
    canvas.height = Math.max(1, Math.floor(rect.height * dpr))
    cols = Math.ceil(canvas.width / colW)
    // 修复“雨要好几秒才出来”：原来 drops 从 -40~0 行开始（画布上方看不见
    // 的地方），每 66ms 才下落 1 行，最慢一列要 40 帧 ≈ 2.6s 才进画布，
    // 整幅填满要 ~4.6s。改成直接分布在可视高度内，首帧即满画布。
    drops = Array.from({ length: cols }, () => Math.floor(Math.random() * rows()))
  }
  resize()
  const onResize = () => resize()
  window.addEventListener('resize', onResize)
  const draw = (now: number) => {
    if (!visible || document.hidden || now - last < 66) return
    last = now
    ctx.fillStyle = 'rgba(10, 22, 40, 0.14)'
    ctx.fillRect(0, 0, canvas.width, canvas.height)
    ctx.font = `${fontPx}px monospace`
    ctx.fillStyle = 'rgba(147, 197, 253, 0.5)'
    for (let n = 0; n < cols; n++) {
      ctx.fillText(chars[Math.floor(Math.random() * 20)], n * colW, drops[n] * fontPx)
      if (drops[n] * fontPx > canvas.height && Math.random() > 0.975) drops[n] = Math.floor(Math.random() * -20)
      drops[n]++
    }
  }
  const frame = (now: number) => {
    raf = requestAnimationFrame(frame)
    draw(now)
  }
  observer = new IntersectionObserver((entries) => { visible = entries[0]?.isIntersecting ?? true })
  observer.observe(canvas)
  raf = requestAnimationFrame(frame)
  draw(performance.now()) // 首帧同步画一帧，不等下一个 rAF，避免首屏画布空白
  onUnmounted(() => {
    cancelAnimationFrame(raf)
    observer?.disconnect()
    window.removeEventListener('resize', onResize)
  })
})
</script>
