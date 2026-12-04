export const SITE_URL = 'https://www.mengweizhan.com'
export const SITE_NAME = '梦伟栈'
export const SITE_SLOGAN = '共同学习 · 乐于分享 · 拥抱开源'
export const AUTHOR_NAME = '伟伟爱编程'
export const AUTHOR_NICK = '伟伟'

export function formatDate(value?: string): string {
  if (!value) return ''
  const d = new Date(value)
  if (Number.isNaN(d.getTime())) return value
  return `${d.getFullYear()}/${d.getMonth() + 1}/${d.getDate()}`
}

export function readingMinutes(html: string): number {
  const text = html.replace(/<[^>]*>/g, '')
  return Math.max(1, Math.round(text.length / 400))
}

/** 正文去标签后的字数（生产站文章 meta 的“约 X 字”） */
export function wordCount(html: string): number {
  return html.replace(/<[^>]*>/g, '').replace(/\s+/g, '').length
}

export function formatWordCount(n: number): string {
  return n.toLocaleString('en-US')
}

export function stripHtml(html: string): string {
  return html.replace(/<[^>]*>/g, '').trim()
}

/**
 * 按句子边界截断摘要（项 10）：不在半句切断。
 * - 文本不超过 maxLen 时原样返回；
 * - 否则先在 maxLen 内找最后一个句末标点（。！？；.!?），在该处截断（含标点）；
 * - maxLen 内无句末标点时，向后延到下一个句末标点（最多再延 100 字）；
 * - 仍无标点才硬截断到 maxLen。
 */
export function truncateAtSentence(text: string, maxLen = 150): string {
  const t = (text || '').replace(/\s+/g, ' ').trim()
  if (t.length <= maxLen) return t
  const END = /[。！？；.!?]/g
  let lastEnd = -1
  let m: RegExpExecArray | null
  END.lastIndex = 0
  while ((m = END.exec(t)) && m.index < maxLen) lastEnd = m.index
  // 句末标点落在合理位置（至少占 maxLen 的 40%）才回退截断，否则宁可向后延
  if (lastEnd >= Math.floor(maxLen * 0.4)) return t.slice(0, lastEnd + 1)
  END.lastIndex = maxLen
  const next = END.exec(t)
  if (next && next.index - maxLen <= 100) return t.slice(0, next.index + 1)
  return t.slice(0, maxLen)
}
