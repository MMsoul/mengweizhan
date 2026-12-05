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

    <!-- 5. Token 估算与上下文预算 -->
    <section v-else-if="activeTab === 'token'" class="paper-card tool-panel">
      <div class="tool-toolbar">
        <button type="button" class="btn btn-ghost tool-btn" @click="loadTokenSample">填入代码示例</button>
        <button type="button" class="btn btn-ghost tool-btn" @click="tokenInput = ''">清空</button>
        <span class="muted tool-stat tool-push">本地近似估算，用于上下文预算参考</span>
      </div>

      <div class="token-metrics-grid">
        <div class="token-metric">
          <span>估算 Token</span>
          <strong class="mono">~{{ tokenStats.tokens.toLocaleString('en-US') }}</strong>
        </div>
        <div class="token-metric">
          <span>总字符数</span>
          <strong class="mono">{{ tokenStats.chars.toLocaleString('en-US') }}</strong>
        </div>
        <div class="token-metric">
          <span>中文汉字</span>
          <strong class="mono">{{ tokenStats.cjk.toLocaleString('en-US') }}</strong>
        </div>
        <div class="token-metric">
          <span>英文词数</span>
          <strong class="mono">{{ tokenStats.words.toLocaleString('en-US') }}</strong>
        </div>
        <div class="token-metric">
          <span>行数</span>
          <strong class="mono">{{ tokenStats.lines.toLocaleString('en-US') }}</strong>
        </div>
      </div>

      <div class="token-bars">
        <div v-for="win in TOKEN_WINDOWS" :key="win.label" class="token-bar-row">
          <div class="token-bar-head">
            <span>{{ win.label }}</span>
            <span class="mono">{{ tokenRatioText(win.limit) }}</span>
          </div>
          <div class="token-bar-track">
            <div class="token-bar-fill" :style="{ width: tokenRatioWidth(win.limit) }" />
          </div>
        </div>
      </div>

      <div class="tool-col">
        <label class="tool-label" for="token-in">粘贴文章、提示词或源码</label>
        <textarea
          id="token-in"
          v-model="tokenInput"
          class="tool-code"
          rows="10"
          spellcheck="false"
          placeholder="粘贴任意文本或代码，实时计算中英文 Token 估算与主流模型上下文占用..."
        />
      </div>
    </section>

    <!-- 6. 实战 Prompt 模板库 -->
    <section v-else-if="activeTab === 'prompt'" class="paper-card tool-panel">
      <div class="prompt-tabs">
        <button
          v-for="(tpl, idx) in PROMPT_TEMPLATES"
          :key="tpl.id"
          type="button"
          class="prompt-pick-btn"
          :class="{ active: activePromptIdx === idx }"
          @click="selectPrompt(idx)"
        >
          <strong>{{ tpl.title }}</strong>
          <span>{{ tpl.desc }}</span>
        </button>
      </div>

      <div class="tool-split" style="margin-top:18px">
        <div class="tool-box">
          <h2 class="tool-subhead">按需填写参数（留空则保留占位符）</h2>
          <div v-for="field in currentPrompt.fields" :key="field.key" class="tool-col">
            <label class="tool-label" :for="`pf-${field.key}`">{{ field.label }}</label>
            <textarea
              v-if="field.multiline"
              :id="`pf-${field.key}`"
              v-model="promptValues[field.key]"
              class="tool-code"
              rows="4"
              :placeholder="field.placeholder"
            />
            <input
              v-else
              :id="`pf-${field.key}`"
              v-model="promptValues[field.key]"
              type="text"
              class="tool-input"
              :placeholder="field.placeholder"
            >
          </div>
        </div>

        <div class="tool-col">
          <div class="tool-toolbar" style="margin-bottom:4px">
            <label class="tool-label" for="prompt-preview">生成结果（可直接复制给任意 AI）</label>
            <button type="button" class="btn tool-btn tool-push" @click="copyText(renderedPrompt, '已复制完整 Prompt')">一键复制 Prompt</button>
          </div>
          <textarea
            id="prompt-preview"
            :value="renderedPrompt"
            class="tool-code"
            rows="15"
            spellcheck="false"
            readonly
          />
        </div>
      </div>
    </section>

    <!-- 7. 正则实时测试 -->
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
  description: '梦伟栈常用在线开发工具箱：JSON 格式化与生成 Java 实体类、时间戳互转、SQL IN 批量拼接、Base64/URL/Unicode 编解码、Token 估算、实战 Prompt 模板库与正则测试。',
})

