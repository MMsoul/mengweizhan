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
 *
 * 2026-12-14 补齐：其余 6 个专栏（分布式/系统化设计/与凤行/AI 日报/
 * AI 编程/AI 应用开发）的封面经上传接口存到 OSS，但上传返回的 file_uid
 * 与实际文件名不一致，兜底路径 `/uploads/<file_uid>` 仍全部 404，
 * 故同样按专栏 uid 在下表登记 OSS 上的真实路径。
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

/** 专栏 uid -> 新封面真实路径（2026-12-04 重配 5 个，2026-12-14 补齐其余 6 个；原 file_uid 已失效） */
export const SUBJECT_COVER_BY_UID: Record<string, string> = {
  '76f0c66881f555d731cf7ef5237b4f74': '/uploads/2026/12/subject-java.webp', // Java 基础
  '0d01f0ca7ecdf805a4b9268c48d6a096': '/uploads/2026/12/subject-mysql.webp', // Mysql
  '47a0fa5c0bcdd524f29fc242d6ee5b67': '/uploads/2026/12/subject-redis.webp', // Redis
  'c702683c40b8c535be2742c365b1c50d': '/uploads/2026/12/subject-spring.webp', // Spring学习
  '7b9963752bb10eb349a3a93f096c6905': '/uploads/2026/12/subject-meimei.webp', // 美美独享
  'fb1b679b43ff9c3fa9302e713d8dd489': '/uploads/2026/12/3022a7f5239f4ef9b02e102a4dcb0670.jpg', // 分布式
  '6b8d0ed4bd3cace6c9e38136f4c1b928': '/uploads/2026/12/b9ac61c68ee248249bda8a5952ccb549.jpg', // 系统化设计
  '760f9e2f79d8ef709b685c5465ca6c70': '/uploads/2026/12/8386755b8aa149f899111e16da1b55b9.jpg', // 与凤行
  'a26f10596ad14afdaecab8248b8ec25f': '/uploads/2026/12/c7adf2973f044080bfbc3001b17382cb.jpg', // AI 日报
  '687d59e750f1406cbdcc9dbef06e374b': '/uploads/2026/12/78dcf001b4a14500a59d7c8ee0e2523f.jpg', // AI 编程
  'a8b033cf664b495a857ccaf2bb3bbde6': '/uploads/2026/12/ae7fb7420d404d4a9f7d4df5c90e923b.jpg', // AI 应用开发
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
