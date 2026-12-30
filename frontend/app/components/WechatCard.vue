<template>
  <section class="paper-card wechat-card" :class="variant === 'compact' ? 'wechat-card--compact' : 'wechat-card--wide'">
    <div class="wechat-qr-box">
      <img :src="'/wechat-qr.jpg'" alt="微信公众号梦伟栈二维码" loading="lazy">
    </div>
    <div class="wechat-copy">
      <div class="wechat-head">
        <span class="wechat-badge">公众号</span>
        <h3>梦伟栈</h3>
      </div>
      <p class="wechat-desc">
        AI 日报每天送达，后端工程师视角过滤 AI 动态；每周还有 AI 编程与 Java 工程深度文。
      </p>
      <p class="wechat-tip">微信扫码关注，或搜一搜「梦伟栈」</p>
    </div>
  </section>
</template>

<script setup lang="ts">
withDefaults(defineProps<{
  variant?: 'compact' | 'wide'
}>(), {
  variant: 'wide',
})
</script>
