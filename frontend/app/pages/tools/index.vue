<template>
  <div class="subpage-wrap">
    <div class="page-intro">
      <h1>开发工具箱</h1>
      <p class="muted">纯浏览器本地计算，不上传任何数据——收几个 Java 后端与日常排障高频用到的顺手工具。</p>
    </div>

    <div class="chips" role="tablist" aria-label="工具切换">
      <button
        v-for="tab in TABS"
        :key="tab.id"
        type="button"
        role="tab"
        class="chip"
        :class="{ active: activeTab === tab.id }"
        :aria-selected="activeTab === tab.id"
        @click="activeTab = tab.id"
      >
        {{ tab.label }}
      </button>
    </div>

    <!-- 1. JSON 格式化 / 压缩 / 转 Java 实体类 -->
    <section v-if="activeTab === 'json'" class="paper-card tool-panel">
      <div class="tool-toolbar">
        <button type="button" class="btn tool-btn" @click="formatJson(2)">美化（2空格）</button>
        <button type="button" class="btn btn-ghost tool-btn" @click="formatJson(4)">美化（4空格）</button>
        <button type="button" class="btn btn-ghost tool-btn" @click="minifyJson">压缩</button>
        <button type="button" class="btn btn-ghost tool-btn" @click="sortJsonKeys">键名排序</button>
        <button type="button" class="btn btn-ghost tool-btn" @click="generateJavaPojo">生成 Java 类</button>
        <label class="tool-check">
          <input v-model="javaLombok" type="checkbox">
          <span>Lombok @Data</span>
        </label>
        <button type="button" class="btn btn-ghost tool-btn tool-push" @click="loadJsonSample">填入示例</button>
        <button type="button" class="btn btn-ghost tool-btn" @click="copyText(jsonOutput || jsonInput, '已复制')">复制结果</button>
      </div>

      <p v-if="jsonError" class="tool-error">{{ jsonError }}</p>

      <div class="tool-split">
        <div class="tool-col">
          <label class="tool-label" for="json-in">输入 JSON</label>
          <textarea
            id="json-in"
            v-model="jsonInput"
            class="tool-code"
            rows="14"
            spellcheck="false"
            placeholder="粘贴 JSON 内容，例如 {&quot;user_id&quot;: 1001, &quot;user_name&quot;: &quot;伟伟&quot;}"
          />
        </div>
        <div class="tool-col">
          <label class="tool-label" for="json-out">{{ jsonOutLabel }}</label>
          <textarea
            id="json-out"
            :value="jsonOutput"
            class="tool-code"
            rows="14"
            spellcheck="false"
            readonly
            placeholder="点击上方按钮查看格式化结果或生成的 Java 实体类"
          />
        </div>
      </div>
    </section>

    <!-- 2. 时间戳互转 -->
    <section v-else-if="activeTab === 'time'" class="paper-card tool-panel">
      <div class="time-now-bar">
        <div>
          <span class="muted">当前时间：</span>
          <strong class="mono">{{ nowFormatted }}</strong>
        </div>
        <div class="time-now-actions">
          <button type="button" class="tag tag-btn mono" @click="copyText(String(nowSec), '已复制秒级时间戳')">秒：{{ nowSec }}</button>
          <button type="button" class="tag tag-btn mono" @click="copyText(String(nowMs), '已复制毫秒时间戳')">毫秒：{{ nowMs }}</button>
          <button type="button" class="btn btn-ghost tool-btn" @click="clockPaused = !clockPaused">{{ clockPaused ? '继续' : '暂停' }}</button>
        </div>
      </div>

      <div class="tool-split">
        <div class="tool-box">
          <h2 class="tool-subhead">时间戳 → 日期时间</h2>
          <div class="tool-inline-row">
            <input v-model="tsInput" type="text" class="tool-input mono" placeholder="输入 10 位秒或 13 位毫秒时间戳">
            <button type="button" class="btn tool-btn" @click="tsInput = String(nowMs)">填入当前</button>
          </div>
          <div v-if="tsParsed.error" class="tool-error">{{ tsParsed.error }}</div>
          <div v-else-if="tsParsed.local" class="tool-kv-list">
            <div class="tool-kv"><span>本地时间</span><code class="mono">{{ tsParsed.local }}</code><button type="button" class="tag tag-btn" @click="copyText(tsParsed.local, '已复制')">复制</button></div>
            <div class="tool-kv"><span>北京时间 (UTC+8)</span><code class="mono">{{ tsParsed.beijing }}</code><button type="button" class="tag tag-btn" @click="copyText(tsParsed.beijing, '已复制')">复制</button></div>
            <div class="tool-kv"><span>ISO 8601</span><code class="mono">{{ tsParsed.iso }}</code><button type="button" class="tag tag-btn" @click="copyText(tsParsed.iso, '已复制')">复制</button></div>
            <div class="tool-kv"><span>识别精度</span><span>{{ tsParsed.unit }}</span></div>
          </div>
        </div>

        <div class="tool-box">
          <h2 class="tool-subhead">日期时间 → 时间戳</h2>
          <div class="tool-inline-row">
            <input v-model="dateInput" type="text" class="tool-input mono" placeholder="例如 2026-12-05 14:30:00">
            <button type="button" class="btn tool-btn" @click="dateInput = nowFormatted">填入当前</button>
          </div>
          <div v-if="dateParsed.error" class="tool-error">{{ dateParsed.error }}</div>
          <div v-else-if="dateParsed.sec" class="tool-kv-list">
            <div class="tool-kv"><span>秒级 (10位)</span><code class="mono">{{ dateParsed.sec }}</code><button type="button" class="tag tag-btn" @click="copyText(dateParsed.sec, '已复制秒级时间戳')">复制</button></div>
            <div class="tool-kv"><span>毫秒级 (13位)</span><code class="mono">{{ dateParsed.ms }}</code><button type="button" class="tag tag-btn" @click="copyText(dateParsed.ms, '已复制毫秒时间戳')">复制</button></div>
          </div>
        </div>
      </div>
    </section>

    <!-- 3. SQL IN 批量拼接 -->
    <section v-else-if="activeTab === 'sql'" class="paper-card tool-panel">
      <div class="tool-toolbar">
        <button type="button" class="btn tool-btn" :class="{ 'btn-ghost': sqlMode !== 'single' }" @click="sqlMode = 'single'">单引号 ('a','b')</button>
        <button type="button" class="btn tool-btn" :class="{ 'btn-ghost': sqlMode !== 'number' }" @click="sqlMode = 'number'">数字 (1,2)</button>
        <button type="button" class="btn tool-btn" :class="{ 'btn-ghost': sqlMode !== 'double' }" @click="sqlMode = 'double'">双引号 ("a","b")</button>
        <button type="button" class="btn tool-btn" :class="{ 'btn-ghost': sqlMode !== 'plain' }" @click="sqlMode = 'plain'">仅逗号分隔</button>
        <label class="tool-check">
          <input v-model="sqlDedup" type="checkbox">
          <span>自动去重</span>
        </label>
        <span class="muted tool-stat">有效项：<b>{{ sqlResult.count }}</b> 条</span>
        <button type="button" class="btn btn-ghost tool-btn tool-push" @click="copyText(sqlResult.text, '已复制 SQL 拼接结果')">复制结果</button>
      </div>

      <div class="tool-split">
        <div class="tool-col">
          <label class="tool-label" for="sql-in">粘贴一列 ID 或字段值（支持换行 / 逗号 / 空格 / Tab）</label>
          <textarea
            id="sql-in"
            v-model="sqlInput"
            class="tool-code"
            rows="12"
            spellcheck="false"
            placeholder="10001&#10;10002&#10;10003"
          />
        </div>
        <div class="tool-col">
          <label class="tool-label" for="sql-out">拼接结果</label>
          <textarea
            id="sql-out"
            :value="sqlResult.text"
            class="tool-code"
            rows="12"
            spellcheck="false"
            readonly
          />
        </div>
      </div>
    </section>

    <!-- 4. Base64 / URL / Unicode 编解码 -->
    <section v-else-if="activeTab === 'codec'" class="paper-card tool-panel">
      <div class="tool-toolbar">
        <button type="button" class="btn tool-btn" @click="runCodec('b64enc')">Base64 编码</button>
        <button type="button" class="btn btn-ghost tool-btn" @click="runCodec('b64dec')">Base64 解码</button>
        <button type="button" class="btn btn-ghost tool-btn" @click="runCodec('urlenc')">URL 编码</button>
        <button type="button" class="btn btn-ghost tool-btn" @click="runCodec('urldec')">URL 解码</button>
        <button type="button" class="btn btn-ghost tool-btn" @click="runCodec('unienc')">转 Unicode</button>
        <button type="button" class="btn btn-ghost tool-btn" @click="runCodec('unidec')">Unicode 转中文</button>
        <button type="button" class="btn btn-ghost tool-btn tool-push" @click="copyText(codecOutput, '已复制')">复制结果</button>
      </div>

      <p v-if="codecError" class="tool-error">{{ codecError }}</p>

      <div class="tool-split">
        <div class="tool-col">
          <label class="tool-label" for="codec-in">原始内容</label>
          <textarea
            id="codec-in"
            v-model="codecInput"
            class="tool-code"
            rows="10"
            spellcheck="false"
            placeholder="输入要编码或解码的文本（完美支持 UTF-8 中文）"
          />
        </div>
        <div class="tool-col">
          <label class="tool-label" for="codec-out">转换结果</label>
          <textarea
            id="codec-out"
            :value="codecOutput"
            class="tool-code"
            rows="10"
            spellcheck="false"
            readonly
          />
        </div>
      </div>
    </section>

    <!-- 5. 正则实时测试 -->
    <section v-else class="paper-card tool-panel">
      <div class="tool-toolbar">
        <span class="muted" style="font-size:13px">常用预设：</span>
        <button
          v-for="p in REGEX_PRESETS"
          :key="p.name"
          type="button"
          class="tag tag-btn"
          @click="applyRegexPreset(p)"
        >
          {{ p.name }}
        </button>
      </div>

      <div class="tool-inline-row" style="margin-bottom:14px">
        <input v-model="regexPattern" type="text" class="tool-input mono" placeholder="输入正则表达式，如 \d{4}-\d{2}-\d{2}">
        <label class="tool-check"><input v-model="regexFlags.g" type="checkbox"><span>g</span></label>
        <label class="tool-check"><input v-model="regexFlags.i" type="checkbox"><span>i</span></label>
        <label class="tool-check"><input v-model="regexFlags.m" type="checkbox"><span>m</span></label>
      </div>

      <p v-if="regexResult.error" class="tool-error">{{ regexResult.error }}</p>

      <div class="tool-split">
        <div class="tool-col">
          <label class="tool-label" for="regex-text">测试文本</label>
          <textarea
            id="regex-text"
            v-model="regexText"
            class="tool-code"
            rows="9"
            spellcheck="false"
          />
        </div>
        <div class="tool-col">
          <label class="tool-label">匹配高亮（共命中 <b>{{ regexResult.matches.length }}</b> 处）</label>
          <div class="tool-highlight-box mono">
            <template v-for="(seg, idx) in regexResult.segments" :key="idx">
              <mark v-if="seg.hit" class="tool-mark">{{ seg.text }}</mark>
              <span v-else>{{ seg.text }}</span>
            </template>
          </div>
          <div v-if="regexResult.matches.length" class="tool-match-list">
            <span v-for="(m, idx) in regexResult.matches.slice(0, 20)" :key="idx" class="tag mono">{{ m }}</span>
          </div>
        </div>
      </div>
    </section>

    <div v-if="toast" class="tool-toast" role="status">{{ toast }}</div>
  </div>
