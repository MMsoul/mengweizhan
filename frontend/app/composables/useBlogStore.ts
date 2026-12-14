import type { BlogDetail, BlogListItem, BlogSort, Subject, SubjectBlogItem, Tag } from './useApi'
import { AI_DAILY_SUBJECT_UID, isAiDailyTitle } from '~/utils/aiDaily'
import { unpackList, useApi } from './useApi'

export interface SiteSummary {
  total: number
  totalReads: number
  sortCounts: Record<string, number>
  topClicked: { oid: number; blogTitle: string; clickCount: number }[]
  authorRank: { name: string; count: number }[]
  oids: number[]
}

export interface BlogNeighbors {
  prev: { oid: number; blogTitle: string } | null
  next: { oid: number; blogTitle: string } | null
}

export interface BlogListResult {
  items: BlogListItem[]
  total: number
}

export interface SubjectDetailResult {
  subject: Subject
  items: SubjectBlogItem[]
}

interface CacheEntry<T> {
  data: T
  ts: number
}

const META_TTL_MS = 5 * 60 * 1000
const LIST_TTL_MS = 90 * 1000
const DETAIL_TTL_MS = 3 * 60 * 1000
const SUBJECT_TTL_MS = 2 * 60 * 1000

// 仅客户端使用的轻量内存 SWR 缓存与请求去重池（避免 SSR 跨请求共享）
const listCache = new Map<string, CacheEntry<BlogListResult>>()
const detailCache = new Map<string, CacheEntry<BlogDetail>>()
const neighborsCache = new Map<string, CacheEntry<BlogNeighbors>>()
const subjectDetailCache = new Map<string, CacheEntry<SubjectDetailResult>>()
const inflight = new Map<string, Promise<any>>()
const metaFetchedAt: Record<string, number> = {}
const hoverTimers = new Map<string, ReturnType<typeof setTimeout>>()

function isFresh(ts: number | undefined, ttlMs: number): boolean {
  return !!ts && Date.now() - ts < ttlMs
}

function dedupe<T>(key: string, loader: () => Promise<T>): Promise<T> {
  if (!import.meta.client) return loader()
  const existing = inflight.get(key)
  if (existing) return existing as Promise<T>
  const p = loader().finally(() => {
    inflight.delete(key)
  })
  inflight.set(key, p)
  return p
}

export interface BlogListParams {
  sortUid?: string
  tagUid?: string
  keyword?: string
  page?: number
  size?: number
  /** 首页列表专用：隐藏 AI 日报文章（日报只从顶栏专属页 + Hero 卡进入）；带搜索词时不生效，搜索仍可搜到日报 */
  excludeDaily?: boolean
}

export function blogListKey(params: BlogListParams) {
  return `s=${params.sortUid || ''}|t=${params.tagUid || ''}|k=${(params.keyword || '').trim()}|p=${params.page || 1}|sz=${params.size || 15}|xd=${params.excludeDaily && !params.keyword?.trim() ? 1 : 0}`
}

function normalizeSummary(raw: any): SiteSummary {
  const topRaw = raw?.topClicked ?? raw?.top_clicked ?? []
  const authorRaw = raw?.authorRank ?? raw?.author_rank ?? []
  return {
    total: Number(raw?.total ?? 0),
    totalReads: Number(raw?.totalReads ?? raw?.total_reads ?? 0),
    sortCounts: (raw?.sortCounts ?? raw?.sort_counts ?? {}) as Record<string, number>,
    topClicked: Array.isArray(topRaw)
      ? topRaw.map((b: any) => ({
          oid: Number(b.oid),
          blogTitle: b.blogTitle || b.title || '',
          clickCount: Number(b.clickCount ?? b.click_count ?? 0),
        }))
      : [],
    authorRank: Array.isArray(authorRaw)
      ? authorRaw.map((a: any) => ({ name: String(a.name || '伟伟'), count: Number(a.count ?? 0) }))
      : [],
    oids: Array.isArray(raw?.oids) ? raw.oids.map((n: any) => Number(n)).filter((n: number) => !Number.isNaN(n)) : [],
  }
}

