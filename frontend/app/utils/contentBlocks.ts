/**
 * 结构化内容块：正文不再是整块 HTML 字符串，而是块数组。
 *
 * 存储约定：后端 blogs.content 仍是 HTML 字符串。编辑器保存时把块序列化成
 * 带 data-block 属性的 HTML（见 blocksToHtml），详情页优先按 data-block
 * 解析；老文章没有 data-block，走 parseLegacyHtml 做一次性迁移展示：
 * 按 h2 分节、抽每节首句结论、识别 30 秒速读引用块和 ☐ 清单。
 */

export type Block =
  | { type: 'speedCard'; conclusions: string[]; fastPath?: string; fullPath?: string }
  | { type: 'heading'; level: 2 | 3; text: string; id: string }
  | { type: 'paragraph'; html: string }
  | { type: 'conclusion'; text: string }
  | { type: 'code'; lang: string; code: string }
  | { type: 'table'; html: string }
  | { type: 'quote'; html: string }
  | { type: 'checklist'; items: { text: string; done?: boolean }[] }
  | { type: 'diagram'; title: string; description: string }
  | { type: 'image'; src: string; caption?: string }
  | { type: 'html'; html: string }

export function slugify(text: string): string {
  return text.replace(/<[^>]*>/g, '').trim().toLowerCase().replace(/[^\p{L}\p{N}]+/gu, '-').replace(/^-+|-+$/g, '').slice(0, 60) || 'section'
}

function stripTags(html: string): string {
  return html.replace(/<[^>]*>/g, '').replace(/&nbsp;/g, ' ').trim()
}

/**
 * 给 HTML 片段里的 <img> 补 alt（项 18）：只补缺失或为空的 alt，
 * 已有 alt 的原样保留。fallback 一般取文章标题。
 */