</template>

<script setup lang="ts">
useSeoMeta({
  title: '开发工具箱 - 梦伟栈',
  description: '梦伟栈常用在线开发工具箱：JSON 格式化与生成 Java 实体类、时间戳互转、SQL IN 批量拼接、Base64/URL/Unicode 编解码、正则实时测试。',
})

const TABS = [
  { id: 'json', label: 'JSON / 转 Java 类' },
  { id: 'time', label: '时间戳互转' },
  { id: 'sql', label: 'SQL IN 拼接' },
  { id: 'codec', label: '编解码' },
  { id: 'regex', label: '正则测试' },
] as const

const activeTab = ref<(typeof TABS)[number]['id']>('json')

// 通用复制与轻提示
const toast = ref('')
let toastTimer: ReturnType<typeof setTimeout> | null = null
function showToast(msg: string) {
  toast.value = msg
  if (toastTimer) clearTimeout(toastTimer)
  toastTimer = setTimeout(() => { toast.value = '' }, 1800)
}
async function copyText(text: string, tip: string) {
  if (!text) return
  try {
    await navigator.clipboard.writeText(text)
    showToast(tip)
  } catch {
    showToast('请手动选中复制')
  }
}

// ---- 1. JSON & Java POJO ----
const jsonInput = ref(`{
  "order_id": 202612050001,
  "user_name": "伟伟",
  "amount": 99.5,
  "paid": true,
  "tags": ["Java", "MySQL", "AI"]
}`)
const jsonOutput = ref('')
const jsonOutLabel = ref('输出结果')
const jsonError = ref('')
const javaLombok = ref(true)

