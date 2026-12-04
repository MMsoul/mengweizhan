/**
 * 专栏封面解析（原 app/utils/subjectCovers.ts）：
 * 先用专栏封面 file_uid，没有则用深色底兜底。
 *
 * 2026-12-04 修订：原站 file_uid 是悬空引用——数据库里没有 file 表，
 * pictures 表也没有这批 uid 对应的记录，uploads 目录里也没有同名文件，
 * 所以 `/uploads/<file_uid>` 全部 404，专栏页 5 个封面显示为空白。
 * 修复：给 5 个专栏重新配了封面图（见 SUBJECT_COVER_BY_UID，文件在
 * /root/mengweizhan-prod/uploads/2026/12/subject-*.webp），按专栏 uid 查表；
 * 兜底改为按专栏名取色的渐变，不再是统一深色块。
 */
export function resolveSubjectCover(subject: { fileUid?: string; coverUrl?: string; uid?: string }): string {
  if (subject.coverUrl) return subject.coverUrl
  if (subject.uid && SUBJECT_COVER_BY_UID[subject.uid]) return SUBJECT_COVER_BY_UID[subject.uid]
  if (subject.fileUid) {
    if (subject.fileUid.startsWith('http') || subject.fileUid.startsWith('/')) return subject.fileUid
    return `/uploads/${subject.fileUid}`
  }
  return ''
}

/** 专栏 uid -> 新封面真实路径（2026-12-04 重配，原 file_uid 已失效） */
export const SUBJECT_COVER_BY_UID: Record<string, string> = {
  '76f0c66881f555d731cf7ef5237b4f74': '/uploads/2026/12/subject-java.webp', // Java 基础
  '0d01f0ca7ecdf805a4b9268c48d6a096': '/uploads/2026/12/subject-mysql.webp', // Mysql
  '47a0fa5c0bcdd524f29fc242d6ee5b67': '/uploads/2026/12/subject-redis.webp', // Redis
  'c702683c40b8c535be2742c365b1c50d': '/uploads/2026/12/subject-spring.webp', // Spring学习
  '7b9963752bb10eb349a3a93f096c6905': '/uploads/2026/12/subject-meimei.webp', // 美美独享
}

export const SUBJECT_COVER_FALLBACK = 'linear-gradient(135deg,#0a1628,#10294d)'

/** 按专栏名取一个稳定的渐变，供封面缺失或加载失败时兜底 */
export function subjectGradient(name?: string): string {
  const palettes = [
    'linear-gradient(135deg,#0b1e33,#2563eb)',
    'linear-gradient(135deg,#10294d,#14b8a6)',
    'linear-gradient(135deg,#3b0764,#a21caf)',
    'linear-gradient(135deg,#7c2d12,#ea580c)',
    'linear-gradient(135deg,#14532d,#16a34a)',
    'linear-gradient(135deg,#0a1628,#1abc9c)',
  ]
  let hash = 0
  for (const ch of name || '') hash = (hash * 31 + ch.charCodeAt(0)) >>> 0
  return palettes[hash % palettes.length]
}
