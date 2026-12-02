<template>
  <ul class="check-list">
    <li v-for="(item, i) in local" :key="i" :class="{ done: item.done }">
      <input type="checkbox" :checked="item.done" @change="toggle(i)">
      <span>{{ item.text }}</span>
    </li>
  </ul>
</template>

<script setup lang="ts">
const props = defineProps<{ items: { text: string; done?: boolean }[] }>()
const local = ref(props.items.map(i => ({ ...i })))
function toggle(i: number) { local.value[i].done = !local.value[i].done }
</script>
