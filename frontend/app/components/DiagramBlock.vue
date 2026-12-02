<template>
  <div class="diagram-block">
    <div class="diagram-title">图解：{{ title }}</div>
    <div>{{ description }}</div>
    <div class="muted" style="font-size:12.5px;margin-top:8px">图解占位 — 发布时替换为实际图片或 Mermaid 图</div>
  </div>
</template>

<script setup lang="ts">
defineProps<{ title: string; description: string }>()
</script>
