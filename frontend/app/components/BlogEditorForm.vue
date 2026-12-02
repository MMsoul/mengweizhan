<template>
  <div>
    <div v-if="error" class="error-box" style="margin-bottom:12px">{{ error }}</div>
    <div class="form-row"><label>文章标题</label><input v-model="form.title" placeholder="文章标题"></div>
    <div class="form-row"><label>摘要（一两句话介绍这篇文章）</label><textarea v-model="form.summary" rows="2" /></div>
    <div class="form-row" style="display:flex;gap:16px">
      <div style="flex:1"><label>分类（可空，默认不选分类）</label>
        <select v-model="form.blogSortUid"><option value="">不选分类</option><option v-for="s in sorts" :key="s.uid" :value="s.uid">{{ s.sortName }}</option></select>
      </div>
      <div style="flex:1"><label>标签</label>
        <select v-model="form.tagUid"><option value="">不选标签</option><option v-for="t in tags" :key="t.uid" :value="t.uid">{{ t.content }}</option></select>
      </div>
    </div>
    <div class="form-row"><label>封面</label>
      <div style="display:flex;gap:10px;align-items:center">
        <input type="file" accept="image/*" @change="onCoverFile">
        <img v-if="coverPreview" :src="coverPreview" style="width:120px;height:80px;object-fit:cover;border-radius:8px" alt="">
        <button v-if="coverPreview" class="btn btn-ghost" type="button" @click="removeCover">移除</button>
      </div>
      <p class="muted" style="font-size:13px">未设置封面时用分类渐变占位图兜底。</p>
    </div>

    <label style="font-size:13.5px;color:var(--ink-soft)">正文 — 速读块编辑器</label>
    <div class="block-palette">
      <button type="button" @click="insertBlock('speedCard')">+ 30 秒速读卡</button>
      <button type="button" @click="insertBlock('conclusion')">+ 一句话结论框</button>
      <button type="button" @click="insertBlock('code')">+ 代码块</button>
      <button type="button" @click="insertBlock('checklist')">+ 速查清单</button>
      <button type="button" @click="insertBlock('diagram')">+ 图解占位</button>
    </div>
    <div class="editor-toolbar">
      <button type="button" @click="exec('bold')"><b>B</b></button>
      <button type="button" @click="exec('italic')"><i>I</i></button>
      <button type="button" @click="exec('formatBlock','h2')">H2</button>
      <button type="button" @click="exec('formatBlock','h3')">H3</button>
      <button type="button" @click="exec('insertUnorderedList')">• 列表</button>
      <button type="button" @click="exec('insertOrderedList')">1. 列表</button>
      <button type="button" @click="exec('formatBlock','blockquote')">引用</button>
      <button type="button" @click="exec('removeFormat')">清除格式</button>
      <button type="button" @click="showSource = !showSource">{{ showSource ? '可视化' : '源码模式' }}</button>
    </div>
    <div v-if="showSource" class="form-row" style="margin-top:0">
      <textarea v-model="sourceHtml" rows="16" style="font-family:monospace;font-size:13px" @input="onSourceInput" />
    </div>
    <div v-else ref="editorRef" class="editor-body" contenteditable="true" data-placeholder="在这里写正文…支持插入速读卡、结论框、代码块、清单、图解占位" v-html="initialHtml" @input="onInput" />

    <div style="margin-top:16px;display:flex;gap:10px">
      <button class="btn" :disabled="saving" @click="submit(1)">发布文章</button>
      <button class="btn btn-ghost" :disabled="saving" @click="submit(0)">存草稿</button>
      <NuxtLink v-if="savedOid" class="btn btn-ghost" :to="`/info/${savedOid}`">查看文章</NuxtLink>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { BlogDetail, BlogSort, Tag } from '~/composables/useApi'
import { useApi } from '~/composables/useApi'

