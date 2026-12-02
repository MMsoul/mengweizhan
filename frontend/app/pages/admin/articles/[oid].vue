<template>
  <AdminShell>
    <h1>编辑文章</h1>
    <div v-if="error" class="error-box">{{ error }}</div>
    <BlogEditorForm v-else-if="blog" :initial="blog" />
    <p v-else class="muted">加载中…</p>
  </AdminShell>
</template>

<script setup lang="ts">
import type { BlogDetail } from '~/composables/useApi'
import { useApi } from '~/composables/useApi'
const route = useRoute()
const { get } = useApi()
const blog = ref<BlogDetail | null>(null)
const error = ref('')
try {
  blog.value = await get<BlogDetail>(`/admin/blogs/${route.params.oid}`)
} catch (e: any) {
  error.value = e?.status === 404 ? '没有找到这篇文章' : '文章暂时加载不出来：' + (e?.data?.message || e?.message || '')
}
</script>