export function ensureImgAlt(html: string, fallback: string): string {
  const alt = (fallback || '文章配图').replace(/"/g, '&quot;')
  return html.replace(/<img\b[^>]*>/gi, (tag) => {
    const m = tag.match(/\salt=(?:"([^"]*)"|'([^']*)')/i)
    if (m && (m[1] ?? m[2])) return tag
    if (m) return tag.replace(/\salt=(?:"[^"]*"|'[^']*')/i, ` alt="${alt}"`)
    return tag.replace(/<img\b/i, `<img alt="${alt}"`)
  })
}

function firstSentence(text: string): string {
  const m = text.match(/^[^。！？；\n]{6,120}[。！？]/)
  return m ? m[0] : ''
}

/** 老文章 HTML -> 结构化块（迁移展示用，不改数据库） */
export function parseLegacyHtml(html: string, altFallback = ''): Block[] {
  if (!html) return []
  const blocks: Block[] = []
  // 1. 开头的“30 秒速读”引用块 -> 速读卡
  const speedMatch = html.match(/<blockquote[^>]*>([\s\S]*?)<\/blockquote>/)
  if (speedMatch && /30\s*秒速读|速读/.test(stripTags(speedMatch[1]))) {
    const inner = speedMatch[1]
    const items = Array.from(inner.matchAll(/<li[^>]*>([\s\S]*?)<\/li>/g)).map(m => stripTags(m[1]))
    const conclusions = items.length ? items : inner.split(/<br\s*\/?>|\n/).map(s => stripTags(s)).filter(Boolean)
    blocks.push({ type: 'speedCard', conclusions, fastPath: '速读约 3 分钟：只看速读卡和每节结论', fullPath: '全文约 10–15 分钟：按顺序读完代码和实战' })
    html = html.replace(speedMatch[0], '')
  }
  // 2. 按顶层标签切分
  const tagRe = /<(h[23]|p|pre|table|blockquote|ul|ol|hr|img|figure)[^>]*>([\s\S]*?)<\/\1>|<(hr|img)[^>]*\/?>/g
  let currentSection = false
  let m: RegExpExecArray | null
  while ((m = tagRe.exec(html))) {
    const tag = (m[1] || m[3] || '').toLowerCase()
    const inner = m[2] || ''
    if (tag === 'h2' || tag === 'h3') {
      const text = stripTags(inner)
      blocks.push({ type: 'heading', level: tag === 'h2' ? 2 : 3, text, id: slugify(text) })
      currentSection = tag === 'h2'
    } else if (tag === 'pre') {
      const codeMatch = inner.match(/<code[^>]*class="[^"]*language-([\w-]+)[^"]*"[^>]*>([\s\S]*?)<\/code>|<code[^>]*>([\s\S]*?)<\/code>/)
      const code = codeMatch ? (codeMatch[2] ?? codeMatch[3] ?? stripTags(inner)) : stripTags(inner)
      const lang = codeMatch?.[1] || ''
      blocks.push({ type: 'code', lang, code: code.replace(/&lt;/g, '<').replace(/&gt;/g, '>').replace(/&amp;/g, '&') })
    } else if (tag === 'table') {
      blocks.push({ type: 'table', html: m[0] })
    } else if (tag === 'blockquote') {
      blocks.push({ type: 'quote', html: ensureImgAlt(inner, altFallback) })
    } else if (tag === 'ul' || tag === 'ol') {
      const items = Array.from(inner.matchAll(/<li[^>]*>([\s\S]*?)<\/li>/g)).map(x => stripTags(x[1]))
      if (items.length && items.every(t => /^[☐☑□✓✔]/.test(t) || /☐/.test(t))) {
        blocks.push({ type: 'checklist', items: items.map(t => ({ text: t.replace(/^[☐☑□✓✔]\s*/, ''), done: /^[☑✓✔]/.test(t) })) })
      } else {
        blocks.push({ type: 'html', html: ensureImgAlt(m[0], altFallback) })
      }
    } else if (tag === 'img') {
      const src = m[0].match(/src="([^"]*)"/)?.[1] || ''
      if (src) blocks.push({ type: 'image', src })
    } else if (tag === 'figure') {
      const src = inner.match(/src="([^"]*)"/)?.[1] || ''
      const caption = inner.match(/<figcaption[^>]*>([\s\S]*?)<\/figcaption>/)?.[1]
      if (src) blocks.push({ type: 'image', src, caption: caption ? stripTags(caption) : undefined })
    } else if (tag === 'p') {
      const text = stripTags(inner)
      if (!text) continue
      // 每节开头的加粗“结论是：……”句 -> 结论框
      if (/^结论(是|：|:)/.test(text) && inner.includes('<strong>')) {
        blocks.push({ type: 'conclusion', text: text.replace(/^结论(是|：|:)\s*/, '') })
        continue
      }
      // 清单段落（☐ 开头的多行）
      if (/☐/.test(inner)) {
        const lines = inner.split(/<br\s*\/?>/).map(s => stripTags(s)).filter(s => s)
        if (lines.length >= 2) {
          blocks.push({ type: 'checklist', items: lines.map(t => ({ text: t.replace(/^[☐☑□]\s*/, ''), done: false })) })
          continue
        }
      }
      blocks.push({ type: 'paragraph', html: ensureImgAlt(inner, altFallback) })
      // 每节第一段抽首句结论（仅当本节还没有结论框时）
      if (currentSection) {
        const s = firstSentence(text)
        if (s && !blocks.some(b => b.type === 'conclusion')) {
          blocks.splice(blocks.length - 1, 0, { type: 'conclusion', text: s })
        }
        currentSection = false
      }
    } else if (tag === 'hr') {
      blocks.push({ type: 'html', html: '<hr>' })
    }
  }
  return blocks
}

/** 块 -> 可存库的 HTML（带 data-block，便于详情页按块渲染；老渲染器也能直接显示） */
export function blocksToHtml(blocks: Block[]): string {
  return blocks.map((b) => {
    switch (b.type) {
      case 'speedCard':
        return `<div class="speed-card" data-block="speedCard"><h2>30 秒速读</h2><ol>${b.conclusions.map(c => `<li>${c}</li>`).join('')}</ol><p class="read-paths">速读：${b.fastPath || '只看速读卡和每节结论'}；全文：${b.fullPath || '按顺序读完'}</p></div>`
      case 'heading':
        return `<h${b.level} id="${b.id}">${b.text}</h${b.level}>`
      case 'paragraph':
        return `<p>${b.html}</p>`
      case 'conclusion':
        return `<div class="conclusion-box" data-block="conclusion"><b>结论：</b>${b.text}</div>`
      case 'code':
        return `<pre data-block="code" data-lang="${b.lang}"><code>${b.code.replace(/&/g, '&amp;').replace(/</g, '&lt;')}</code></pre>`
      case 'table':
        return b.html
      case 'quote':
        return `<blockquote>${b.html}</blockquote>`
      case 'checklist':
        return `<ul class="check-list" data-block="checklist">${b.items.map(i => `<li><input type="checkbox" ${i.done ? 'checked' : ''} disabled> <span>${i.text}</span></li>`).join('')}</ul>`
      case 'diagram':
        return `<div class="diagram-block" data-block="diagram"><div class="diagram-title">${b.title}</div><div>${b.description}</div></div>`
      case 'image':
        return b.caption ? `<figure><img src="${b.src}" alt="${b.caption.replace(/"/g, '&quot;')}"><figcaption>${b.caption}</figcaption></figure>` : `<img src="${b.src}" alt="文章配图">`
      case 'html':
        return b.html
    }
  }).join('\n')
}

