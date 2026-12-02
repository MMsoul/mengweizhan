<template>
  <div class="speed-card">
    <h2>30 秒速读</h2>
    <ol>
      <li v-for="(c, i) in conclusions" :key="i">{{ c }}</li>
    </ol>
    <p class="read-paths">速读约 3 分钟：{{ fastPath }}<br>全文约 {{ fullMinutes }} 分钟：{{ fullPath }}</p>
  </div>
</template>

<script setup lang="ts">
defineProps<{ conclusions: string[]; fastPath?: string; fullPath?: string; fullMinutes?: number }>()
</script>
