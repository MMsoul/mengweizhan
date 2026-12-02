<template>
  <article class="card blog-card">
    <NuxtLink v-if="cover" :to="`/info/${blog.oid}`"><img class="cover" :src="cover" alt="" loading="lazy"></NuxtLink>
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
const props = defineProps<{ blog: BlogListItem; sortName?: string; tagNames?: string[] }>()
const cover = computed(() => resolveCover(props.blog))
const gradient = computed(() => coverGradient(props.sortName))
</script>
