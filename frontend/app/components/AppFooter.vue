<template>
  <footer class="site">
    <div class="inner">
      <div class="foot-top">
        <div class="foot-left">
          <span class="foot-brand">梦伟栈</span>
          <span class="foot-sep" aria-hidden="true">·</span>
          <span class="foot-slogan">共同学习 · 乐于分享 · 拥抱开源</span>
        </div>
        <nav aria-label="页脚导航">
          <NuxtLink to="/">首页</NuxtLink>
          <NuxtLink to="/subject">专栏</NuxtLink>
          <NuxtLink to="/sort">分类</NuxtLink>
          <NuxtLink to="/tools">工具</NuxtLink>
          <NuxtLink to="/about">关于</NuxtLink>
        </nav>
      </div>
      <p class="beian">本站属于个人学习与分享平台<template v-if="recordNum"> · <a href="https://beian.miit.gov.cn/" target="_blank" rel="noopener noreferrer">{{ recordNum }}</a></template></p>
    </div>
  </footer>
</template>

<script setup lang="ts">
const { load, recordNum } = useSiteSettings()
onMounted(() => load())
</script>