function parseJsonInput(): any | null {
  jsonError.value = ''
  try {
    return JSON.parse(jsonInput.value)
  } catch (e: any) {
    jsonError.value = 'JSON 格式有误：' + (e?.message || '请检查括号与引号')
    return null
  }
}
function formatJson(spaces: number) {
  const data = parseJsonInput()
  if (data === null) return
  jsonOutLabel.value = `美化结果（${spaces} 空格）`
  jsonOutput.value = JSON.stringify(data, null, spaces)
}
function minifyJson() {
  const data = parseJsonInput()
  if (data === null) return
  jsonOutLabel.value = '压缩结果'
  jsonOutput.value = JSON.stringify(data)
}
function sortKeysDeep(val: any): any {
  if (Array.isArray(val)) return val.map(sortKeysDeep)
  if (val && typeof val === 'object') {
    return Object.keys(val).sort().reduce((acc: Record<string, any>, k) => {
      acc[k] = sortKeysDeep(val[k])
      return acc
    }, {})
  }
  return val
}
function sortJsonKeys() {
  const data = parseJsonInput()
  if (data === null) return
  jsonOutLabel.value = '键名排序结果'
  jsonOutput.value = JSON.stringify(sortKeysDeep(data), null, 2)
}
function loadJsonSample() {
  jsonInput.value = JSON.stringify({
    order_id: 202612050001,
    user_name: '伟伟',
    amount: 99.5,
    paid: true,
    tags: ['Java', 'MySQL', 'AI'],
    profile: { city: '郑州', level: 5 },
  }, null, 2)
  formatJson(2)
}

