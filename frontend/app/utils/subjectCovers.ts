/**
 * 专栏封面解析（原 app/utils/subjectCovers.ts）：
 * 先用专栏封面 file_uid，没有则用深色底兜底。
 */
export function resolveSubjectCover(subject: { fileUid?: string; coverUrl?: string; uid?: string }): string {
  if (subject.coverUrl) return subject.coverUrl
  if (subject.fileUid) {
    if (subject.fileUid.startsWith('http') || subject.fileUid.startsWith('/')) return subject.fileUid
    return `/uploads/${subject.fileUid}`
  }
  return ''
}

export const SUBJECT_COVER_FALLBACK = 'linear-gradient(135deg,#0a1628,#10294d)'