export function useBlogStore() {
  const { get } = useApi()

  // 使用 useState 跨页面共享 & SSR 自动水合，避免重复请求
  const sorts = useState<BlogSort[]>('mwz-sorts', () => [])
  const tags = useState<Tag[]>('mwz-tags', () => [])
  const subjects = useState<Subject[]>('mwz-subjects', () => [])
  const summary = useState<SiteSummary | null>('mwz-summary', () => null)

  async function ensureSorts(force = false): Promise<BlogSort[]> {
    if (!force && sorts.value.length && (!import.meta.client || isFresh(metaFetchedAt.sorts, META_TTL_MS))) {
      return sorts.value
    }
    // SSR 水合后首次访问若已有数据，直接记录时间戳并瞬返回，不再重发首屏请求
    if (!force && import.meta.client && sorts.value.length && !metaFetchedAt.sorts) {
      metaFetchedAt.sorts = Date.now()
      return sorts.value
    }
    return dedupe('meta:sorts', async () => {
      const { items } = unpackList<BlogSort>(await get('/sorts'))
      sorts.value = items
      if (import.meta.client) metaFetchedAt.sorts = Date.now()
      return items
    })
  }

  async function ensureTags(force = false): Promise<Tag[]> {
    if (!force && tags.value.length && (!import.meta.client || isFresh(metaFetchedAt.tags, META_TTL_MS))) {
      return tags.value
    }
    if (!force && import.meta.client && tags.value.length && !metaFetchedAt.tags) {
      metaFetchedAt.tags = Date.now()
      return tags.value
    }
    return dedupe('meta:tags', async () => {
      const { items } = unpackList<Tag>(await get('/tags'))
      tags.value = items
      if (import.meta.client) metaFetchedAt.tags = Date.now()
      return items
    })
  }

  async function ensureSubjects(force = false): Promise<Subject[]> {
    if (!force && subjects.value.length && (!import.meta.client || isFresh(metaFetchedAt.subjects, META_TTL_MS))) {
      return subjects.value
    }
    if (!force && import.meta.client && subjects.value.length && !metaFetchedAt.subjects) {
      metaFetchedAt.subjects = Date.now()
      return subjects.value
    }
    return dedupe('meta:subjects', async () => {
      const { items } = unpackList<Subject>(await get('/subjects'))
      subjects.value = items
      if (import.meta.client) metaFetchedAt.subjects = Date.now()
      return items
    })
  }

  async function ensureSummary(force = false): Promise<SiteSummary> {
    if (!force && summary.value && (!import.meta.client || isFresh(metaFetchedAt.summary, LIST_TTL_MS))) {
      return summary.value
    }
    if (!force && import.meta.client && summary.value && !metaFetchedAt.summary) {
      metaFetchedAt.summary = Date.now()
      return summary.value
    }
    return dedupe('meta:summary', async () => {
      try {
        const raw = await get<any>('/blogs/summary')
        const parsed = normalizeSummary(raw)
        summary.value = parsed
        if (import.meta.client) metaFetchedAt.summary = Date.now()
        return parsed
      } catch {
        // 兼容未重启旧后端时的降级路径
        const { items, total } = unpackList<BlogListItem>(await get('/blogs', { status: 1, page: 1, size: 200 }))
        const counts: Record<string, number> = {}
        const byAuthor = new Map<string, number>()
        let totalReads = 0
        for (const b of items) {
          const sk = b.blogSortUid || ''
          counts[sk] = (counts[sk] ?? 0) + 1
          totalReads += b.clickCount ?? 0
          const author = b.author || '伟伟'
          byAuthor.set(author, (byAuthor.get(author) ?? 0) + 1)
        }
        const parsed: SiteSummary = {
          total: total || items.length,
          totalReads,
          sortCounts: counts,
          topClicked: [...items]
            .sort((a, b) => (b.clickCount ?? 0) - (a.clickCount ?? 0))
            .slice(0, 6)
            .map(b => ({ oid: b.oid, blogTitle: b.blogTitle, clickCount: b.clickCount ?? 0 })),
          authorRank: [...byAuthor.entries()]
            .map(([name, count]) => ({ name, count }))
            .sort((a, b) => b.count - a.count)
            .slice(0, 5),
          oids: items.map(b => b.oid).filter((n): n is number => typeof n === 'number'),
        }
        summary.value = parsed
        if (import.meta.client) metaFetchedAt.summary = Date.now()
        return parsed
      }
    })
  }

  function getCachedBlogList(params: BlogListParams): BlogListResult | null {
    if (!import.meta.client) return null
    const entry = listCache.get(blogListKey(params))
    return entry && isFresh(entry.ts, LIST_TTL_MS) ? entry.data : null
  }

  function seedBlogList(params: BlogListParams, data: BlogListResult) {
    if (!import.meta.client) return
    listCache.set(blogListKey(params), { data, ts: Date.now() })
  }

  async function fetchBlogList(
    params: BlogListParams,
    force = false,
  ): Promise<BlogListResult> {
    const key = blogListKey(params)
    if (!force && import.meta.client) {
      const hit = listCache.get(key)
      if (hit && isFresh(hit.ts, LIST_TTL_MS)) return hit.data
    }
    return dedupe(`list:${key}`, async () => {
      const baseQuery: Record<string, any> = { status: 1 }
      if (params.sortUid) baseQuery.sortUid = params.sortUid
      if (params.tagUid) baseQuery.tagUid = params.tagUid
      if (params.keyword?.trim()) baseQuery.keyword = params.keyword.trim()

      let res: BlogListResult
      if (params.excludeDaily && !params.keyword?.trim()) {
        // 首页隐藏 AI 日报：后端分页里日报与深度文混排，逐页过滤会出现条数空洞、
        // 总数对不上。站内文章量级小（百篇级），全量拉取后过滤再本地分页，
        // 每页条数与总数都准确；超过单页上限时循环补拉。
        const all: BlogListItem[] = []
        let backendTotal = Infinity
        for (let p = 1; all.length < backendTotal; p++) {
          const pageRes = unpackList<BlogListItem>(await get('/blogs', { ...baseQuery, page: p, size: 200 }))
          backendTotal = pageRes.total
          if (!pageRes.items.length) break
          all.push(...pageRes.items)
        }
        const filtered = all.filter(b => !isAiDailyTitle(b.blogTitle))
        const size = params.size || 15
        const start = ((params.page || 1) - 1) * size
        res = { items: filtered.slice(start, start + size), total: filtered.length }
      } else {
        res = unpackList<BlogListItem>(await get('/blogs', {
          ...baseQuery,
          page: params.page || 1,
          size: params.size || 15,
        }))
      }
      if (import.meta.client) listCache.set(key, { data: res, ts: Date.now() })
      return res
    })
  }

  function getCachedBlogDetail(oid: string | number): BlogDetail | null {
    if (!import.meta.client) return null
    const entry = detailCache.get(String(oid))
    return entry && isFresh(entry.ts, DETAIL_TTL_MS) ? entry.data : null
  }

  function seedBlogDetail(oid: string | number, data: BlogDetail) {
    if (!import.meta.client) return
    detailCache.set(String(oid), { data, ts: Date.now() })
  }

  async function fetchBlogDetail(oid: string | number, force = false): Promise<BlogDetail> {
    const id = String(oid)
    if (!force && import.meta.client) {
      const hit = detailCache.get(id)
      if (hit && isFresh(hit.ts, DETAIL_TTL_MS)) return hit.data
    }
    return dedupe(`blog:${id}`, async () => {
      const data = await get<BlogDetail>(`/blogs/${id}`)
      if (import.meta.client) detailCache.set(id, { data, ts: Date.now() })
      return data
    })
  }

  function getCachedNeighbors(oid: string | number): BlogNeighbors | null {
    if (!import.meta.client) return null
    const entry = neighborsCache.get(String(oid))
    return entry && isFresh(entry.ts, DETAIL_TTL_MS) ? entry.data : null
  }

  async function fetchNeighbors(oid: string | number): Promise<BlogNeighbors> {
    const id = String(oid)
    if (import.meta.client) {
      const hit = neighborsCache.get(id)
      if (hit && isFresh(hit.ts, DETAIL_TTL_MS)) return hit.data
    }
    return dedupe(`neighbors:${id}`, async () => {
      try {
        const raw = await get<any>(`/blogs/${id}/neighbors`)
        const norm = (x: any) => (x && x.oid ? { oid: Number(x.oid), blogTitle: x.blogTitle || x.title || '' } : null)
        const result: BlogNeighbors = { prev: norm(raw?.prev), next: norm(raw?.next) }
        if (import.meta.client) neighborsCache.set(id, { data: result, ts: Date.now() })
        return result
      } catch {
        return { prev: null, next: null }
      }
    })
  }

  function getCachedSubjectDetail(uid: string): SubjectDetailResult | null {
    if (!import.meta.client) return null
    const entry = subjectDetailCache.get(uid)
    return entry && isFresh(entry.ts, SUBJECT_TTL_MS) ? entry.data : null
  }

  function seedSubjectDetail(uid: string, data: SubjectDetailResult) {
    if (!import.meta.client) return
    subjectDetailCache.set(uid, { data, ts: Date.now() })
  }

  async function fetchSubjectDetail(uid: string, force = false): Promise<SubjectDetailResult> {
    if (!force && import.meta.client) {
      const hit = subjectDetailCache.get(uid)
      if (hit && isFresh(hit.ts, SUBJECT_TTL_MS)) return hit.data
    }
    return dedupe(`subject:${uid}`, async () => {
      const data = await get<SubjectDetailResult>(`/subjects/${uid}`)
      const result: SubjectDetailResult = { subject: data.subject, items: data.items ?? [] }
      if (import.meta.client) subjectDetailCache.set(uid, { data: result, ts: Date.now() })
      return result
    })
  }

  // ---- 德芙丝滑核心：悬停/聚焦提前 60ms 静默预热接口数据 ----
  function schedulePrefetch(key: string, fn: () => Promise<any>) {
    if (!import.meta.client) return
    if (hoverTimers.has(key)) return
    const timer = setTimeout(() => {
      hoverTimers.delete(key)
      fn().catch(() => {})
    }, 60)
    hoverTimers.set(key, timer)
  }

  function cancelPrefetch(key: string) {
    const timer = hoverTimers.get(key)
    if (timer) {
      clearTimeout(timer)
      hoverTimers.delete(key)
    }
  }

  function prefetchBlog(oid: string | number) {
    if (!import.meta.client || !oid) return
    const id = String(oid)
    if (getCachedBlogDetail(id)) return
    schedulePrefetch(`blog:${id}`, async () => {
      await Promise.allSettled([fetchBlogDetail(id), fetchNeighbors(id)])
    })
  }

  function cancelPrefetchBlog(oid: string | number) {
    cancelPrefetch(`blog:${oid}`)
  }

  function prefetchSubject(uid: string) {
    if (!import.meta.client || !uid) return
    if (getCachedSubjectDetail(uid)) return
    schedulePrefetch(`subject:${uid}`, () => fetchSubjectDetail(uid))
  }

  function prefetchNav(path: string) {
    if (!import.meta.client) return
    if (path === '/') {
      schedulePrefetch('nav:/', () => Promise.allSettled([
        fetchBlogList({ page: 1, size: 15, excludeDaily: true }),
        ensureSorts(),
        ensureTags(),
        ensureSubjects(),
        ensureSummary(),
      ]))
    } else if (path === '/subject') {
      schedulePrefetch('nav:/subject', () => ensureSubjects())
    } else if (path === '/sort') {
      schedulePrefetch('nav:/sort', () => Promise.allSettled([
        ensureSorts(),
        ensureTags(),
        ensureSummary(),
        fetchBlogList({ page: 1, size: 100 }),
      ]))
    } else if (path === '/daily') {
      schedulePrefetch('nav:/daily', () => fetchSubjectDetail(AI_DAILY_SUBJECT_UID))
    } else if (path === '/about') {
      schedulePrefetch('nav:/about', () => Promise.allSettled([
        ensureSummary(),
        ensureSubjects(),
        ensureSorts(),
      ]))
    }
  }

  return {
    sorts,
    tags,
    subjects,
    summary,
    ensureSorts,
    ensureTags,
    ensureSubjects,
    ensureSummary,
    getCachedBlogList,
    seedBlogList,
    fetchBlogList,
    getCachedBlogDetail,
    seedBlogDetail,
    fetchBlogDetail,
    getCachedNeighbors,
    fetchNeighbors,
    getCachedSubjectDetail,
    seedSubjectDetail,
    fetchSubjectDetail,
    prefetchBlog,
    cancelPrefetchBlog,
    prefetchSubject,
    prefetchNav,
  }
}
