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
