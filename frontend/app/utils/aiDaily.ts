/**
 * AI 日报共享工具（2026-12-14）
 * 日报文章标题格式：「AI 日报 YYYY-MM-DD｜头条」
 * 新格式标题可能拼三条头条：「AI 日报 YYYY-MM-DD｜头条1；头条2；头条3」，
 * 卡片/列表只取 ｜ 后、第一个 ； 前的主头条。
 */
export const AI_DAILY_SUBJECT_UID = 'a26f10596ad14afdaecab8248b8ec25f'

/** 是否 AI 日报文章（标题格式固定为「AI 日报 YYYY-MM-DD｜...」） */
export function isAiDailyTitle(title: string): boolean {
  return /^AI\s*日报\s*\d{4}-\d{2}-\d{2}\s*[｜|]/.test(String(title || '').trim())
}

export interface ParsedDailyTitle {
  /** YYYY-MM-DD，解析不到为空串 */
  date: string
  /** M月D日，解析不到为空串 */
  dateLabel: string
  /** 主头条（｜ 后第一个 ； 前） */
  headline: string
  /** ｜ 后的完整头条串（可能含 ； 拼的多条） */
  fullHeadline: string
}

export function parseDailyTitle(title: string): ParsedDailyTitle {
  const m = String(title || '').match(/(\d{4})-(\d{2})-(\d{2})\s*[｜|]\s*(.+)$/)
  if (!m) {
    return { date: '', dateLabel: '', headline: String(title || ''), fullHeadline: String(title || '') }
  }
  const fullHeadline = m[4].trim()
  const headline = fullHeadline.split(/[；;]/)[0].trim()
  return {
    date: `${m[1]}-${m[2]}-${m[3]}`,
    dateLabel: `${Number(m[2])}月${Number(m[3])}日`,
    headline,
    fullHeadline,
  }
}
