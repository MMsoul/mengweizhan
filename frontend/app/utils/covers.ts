/**
 * 封面解析（原 app/utils/covers.ts 的行为，原样保留）：
 * 1. 新文章：blogs.fileUid -> /uploads/**（后端 uploads 目录经 Nitro 代理）
 * 2. 老文章：硬编码 oid -> 旧图床 URL 映射表（已不可靠，仅作兜底）
 * 3. 都没有：分类渐变占位（CSS 渐变，由调用方用 .cover 兜底渲染）
 * 重建建议：统一走 fileUid/uploads，硬编码表只作兜底。
 */

const LEGACY_COVERS: Record<number, string> = {
  // 老文章旧图床映射（picture.mengweizhan.com），按需补全
}

export function resolveCover(blog: { oid?: number; fileUid?: string; coverUrl?: string }): string {
  if (blog.coverUrl) return blog.coverUrl
  if (blog.fileUid) {
    if (blog.fileUid.startsWith('http') || blog.fileUid.startsWith('/')) return blog.fileUid
    if (blog.fileUid.includes('/') || blog.fileUid.includes('.')) return `/uploads/${blog.fileUid}`
  }
  if (blog.oid && LEGACY_COVERS[blog.oid]) return LEGACY_COVERS[blog.oid]
  return ''
}

/** 分类渐变占位：按分类名取一个稳定的渐变，供封面缺失时使用 */
export function coverGradient(sortName?: string): string {
  const palettes = [
    'linear-gradient(135deg,#0b1e33,#2563eb)',
    'linear-gradient(135deg,#10294d,#14b8a6)',
    'linear-gradient(135deg,#1a1a2e,#2f6bff)',
    'linear-gradient(135deg,#0a1628,#1abc9c)',
  ]
  let hash = 0
  for (const ch of sortName || '') hash = (hash * 31 + ch.charCodeAt(0)) >>> 0
  return palettes[hash % palettes.length]
}