function toCamel(key: string): string {
  const parts = key.replace(/[^a-zA-Z0-9_$-]/g, '_').split(/[_-]+/).filter(Boolean)
  if (!parts.length) return 'field'
  const first = parts[0]!.charAt(0).toLowerCase() + parts[0]!.slice(1)
  const rest = parts.slice(1).map(p => p.charAt(0).toUpperCase() + p.slice(1))
  const name = first + rest.join('')
  return /^[0-9]/.test(name) ? `f_${name}` : name
}
function toPascal(key: string): string {
  const c = toCamel(key)
  return c.charAt(0).toUpperCase() + c.slice(1)
}
function generateJavaPojo() {
  const data = parseJsonInput()
  if (data === null) return
  const root = Array.isArray(data) ? data[0] : data
  if (!root || typeof root !== 'object' || Array.isArray(root)) {
    jsonError.value = '请提供 JSON 对象（或对象数组）以生成 Java 实体类'
    return
  }

  const classes: string[] = []
  const usedImports = new Set<string>()
  if (javaLombok.value) usedImports.add('lombok.Data')

  function inferType(key: string, val: any): string {
    if (val === null || val === undefined) return 'Object'
    if (typeof val === 'boolean') return 'Boolean'
    if (typeof val === 'string') return 'String'
    if (typeof val === 'number') {
      if (!Number.isInteger(val)) return 'Double'
      return (val > 2147483647 || val < -2147483648) ? 'Long' : 'Integer'
    }
    if (Array.isArray(val)) {
      usedImports.add('java.util.List')
      if (!val.length) return 'List<Object>'
      const itemType = inferType(key.replace(/s$/i, '') || 'Item', val[0])
      return `List<${itemType}>`
    }
    if (typeof val === 'object') {
      const clsName = toPascal(key)
      buildClass(clsName, val)
      return clsName
    }
    return 'Object'
  }

  function buildClass(className: string, obj: Record<string, any>) {
    const fields = Object.entries(obj).map(([k, v]) => {
      const fieldName = toCamel(k)
      const type = inferType(k, v)
      const lines: string[] = []
      if (fieldName !== k) lines.push(`    // 对应 JSON 字段: ${k}`)
      lines.push(`    private ${type} ${fieldName};`)
      return { type, fieldName, decl: lines.join('\n') }
    })

    const header = javaLombok.value ? '@Data\n' : ''
    let body = fields.map(f => f.decl).join('\n\n')
    if (!javaLombok.value) {
      const accessors = fields.map(f => {
        const cap = f.fieldName.charAt(0).toUpperCase() + f.fieldName.slice(1)
        return `    public ${f.type} get${cap}() { return this.${f.fieldName}; }\n    public void set${cap}(${f.type} ${f.fieldName}) { this.${f.fieldName} = ${f.fieldName}; }`
      }).join('\n\n')
      body = `${body}\n\n${accessors}`
    }
    classes.unshift(`${header}public class ${className} {\n\n${body}\n}`)
  }

  buildClass('RootDto', root)
  const importBlock = [...usedImports].sort().map(i => `import ${i};`).join('\n')
  jsonOutLabel.value = '生成的 Java 实体类'
  jsonOutput.value = `${importBlock ? importBlock + '\n\n' : ''}${classes.join('\n\n')}`
}