/** 入库 HTML -> 块：有 data-block 按块解析，否则走老文章迁移 */
export function parseBlocksHtml(html: string, altFallback = ''): Block[] {
  if (!html) return []
  if (!html.includes('data-block=')) return parseLegacyHtml(html, altFallback)
  // 新格式：编辑器按 blocksToHtml 序列化，data-block 容器是结构化块；
  // 其余内容（标题、段落）按出现顺序切出来走老文章迁移解析。
  const blocks: Block[] = []
  const re = /<div[^>]*data-block="(speedCard|conclusion)"[^>]*>([\s\S]*?)<\/div>|<div[^>]*data-block="diagram"[^>]*><div[^>]*class="diagram-title"[^>]*>([\s\S]*?)<\/div><div>([\s\S]*?)<\/div><\/div>|<pre[^>]*data-block="code"(?:[^>]*data-lang="([^"]*)")?[^>]*>([\s\S]*?)<\/pre>|<ul[^>]*data-block="checklist"[^>]*>([\s\S]*?)<\/ul>/g
  let last = 0
  let m: RegExpExecArray | null
  const pushGap = (gap: string) => {
    if (gap.trim()) blocks.push(...parseLegacyHtml(gap, altFallback))
  }
  while ((m = re.exec(html))) {
    pushGap(html.slice(last, m.index))
    last = m.index + m[0].length
    const kind = m[1] as 'speedCard' | 'conclusion' | 'diagram' | undefined
    if (kind === 'speedCard') {
      const inner = m[2] || ''
      const conclusions = Array.from(inner.matchAll(/<li[^>]*>([\s\S]*?)<\/li>/g)).map(x => stripTags(x[1])).filter(Boolean)
      const paths = stripTags(inner.match(/<p[^>]*class="read-paths"[^>]*>([\s\S]*?)<\/p>/)?.[1] || '')
      const fastPath = paths.match(/速读[:：]\s*([^；;]+)/)?.[1]?.trim()
      const fullPath = paths.match(/全文[:：]\s*(.+)/)?.[1]?.trim()
      if (conclusions.length) blocks.push({ type: 'speedCard', conclusions, fastPath, fullPath })
    } else if (kind === 'conclusion') {
      const text = stripTags(m[2] || '').replace(/^结论(是|：|:)\s*/, '')
      if (text) blocks.push({ type: 'conclusion', text })
    } else if (m[3] !== undefined) {
      const title = stripTags(m[3] || '')
      const description = stripTags(m[4] || '')
      if (title || description) blocks.push({ type: 'diagram', title, description })
    } else if (m[6] !== undefined) {
      const code = (m[6] || '').replace(/<code[^>]*>|<\/code>/g, '').replace(/&lt;/g, '<').replace(/&gt;/g, '>').replace(/&amp;/g, '&')
      blocks.push({ type: 'code', lang: m[5] || '', code })
    } else if (m[7] !== undefined) {
      const items = Array.from((m[7] || '').matchAll(/<li[^>]*>([\s\S]*?)<\/li>/g)).map((x) => {
        const li = x[1]
        const text = stripTags(li.replace(/<input[^>]*>/g, '')).replace(/^[☐☑□✓✔]\s*/, '')
        return { text, done: /<input[^>]*checked/.test(li) || /^[☑✓✔]/.test(stripTags(li)) }
      }).filter(i => i.text)
      if (items.length) blocks.push({ type: 'checklist', items })
    }
  }
  pushGap(html.slice(last))
  return blocks
}

/** 从块里提取目录（h2/h3） */
export function tocFromBlocks(blocks: Block[]): { id: string; text: string; level: number }[] {
  return blocks.filter((b): b is Extract<Block, { type: 'heading' }> => b.type === 'heading').map(b => ({ id: b.id, text: b.text, level: b.level }))
}
