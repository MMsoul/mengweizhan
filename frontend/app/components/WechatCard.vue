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
        每周两篇，只写自己真跑过、真接进项目的 AI 编程实测、大模型 API 接入与 Java 工程踩坑记录。
      </p>
      <p class="wechat-tip">微信扫码或搜一搜「梦伟栈」 · 回复 <b>工具</b> 领免费工具箱</p>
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