// ---- 2. 时间戳互转 ----
const nowMs = ref(Date.now())
const nowSec = computed(() => Math.floor(nowMs.value / 1000))
const clockPaused = ref(false)
const tsInput = ref('')
const dateInput = ref('')

function fmtDateTime(d: Date, tzOffsetHours?: number): string {
  const target = tzOffsetHours !== undefined
    ? new Date(d.getTime() + (d.getTimezoneOffset() + tzOffsetHours * 60) * 60_000)
    : d
  const p = (n: number) => String(n).padStart(2, '0')
  return `${target.getFullYear()}-${p(target.getMonth() + 1)}-${p(target.getDate())} ${p(target.getHours())}:${p(target.getMinutes())}:${p(target.getSeconds())}`
}
const nowFormatted = computed(() => fmtDateTime(new Date(nowMs.value)))

const tsParsed = computed(() => {
  const raw = tsInput.value.trim()
  if (!raw) return { error: '', local: '', beijing: '', iso: '', unit: '' }
  if (!/^-?\d+$/.test(raw)) return { error: '请输入纯数字时间戳', local: '', beijing: '', iso: '', unit: '' }
  const num = Number(raw)
  const isMs = raw.replace('-', '').length >= 12
  const d = new Date(isMs ? num : num * 1000)
  if (Number.isNaN(d.getTime())) return { error: '时间戳超出有效日期范围', local: '', beijing: '', iso: '', unit: '' }
  return {
    error: '',
    local: fmtDateTime(d),
    beijing: fmtDateTime(d, 8),
    iso: d.toISOString(),
    unit: isMs ? '毫秒（13 位）' : '秒（10 位）',
  }
})

const dateParsed = computed(() => {
  const raw = dateInput.value.trim()
  if (!raw) return { error: '', sec: '', ms: '' }
  const normalized = raw.replace(/\//g, '-').replace(' ', 'T')
  const d = new Date(normalized)
  if (Number.isNaN(d.getTime())) return { error: '无法解析该日期格式，推荐 YYYY-MM-DD HH:mm:ss', sec: '', ms: '' }
  return { error: '', sec: String(Math.floor(d.getTime() / 1000)), ms: String(d.getTime()) }
})

let clockTimer: ReturnType<typeof setInterval> | null = null
onMounted(() => {
  tsInput.value = String(Date.now())
  dateInput.value = fmtDateTime(new Date())
  clockTimer = setInterval(() => {
    if (!clockPaused.value) nowMs.value = Date.now()
  }, 1000)
})
onUnmounted(() => { if (clockTimer) clearInterval(clockTimer) })

// ---- 3. SQL IN 批量拼接 ----
const sqlInput = ref('10001\n10002\n10003\n10002')
const sqlMode = ref<'single' | 'number' | 'double' | 'plain'>('single')
const sqlDedup = ref(true)

const sqlResult = computed(() => {
  const rawItems = sqlInput.value
    .split(/[\r\n,\t\s;]+/)
    .map(s => s.trim())
    .filter(Boolean)
  const items = sqlDedup.value ? [...new Set(rawItems)] : rawItems
  if (!items.length) return { count: 0, text: '' }
  if (sqlMode.value === 'single') {
    return { count: items.length, text: `(${items.map(s => `'${s.replace(/'/g, "''")}'`).join(', ')})` }
  }
  if (sqlMode.value === 'double') {
    return { count: items.length, text: `(${items.map(s => `"${s.replace(/"/g, '\\"')}"`).join(', ')})` }
  }
  if (sqlMode.value === 'number') {
    return { count: items.length, text: `(${items.join(', ')})` }
  }
  return { count: items.length, text: items.join(', ') }
})

