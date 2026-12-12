<template>
  <div class="article-body">
    <template v-for="(block, i) in blocks" :key="i">
      <SpeedReadCard v-if="block.type === 'speedCard'" :conclusions="block.conclusions" :fast-path="block.fastPath" :full-path="block.fullPath" :full-minutes="fullMinutes" />
      <h2 v-else-if="block.type === 'heading' && block.level === 2" :id="block.id">{{ block.text }}</h2>
      <h3 v-else-if="block.type === 'heading'" :id="block.id">{{ block.text }}</h3>
      <p v-else-if="block.type === 'paragraph'" v-html="rewriteHtml(block.html)" />
      <ConclusionBox v-else-if="block.type === 'conclusion'" :text="block.text" />
      <CodeBlock v-else-if="block.type === 'code'" :code="block.code" :lang="block.lang" />
      <div v-else-if="block.type === 'table'" v-html="rewriteHtml(block.html)" />
      <blockquote v-else-if="block.type === 'quote'" v-html="rewriteHtml(block.html)" />
      <CheckList v-else-if="block.type === 'checklist'" :items="block.items" />
      <DiagramBlock v-else-if="block.type === 'diagram'" :title="block.title" :description="block.description" />
      <figure v-else-if="block.type === 'image' && block.src" class="article-figure" :class="{ 'is-loaded': loadedImgs[i] }">
        <img
          :src="resolveImg(block.src)"
          :alt="block.caption || altFallback || '文章配图'"
          loading="lazy"
          decoding="async"
          @load="markLoaded(i)"
          @error="markLoaded(i)"
        >
        <figcaption v-if="block.caption">{{ block.caption }}</figcaption>
      </figure>
      <div v-else-if="block.type === 'html'" v-html="rewriteHtml(block.html)" />
    </template>
  </div>
</template>

<script setup lang="ts">
import type { Block } from '~/utils/contentBlocks'
import { resolveAssetUrl, rewriteHtmlUploads } from '~/utils/assets'

defineProps<{ blocks: Block[]; fullMinutes?: number; altFallback?: string }>()
const config = useRuntimeConfig()
const assetBase = computed(() => String(config.public.assetBase || ''))
const loadedImgs = reactive<Record<number, boolean>>({})

function resolveImg(src: string) {
  return resolveAssetUrl(src, assetBase.value)
}
function rewriteHtml(html: string) {
  return rewriteHtmlUploads(html, assetBase.value)
}
function markLoaded(idx: number) {
  loadedImgs[idx] = true
}
</script>
