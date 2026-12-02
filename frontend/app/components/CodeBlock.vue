<template>
  <div class="code-block">
    <button class="copy-btn" @click="copy">{{ copied ? '已复制' : '复制代码' }}</button>
    <pre><code>{{ code }}</code></pre>
  </div>
</template>

<script setup lang="ts">
const props = defineProps<{ code: string; lang?: string }>()
const copied = ref(false)
async function copy() {
  try { await navigator.clipboard.writeText(props.code) } catch {
    const ta = document.createElement('textarea')
    ta.value = props.code
    document.body.appendChild(ta)
    ta.select()
    document.execCommand('copy')
    ta.remove()
  }
  copied.value = true
  setTimeout(() => { copied.value = false }, 1500)
}
</script>