// ---- 4. 编解码 ----
const codecInput = ref('梦伟栈 - 共同学习 · 乐于分享 · 拥抱开源')
const codecOutput = ref('')
const codecError = ref('')

function utf8ToBase64(str: string): string {
  const bytes = new TextEncoder().encode(str)
  let bin = ''
  bytes.forEach(b => { bin += String.fromCharCode(b) })
  return btoa(bin)
}
function base64ToUtf8(b64: string): string {
  const bin = atob(b64.trim())
  const bytes = Uint8Array.from(bin, ch => ch.charCodeAt(0))
  return new TextDecoder().decode(bytes)
}
function runCodec(action: 'b64enc' | 'b64dec' | 'urlenc' | 'urldec' | 'unienc' | 'unidec') {
  codecError.value = ''
  try {
    const val = codecInput.value
    if (action === 'b64enc') codecOutput.value = utf8ToBase64(val)
    else if (action === 'b64dec') codecOutput.value = base64ToUtf8(val)
    else if (action === 'urlenc') codecOutput.value = encodeURIComponent(val)
    else if (action === 'urldec') codecOutput.value = decodeURIComponent(val)
    else if (action === 'unienc') {
      codecOutput.value = [...val].map(ch => {
        const code = ch.charCodeAt(0)
        return code > 127 ? `\\u${code.toString(16).padStart(4, '0')}` : ch
      }).join('')
    } else if (action === 'unidec') {
      codecOutput.value = val.replace(/\\u([0-9a-fA-F]{4})/g, (_, hex) => String.fromCharCode(parseInt(hex, 16)))
    }
  } catch (e: any) {
    codecError.value = '转换失败：' + (e?.message || '请检查输入格式')
  }
}

// ---- 5. 正则测试 ----
const REGEX_PRESETS = [
  { name: '日期', pattern: '\\d{4}-\\d{2}-\\d{2}', sample: '发布时间：2026-12-05，上次更新：2026-11-28' },
  { name: '手机号', pattern: '1[3-9]\\d{9}', sample: '测试联系：13800138000 / 19912345678' },
  { name: '邮箱', pattern: '[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}', sample: '联系邮箱：dev@mengweizhan.com 或 test.user@example.org' },
  { name: 'IPv4', pattern: '\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b', sample: '节点地址：10.0.0.12 和 192.168.1.100' },
  { name: '中文', pattern: '[\\u4e00-\\u9fa5]+', sample: 'Java 后端 + MySQL 索引优化笔记' },
]
const regexPattern = ref('\\d{4}-\\d{2}-\\d{2}')
const regexFlags = reactive({ g: true, i: false, m: false })
const regexText = ref('发布时间：2026-12-05，上次更新：2026-11-28，归档：2025-09-01')

function applyRegexPreset(p: { pattern: string; sample: string }) {
  regexPattern.value = p.pattern
  regexText.value = p.sample
}

const regexResult = computed(() => {
  const pat = regexPattern.value
  const text = regexText.value
  if (!pat) return { error: '', matches: [] as string[], segments: [{ text, hit: false }] }
  try {
    const flags = `${regexFlags.g ? 'g' : ''}${regexFlags.i ? 'i' : ''}${regexFlags.m ? 'm' : ''}`
    const re = new RegExp(pat, flags)
    const matches: string[] = []
    const segments: { text: string; hit: boolean }[] = []
    let lastIndex = 0
    if (regexFlags.g) {
      let m: RegExpExecArray | null
      let guard = 0
      while ((m = re.exec(text)) !== null && guard < 500) {
        guard++
        if (m.index > lastIndex) segments.push({ text: text.slice(lastIndex, m.index), hit: false })
        segments.push({ text: m[0], hit: true })
        matches.push(m[0])
        lastIndex = m.index + m[0].length
        if (m[0] === '') {
          re.lastIndex++
          if (re.lastIndex > text.length) break
        }
      }
    } else {
      const m = re.exec(text)
      if (m) {
        if (m.index > 0) segments.push({ text: text.slice(0, m.index), hit: false })
        segments.push({ text: m[0], hit: true })
        matches.push(m[0])
        lastIndex = m.index + m[0].length
      }
    }
    if (lastIndex < text.length) segments.push({ text: text.slice(lastIndex), hit: false })
    return { error: '', matches, segments }
  } catch (e: any) {
    return { error: '正则语法错误：' + (e?.message || ''), matches: [] as string[], segments: [{ text, hit: false }] }
  }
})
</script>
