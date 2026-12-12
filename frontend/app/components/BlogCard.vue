<template>
  <!-- 置顶精选大横卡 -->
  <article
    v-if="layout === 'featured'"
    class="paper-card featured-card"
    @mouseenter="onPrefetch"
    @mouseleave="onCancelPrefetch"
    @focusin="onPrefetch"
  >
    <NuxtLink :to="`/info/${blog.oid}`" class="cover-box featured-cover" :aria-label="blog.blogTitle">
      <img v-if="cover" :src="cover" :alt="`${blog.blogTitle}封面`" loading="eager" fetchpriority="high" decoding="async">
      <div v-else class="cover-fallback" :class="`cov-${index % 6}`">
        <span class="cover-fallback-sort">{{ sortName || '精选文章' }}</span>
        <strong class="cover-fallback-title">{{ blog.blogTitle }}</strong>
      </div>
    </NuxtLink>
    <div class="featured-body">
      <div class="post-eyebrow">
        <span class="featured-badge">最新精选</span>
        <NuxtLink v-if="sortName && sortUid" :to="{ path: '/', query: { sortUid } }" class="post-sort-link">{{ sortName }}</NuxtLink>
        <span v-else-if="sortName" class="post-sort-link">{{ sortName }}</span>
        <span class="post-dot">·</span>
        <span class="post-date">{{ formatDate(blog.createTime) }}</span>
      </div>
      <h2 class="featured-title"><NuxtLink :to="`/info/${blog.oid}`">{{ blog.blogTitle }}</NuxtLink></h2>
      <p v-if="blog.blogSummary" class="post-summary">{{ blog.blogSummary }}</p>
      <div class="featured-foot">
        <span class="post-meta">阅读 <b>{{ blog.clickCount ?? 0 }}</b> · 评论 <b>{{ blog.commentCount ?? 0 }}</b></span>
        <NuxtLink :to="`/info/${blog.oid}`" class="read-more-link">读这一篇 →</NuxtLink>
      </div>
    </div>
  </article>

  <!-- 杂志图文列表（左文右图） -->
  <article
    v-else-if="layout === 'list'"
    class="paper-card list-post-card"
    @mouseenter="onPrefetch"
    @mouseleave="onCancelPrefetch"
    @focusin="onPrefetch"
  >
    <div class="list-post-body">
      <div class="post-eyebrow">
        <NuxtLink v-if="sortName && sortUid" :to="{ path: '/', query: { sortUid } }" class="post-sort-link">{{ sortName }}</NuxtLink>
        <span v-else-if="sortName" class="post-sort-link">{{ sortName }}</span>
        <span v-if="sortName" class="post-dot">·</span>
        <span class="post-date">{{ formatDate(blog.createTime) }}</span>
      </div>
      <h3 class="post-title"><NuxtLink :to="`/info/${blog.oid}`">{{ blog.blogTitle }}</NuxtLink></h3>
      <p v-if="blog.blogSummary" class="post-summary">{{ blog.blogSummary }}</p>
      <div class="list-post-foot">
        <div v-if="tagNames?.length" class="post-tags">
          <span v-for="t in tagNames.slice(0, 3)" :key="t" class="tag">{{ t }}</span>
        </div>
        <span class="post-meta">阅读 <b>{{ blog.clickCount ?? 0 }}</b> · 评论 <b>{{ blog.commentCount ?? 0 }}</b></span>
      </div>
    </div>
    <NuxtLink :to="`/info/${blog.oid}`" class="cover-box list-post-cover" :aria-label="blog.blogTitle">
      <img v-if="cover" :src="cover" :alt="`${blog.blogTitle}封面`" :loading="index < 3 ? 'eager' : 'lazy'" :fetchpriority="index < 3 ? 'high' : undefined" decoding="async">
      <div v-else class="cover-fallback" :class="`cov-${index % 6}`">
        <span class="cover-fallback-sort">{{ sortName || '文章' }}</span>
        <strong class="cover-fallback-title">{{ blog.blogTitle }}</strong>
      </div>
    </NuxtLink>
  </article>

  <!-- 双列卡片 -->
  <article
    v-else-if="layout === 'grid'"
    class="paper-card post-card"
    @mouseenter="onPrefetch"
    @mouseleave="onCancelPrefetch"
    @focusin="onPrefetch"
  >
    <div class="post-card-cover-wrap">
      <NuxtLink :to="`/info/${blog.oid}`" class="cover-box post-card-cover" :aria-label="blog.blogTitle">
        <img v-if="cover" :src="cover" :alt="`${blog.blogTitle}封面`" :loading="index < 3 ? 'eager' : 'lazy'" :fetchpriority="index < 3 ? 'high' : undefined" decoding="async">
        <div v-else class="cover-fallback" :class="`cov-${index % 6}`">
          <span class="cover-fallback-sort">{{ sortName || '文章' }}</span>
          <strong class="cover-fallback-title">{{ blog.blogTitle }}</strong>
        </div>
      </NuxtLink>
    </div>
    <div class="post-body">
      <div class="post-eyebrow between">
        <NuxtLink v-if="sortName && sortUid" :to="{ path: '/', query: { sortUid } }" class="post-sort-link">{{ sortName }}</NuxtLink>
        <span v-else-if="sortName" class="post-sort-link">{{ sortName }}</span>
        <span class="post-date">{{ formatDate(blog.createTime) }}</span>
      </div>
      <h3 class="post-title"><NuxtLink :to="`/info/${blog.oid}`">{{ blog.blogTitle }}</NuxtLink></h3>
      <p v-if="blog.blogSummary" class="post-summary">{{ blog.blogSummary }}</p>
      <div class="post-card-foot">
        <span class="post-meta">阅读 <b>{{ blog.clickCount ?? 0 }}</b> · 评论 <b>{{ blog.commentCount ?? 0 }}</b></span>
      </div>
    </div>
  </article>

  <!-- 横排卡片（文章页“相关文章”用） -->
  <article
    v-else
    class="paper-card blog-card"
    @mouseenter="onPrefetch"
    @mouseleave="onCancelPrefetch"
    @focusin="onPrefetch"
  >
    <NuxtLink :to="`/info/${blog.oid}`" class="cover-box blog-card-cover" :aria-label="blog.blogTitle">
      <img v-if="cover" :src="cover" :alt="`${blog.blogTitle}封面`" loading="lazy" decoding="async">
      <div v-else class="cover-fallback" :style="{ background: gradient }">
        <span class="cover-fallback-sort">{{ sortName || '相关文章' }}</span>
      </div>
    </NuxtLink>
    <div class="blog-card-body">
      <h3><NuxtLink :to="`/info/${blog.oid}`">{{ blog.blogTitle }}</NuxtLink></h3>
      <p v-if="blog.blogSummary" class="post-summary">{{ blog.blogSummary }}</p>
      <div class="meta">
        <span>{{ formatDate(blog.createTime) }}</span>
        <span>阅读 {{ blog.clickCount ?? 0 }}</span>
        <span>评论 {{ blog.commentCount ?? 0 }}</span>
        <span v-if="sortName">{{ sortName }}</span>
        <span v-for="t in tagNames" :key="t" class="tag">{{ t }}</span>
      </div>
    </div>
  </article>
</template>

<script setup lang="ts">
import type { BlogListItem } from '~/composables/useApi'
import { resolveAssetUrl } from '~/utils/assets'
import { coverGradient, resolveCover } from '~/utils/covers'
import { formatDate } from '~/utils/site'

const props = withDefaults(defineProps<{
  blog: BlogListItem
  sortName?: string
  sortUid?: string
  tagNames?: string[]
  layout?: 'featured' | 'list' | 'grid' | 'row'
  index?: number
}>(), { layout: 'list', index: 0 })

const config = useRuntimeConfig()
const { prefetchBlog, cancelPrefetchBlog } = useBlogStore()

function onPrefetch() {
  prefetchBlog(props.blog.oid)
}
function onCancelPrefetch() {
  cancelPrefetchBlog(props.blog.oid)
}

const cover = computed(() => resolveAssetUrl(resolveCover(props.blog), String(config.public.assetBase || '')))
const gradient = computed(() => coverGradient(props.sortName))
</script>
