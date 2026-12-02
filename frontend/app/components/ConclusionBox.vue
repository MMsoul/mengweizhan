<template>
  <div class="conclusion-box"><b>结论：</b>{{ text }}</div>
</template>

<script setup lang="ts">
defineProps<{ text: string }>()
</script>