const props = defineProps<{ initial?: BlogDetail | null }>()
const { get, post, put, upload } = useApi()
const sorts = ref<BlogSort[]>([])
const tags = ref<Tag[]>([])
const error = ref('')
const saving = ref(false)
const savedOid = ref<number | null>(null)
const showSource = ref(false)
const sourceHtml = ref('')
const editorRef = ref<HTMLElement | null>(null)
const initialHtml = computed(() => props.initial?.blogContent || '')

const form = reactive({
  title: props.initial?.blogTitle || '',
  summary: props.initial?.blogSummary || '',
  blogSortUid: props.initial?.blogSortUid || '',
  tagUid: props.initial?.tagUid || '',
  fileUid: props.initial?.fileUid || '',
})
const coverPreview = ref(props.initial?.coverUrl || '')

onMounted(async () => {
  try { const r = await get<any>('/sorts'); sorts.value = r.items ?? r.records ?? r ?? [] } catch { /* 忽略 */ }
  try { const r = await get<any>('/tags'); tags.value = r.items ?? r.records ?? r ?? [] } catch { /* 忽略 */ }
})

function exec(cmd: string, value?: string) {
  document.execCommand(cmd, false, value)
  editorRef.value?.focus()
  syncSource()
}
function onInput() { syncSource() }
function syncSource() { if (editorRef.value) sourceHtml.value = editorRef.value.innerHTML }
function onSourceInput() { if (editorRef.value) editorRef.value.innerHTML = sourceHtml.value }

function insertBlock(kind: string) {
  const el = editorRef.value
  if (!el) return
  el.focus()
  const html: Record<string, string> = {
    speedCard: '<div class="speed-card" data-block="speedCard"><h2>30 秒速读</h2><ol><li>结论一</li><li>结论二</li><li>结论三</li><li>结论四</li></ol><p class="read-paths">速读约 3 分钟：只看速读卡和每节结论；全文约 12 分钟：按顺序读完代码和实战</p></div><p></p>',
    conclusion: '<div class="conclusion-box" data-block="conclusion"><b>结论：</b>一句话写清本节的核心结论</div><p></p>',
    code: '<pre data-block="code"><code>// 在这里写代码</code></pre><p></p>',
    checklist: '<ul class="check-list" data-block="checklist"><li><input type="checkbox" disabled> <span>检查项一</span></li><li><input type="checkbox" disabled> <span>检查项二</span></li></ul><p></p>',
    diagram: '<div class="diagram-block" data-block="diagram"><div class="diagram-title">图解：流程图标题</div><div>用一两句话描述这张图要讲什么，发布时替换为实际图片</div></div><p></p>',
  }
  document.execCommand('insertHTML', false, html[kind] || '')
  syncSource()
}

async function onCoverFile(e: Event) {
  const file = (e.target as HTMLInputElement).files?.[0]
  if (!file) return
  try {
    const res = await upload(file)
    form.fileUid = res.uid || res.url || ''
    coverPreview.value = res.url || ''
  } catch {
    error.value = '封面上传失败：上传接口未返回图片地址'
  }
}
function removeCover() { form.fileUid = ''; coverPreview.value = '' }

async function submit(status: number) {
  if (!form.title.trim()) { error.value = '请填写文章标题'; return }
  saving.value = true
  error.value = ''
  try {
    const content = editorRef.value ? editorRef.value.innerHTML : sourceHtml.value
    const body: any = {
      title: form.title,
      summary: form.summary,
      content,
      blog_sort_uid: form.blogSortUid || undefined,
      tag_uids: form.tagUid ? [form.tagUid] : [],
      file_uid: form.fileUid || undefined,
      status,
      is_publish: status,
      author: props.initial?.author || '伟伟',
    }
    let res: any
    if (props.initial?.oid) res = await put(`/admin/blogs/${props.initial.oid}`, body)
    else res = await post('/admin/blogs', body)
    savedOid.value = res?.oid ?? props.initial?.oid ?? null
  } catch (e: any) {
    error.value = e?.data?.message || e?.message || '保存失败'
  } finally { saving.value = false }
}
</script>
