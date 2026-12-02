<template>
  <footer class="site">
    <div class="inner">
      <p class="foot-brand">梦伟栈</p>
      <p>共同学习 · 乐于分享 · 拥抱开源 —— 学习记录平台。</p>
      <nav aria-label="页脚导航">
        <NuxtLink to="/">首页</NuxtLink>
        <NuxtLink to="/subject">专栏</NuxtLink>
        <NuxtLink to="/sort">分类</NuxtLink>
        <NuxtLink to="/question">问答</NuxtLink>
      </nav>
      <p class="beian">本站属于个人学习与分享平台 · {{ recordNum }}</p>
    </div>
  </footer>
</template>

<script setup lang="ts">
const { load, recordNum } = useSiteSettings()
onMounted(() => load())
</script>
