<template>
  <!-- 生产站竖排卡片：封面（字母字形）+ 日期 + h3 标题 + 阅读/评论 + 标签 -->
  <article v-if="layout === 'grid'" class="post-card">
    <NuxtLink v-if="cover" :to="`/info/${blog.oid}`" class="cover" :aria-label="blog.blogTitle">
      <img :src="cover" :alt="`${blog.blogTitle}封面`" :loading="index < 3 ? 'eager' : 'lazy'" :fetchpriority="index < 3 ? 'high' : undefined">
    </NuxtLink>
    <NuxtLink v-else :to="`/info/${blog.oid}`" class="cover" :class="`cov-${index % 6}`" :aria-label="blog.blogTitle">
      <span class="cover-glyph">{{ glyph }}</span>
    </NuxtLink>
    <div class="post-body">
      <p v-if="sortName" class="post-sort">
        <NuxtLink v-if="sortUid" :to="{ path: '/', query: { sortUid } }">{{ sortName }}</NuxtLink>
        <span v-else>{{ sortName }}</span>
      </p>
      <p class="post-date">{{ formatDate(blog.createTime) }}</p>
      <h3><NuxtLink :to="`/info/${blog.oid}`">{{ blog.blogTitle }}</NuxtLink></h3>
      <p class="post-meta">
        <span>👁 阅读 <b>{{ blog.clickCount ?? 0 }}</b></span>
        <span>💬 评论 <b>{{ blog.commentCount ?? 0 }}</b></span>
      </p>
      <p v-if="tagNames?.length" class="post-tags">
        <NuxtLink v-for="t in tagNames" :key="t" class="tag" to="/">{{ t }}</NuxtLink>
      </p>
    </div>
  </article>
  <!-- 横排卡片（文章页“相关文章”用） -->
  <article v-else class="card blog-card">
    <NuxtLink v-if="cover" :to="`/info/${blog.oid}`"><img class="cover" :src="cover" :alt="`${blog.blogTitle}封面`" loading="lazy"></NuxtLink>
    <div v-else class="cover" :style="{ background: gradient }" />
    <div>
      <h2><NuxtLink :to="`/info/${blog.oid}`">{{ blog.blogTitle }}</NuxtLink></h2>
      <p class="muted" style="margin:0 0 8px">{{ blog.blogSummary }}</p>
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
import { coverGradient, resolveCover } from '~/utils/covers'
import { formatDate } from '~/utils/site'
const props = withDefaults(defineProps<{
  blog: BlogListItem
  sortName?: string
  sortUid?: string
  tagNames?: string[]
  layout?: 'grid' | 'row'
  index?: number
}>(), { layout: 'grid', index: 0 })
const cover = computed(() => resolveCover(props.blog))
const gradient = computed(() => coverGradient(props.sortName))
// 封面字母：标题首字符（生产站做法，如 "AI 编程…" → "A"）
const glyph = computed(() => (props.blog.blogTitle || '?').trim().charAt(0) || '?')
</script>