const TABS = [
  { id: 'json', label: 'JSON / 转 Java 类' },
  { id: 'time', label: '时间戳互转' },
  { id: 'sql', label: 'SQL IN 拼接' },
  { id: 'codec', label: '编解码' },
  { id: 'token', label: 'Token 估算' },
  { id: 'prompt', label: '实战 Prompt 库' },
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

// ---- 6. Token 估算与上下文预算 ----
const tokenInput = ref(`请帮我审查下面这段 Spring Boot 订单支付逻辑，重点排查并发扣减库存、事务传播边界和空指针风险。`)
const TOKEN_WINDOWS = [
  { label: '128K（DeepSeek / GPT）', limit: 128_000 },
  { label: '200K（Claude）', limit: 200_000 },
  { label: '1M（Gemini）', limit: 1_000_000 },
]

const tokenStats = computed(() => {
  const s = tokenInput.value || ''
  if (!s) return { chars: 0, lines: 0, cjk: 0, words: 0, tokens: 0 }
  const chars = s.length
  const lines = s.split(/\r?\n/).length
  const cjk = (s.match(/[\u4e00-\u9fff\u3400-\u4dbf]/g) || []).length
  const latinWords = (s.match(/[A-Za-z0-9_]+/g) || []).length
  const nonSpace = s.replace(/\s/g, '').length
  const otherChars = Math.max(0, nonSpace - cjk - (s.match(/[A-Za-z0-9_]/g) || []).length)
  // 常见 BPE 分词近似：汉字约 1.5 token/字，英文词/标识符约 1.3 token/词，符号约 0.5 token/字
  const tokens = Math.max(1, Math.round(cjk * 1.5 + latinWords * 1.3 + otherChars * 0.55))
  return { chars, lines, cjk, words: latinWords, tokens }
})

function tokenRatioText(limit: number): string {
  const pct = (tokenStats.value.tokens / limit) * 100
  if (pct === 0) return '0%'
  return pct < 0.01 ? '<0.01%' : `${pct.toFixed(2)}%`
}
function tokenRatioWidth(limit: number): string {
  const pct = Math.min(100, (tokenStats.value.tokens / limit) * 100)
  return `${pct > 0 ? Math.max(1.5, pct) : 0}%`
}
function loadTokenSample() {
  tokenInput.value = `@Service
public class OrderService {
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getStatus() != 0) {
            throw new IllegalStateException("订单状态异常");
        }
        stockService.deduct(order.getSkuId(), order.getQuantity());
        orderMapper.markPaid(orderId);
    }
}`
}

// ---- 7. 实战 Prompt 模板库 ----
interface PromptField {
  key: string
  label: string
  placeholder: string
  multiline?: boolean
}
interface PromptTemplate {
  id: string
  title: string
  desc: string
  fields: PromptField[]
  build: (v: Record<string, string>) => string
}

const PROMPT_TEMPLATES: PromptTemplate[] = [
  {
    id: 'review',
    title: 'Java 代码审查',
    desc: '排查事务、并发锁、空指针与边界异常',
    fields: [
      { key: 'scene', label: '业务场景', placeholder: '例如：高并发订单支付回调接口' },
      { key: 'focus', label: '重点检查项', placeholder: '例如：事务自调用、锁粒度、幂等性、NPE' },
      { key: 'code', label: '待审查代码', placeholder: '粘贴方法或类代码...', multiline: true },
    ],
    build: v => `你是一位资深 Java 后端架构师，请对以下【${v.scene || '业务模块'}】代码做严格的代码审查。

重点排查方向：${v.focus || '事务传播边界、并发安全与锁粒度、幂等性、空指针与异常吞没、资源泄漏'}。

请按以下格式输出，不要泛泛而谈：
1. **高危缺陷（必须修）**：指出具体行号/逻辑、触发条件与修复代码；
2. **中低风险（建议优化）**：性能、可读性或扩展性改进；
3. **补充测试建议**：列出 3 条最容易漏测的边界用例。

待审代码：
\`\`\`java
${v.code || '// 在这里粘贴待审查代码'}
\`\`\``,
  },
  {
    id: 'mysql',
    title: 'MySQL 慢 SQL 诊断',
    desc: '结合表结构与 EXPLAIN 定位索引失效',
    fields: [
      { key: 'sql', label: '慢 SQL 语句', placeholder: '粘贴慢查询 SQL...', multiline: true },
      { key: 'schema', label: '表结构与现有索引', placeholder: '例如：CREATE TABLE 或 SHOW INDEX 结果', multiline: true },
      { key: 'explain', label: 'EXPLAIN 输出（可选）', placeholder: '粘贴 EXPLAIN / EXPLAIN ANALYZE 结果', multiline: true },
    ],
    build: v => `请作为 MySQL 数据库内核与调优专家，诊断下面这条慢 SQL：

### 1. 慢 SQL
\`\`\`sql
${v.sql || '-- 粘贴慢查询 SQL'}
\`\`\`

### 2. 表结构与现有索引
\`\`\`sql
${v.schema || '-- 粘贴表结构 / 索引定义'}
\`\`\`

### 3. EXPLAIN 执行计划
\`\`\`
${v.explain || '（如未提供，请先基于索引推演执行计划）'}
\`\`\`

请直接给出：
1. 为什么慢（是否触发隐式转换、最左前缀断裂、回表过多或 filesort）；
2. 改写后的 SQL 或新增联合索引方案（说明字段顺序理由）；
3. 上线前如何用 EXPLAIN 验证收益。`,
  },
  {
    id: 'refactor',
    title: '遗留代码安全重构',
    desc: '先建测试护栏，分步小步快跑防回归',
    fields: [
      { key: 'goal', label: '重构目标', placeholder: '例如：拆分 500 行大方法，解耦第三方支付调用' },
      { key: 'guard', label: '不可破坏的旧行为', placeholder: '例如：对外 HTTP 返回字段、错误码与日志格式保持兼容' },
      { key: 'code', label: '现有代码', placeholder: '粘贴需要重构的代码...', multiline: true },
    ],
    build: v => `我要重构一段线上遗留代码，请严格遵守“先保兼容、再拆结构”的原则：

- **重构目标**：${v.goal || '提升可读性与可测试性，消除重复逻辑'}
- **必须保持的兼容红线**：${v.guard || '外部接口入参/出参结构、状态码与既有业务语义完全不变'}

请分三步回答：
1. 先列出至少 5 条回归测试场景（覆盖正常流 + 关键异常分支）；
2. 给出最小改动路径的重构步骤（每步可独立编译验证）；
3. 输出重构后的清晰代码，并标注改动风险点。

现有代码：
\`\`\`
${v.code || '// 在这里粘贴遗留代码'}
\`\`\``,
  },
  {
    id: 'interview',
    title: '后端模拟面试官',
    desc: '深挖源码与生产场景，逐题追问点评',
    fields: [
      { key: 'role', label: '目标岗位与年限', placeholder: '例如：Java 高级后端（5年经验）' },
      { key: 'topic', label: '考察专题', placeholder: '例如：MySQL 锁与 MVCC、Redis 高可用、JVM G1' },
      { key: 'weak', label: '想重点强化方向', placeholder: '例如：线上故障排查思路与高并发压测' },
    ],
    build: v => `请你扮演一线互联网大厂的后端技术面试官，对我进行一对一模拟面试：

- **目标岗位**：${v.role || 'Java 后端开发工程师'}
- **本次专题**：${v.topic || 'Java 并发、MySQL 底层原理、Redis 缓存架构'}
- **重点强化**：${v.weak || '从真实生产故障出发深挖底层原理'}

面试规则：
1. 每次只问 **1 个问题**，等我回答后再追问细节（最多追问 2 轮）；
2. 追问结束后给出简短评分（原理准确度 / 实战深度）和参考回答要点；
3. 拒绝背诵型八股，优先结合真实线上场景提问。

请直接开始第 1 题。`,
  },
]

const activePromptIdx = ref(0)
const promptValues = reactive<Record<string, string>>({})
const currentPrompt = computed(() => PROMPT_TEMPLATES[activePromptIdx.value] || PROMPT_TEMPLATES[0]!)
function selectPrompt(idx: number) {
  activePromptIdx.value = idx
}
const renderedPrompt = computed(() => currentPrompt.value.build(promptValues))
</script>

