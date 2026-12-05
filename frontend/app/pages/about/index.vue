<template>
  <div class="subpage-wrap narrow">
    <div class="page-intro">
      <h1>关于梦伟栈</h1>
      <p class="muted">{{ slogan }}</p>
    </div>

    <!-- 站长名片与全站概览 -->
    <section class="paper-card about-hero-card">
      <div class="about-author">
        <img class="about-avatar" :src="'/avatar.png'" alt="伟伟爱编程">
        <div class="about-author-info">
          <h2>伟伟爱编程</h2>
          <p class="muted">梦伟栈站长 · Java 后端工程师</p>
          <p class="about-bio">
            {{ summary || '写 Java 后端与 MySQL 原理，折腾好用的 AI 编程工具，也记点线上踩坑日记、电子小玩意与随笔。' }}
          </p>
        </div>
      </div>

      <div class="about-stats">
        <div class="about-stat-item">
          <strong>{{ statsReady ? articleCount : '–' }}</strong>
          <span>篇文章</span>
        </div>
        <div class="about-stat-item">
          <strong>{{ statsReady ? totalReads.toLocaleString('en-US') : '–' }}</strong>
          <span>次阅读</span>
        </div>
        <div class="about-stat-item">
          <strong>{{ statsReady ? subjectCount : '–' }}</strong>
          <span>个专栏</span>
        </div>
        <div class="about-stat-item">
          <strong>{{ statsReady ? sortCount : '–' }}</strong>
          <span>个分类</span>
        </div>
      </div>

      <div class="about-actions">
        <button type="button" class="btn" :disabled="!blogOids.length" @click="goRandomPost">随便看看（随机一篇）</button>
        <NuxtLink to="/subject" class="btn btn-ghost">浏览精选专栏</NuxtLink>
        <NuxtLink to="/tools" class="btn btn-ghost">打开开发工具箱</NuxtLink>
      </div>
    </section>

    <!-- 关于这个小栈 -->
    <section class="paper-card about-section">
      <h3>为什么搭这个小栈</h3>
      <p>
        「梦伟栈」最初只是为了把平时查过的资料、踩过的线上坑和面试整理过的底层笔记留个档。写着写着发现，把一个问题讲到别人也能顺畅看懂，往往是自己真正学透的最好方式。
      </p>
      <p>
        这里没有算法推荐和弹窗打扰，白天是「晨雾宣纸」，入夜是「月夜水阁」。如果你也在写后端、折腾 AI 工具或喜欢安静读点技术长文，希望这里能帮到你。
      </p>
    </section>

    <WechatCard variant="wide" />

    <!-- 常用技术栈与兴趣方向 -->
    <section class="paper-card about-section">
      <h3>常写与常折腾的方向</h3>
      <div class="about-stack-grid">
        <div class="about-stack-group">
          <h4>后端与数据</h4>
          <div class="tag-cloud">
            <span class="tag">Java</span>
            <span class="tag">Spring Boot</span>
            <span class="tag">MySQL</span>
            <span class="tag">Redis</span>
            <span class="tag">JVM 调优</span>
            <span class="tag">高并发排查</span>
          </div>
        </div>
        <div class="about-stack-group">
          <h4>AI 与工程效率</h4>
          <div class="tag-cloud">
            <span class="tag">AI 辅助编码</span>
            <span class="tag">Code Review</span>
            <span class="tag">Nuxt / Vue</span>
            <span class="tag">Docker</span>
            <span class="tag">Linux 运维</span>
          </div>
        </div>
        <div class="about-stack-group">
          <h4>代码之外</h4>
          <div class="tag-cloud">
            <span class="tag">电子技术</span>
            <span class="tag">踩坑日记</span>
            <span class="tag">学习笔记</span>
            <span class="tag">随笔与小说</span>
          </div>
        </div>
      </div>
    </section>

    <!-- 友情链接（有配置时展示） -->
    <section v-if="links.length" class="paper-card about-section">
      <h3>友情链接</h3>
      <div class="about-links-grid">
        <a
          v-for="l in links"
          :key="l.uid"
          :href="l.url"
          target="_blank"
          rel="noopener"
          class="about-link-card"
        >
          <strong>{{ l.title }}</strong>
          <span>{{ l.url }}</span>
        </a>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import type { BlogListItem, BlogSort, Subject } from '~/composables/useApi'
import { unpackList, useApi } from '~/composables/useApi'

useSeoMeta({
  title: '关于 - 梦伟栈',
  description: '关于梦伟栈与站长伟伟爱编程：Java 后端、MySQL、Redis、AI 编程工具分享与个人技术学习记录。',
})

const { get } = useApi()
const { load, slogan, summary } = useSiteSettings()

const statsReady = ref(false)
const articleCount = ref(0)
const totalReads = ref(0)
const subjectCount = ref(0)
const sortCount = ref(0)
const blogOids = ref<number[]>([])
const links = ref<{ uid: string; title: string; url: string }[]>([])

await load()

const [blogsR, subjectsR, sortsR, settingsR] = await Promise.allSettled([
  get('/blogs', { status: 1, page: 1, size: 200 }),
  get('/subjects'),
  get('/sorts'),
  get<any>('/settings'),
])

if (blogsR.status === 'fulfilled') {
  const { items, total } = unpackList<BlogListItem>(blogsR.value)
  articleCount.value = total || items.length
  totalReads.value = items.reduce((sum, b) => sum + (b.clickCount ?? 0), 0)
  blogOids.value = items.map(b => b.oid).filter((oid): oid is number => typeof oid === 'number')
}
if (subjectsR.status === 'fulfilled') {
  subjectCount.value = unpackList<Subject>(subjectsR.value).items.length
}
if (sortsR.status === 'fulfilled') {
  sortCount.value = unpackList<BlogSort>(sortsR.value).items.length
}
if (settingsR.status === 'fulfilled') {
  links.value = (settingsR.value as any)?.links ?? []
}
statsReady.value = true

function goRandomPost() {
  if (!blogOids.value.length) return
  const pick = blogOids.value[Math.floor(Math.random() * blogOids.value.length)]
  navigateTo(`/info/${pick}`)
}
</script>
