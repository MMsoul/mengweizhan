export interface PageResponse<T> {
  items?: T[]
  records?: T[]
  list?: T[]
  total?: number
  page?: number
  size?: number
}

export interface BlogListItem {
  oid: number
  uid?: string
  blogTitle: string
  blogSummary?: string
  blogContent?: string
  blogSortUid?: string
  tagUid?: string
  tagNames?: string[]
  clickCount?: number
  commentCount?: number
  fileUid?: string
  coverUrl?: string
  status?: number
  isPublish?: number
  level?: number
  author?: string
  createTime?: string
  updateTime?: string
}

export interface BlogDetail extends BlogListItem {
  blogContent: string
  sortName?: string
  openComment?: number
  isOriginal?: number
  type?: number
  outsideLink?: string
}

export interface BlogSort { uid: string; sortName: string; content?: string; status?: number; sort?: number; clickCount?: number }
export interface Tag { uid: string; content: string; status?: number; sort?: number; clickCount?: number }
export interface Subject { uid: string; subjectName: string; summary?: string; fileUid?: string; coverUrl?: string; clickCount?: number; itemsCount?: number; status?: number; sort?: number; author?: string; content?: string }
export interface SubjectBlogItem { uid?: string; blogOid?: number; blogUid?: string; title?: string; blogTitle?: string; coverUrl?: string; sort?: number; tryRead?: number }
export interface Question { uid: string; oid?: number; title: string; summary?: string; content?: string; clickCount?: number; replyCount?: number; status?: number; userUid?: string; createTime?: string }
export interface CommentView { uid: string; content: string; userUid?: string; createTime?: string; blogOid?: number; questionOid?: number }
export interface SettingsResponse { site_name?: string; siteName?: string; summary?: string; slogan?: string; about_me?: string; aboutMe?: string; keyword?: string; author?: string; record_num?: string; recordNum?: string; email?: string; github?: string; gitee?: string; links?: BlogLink[] }
export interface BlogLink { uid: string; title: string; summary?: string; url: string; clickCount?: number; status?: number; sort?: number; linkStatus?: number }

function getClientId(): string {
  if (!import.meta.client) return ''
  let id = localStorage.getItem('mwz_client_id')
  if (!id) {
    const bytes = new Uint8Array(16)
    crypto.getRandomValues(bytes)
    id = Array.from(bytes).map(b => b.toString(16).padStart(2, '0')).join('')
    localStorage.setItem('mwz_client_id', id)
  }
  return id
}

export function getToken(): string {
  if (!import.meta.client) return ''
  return localStorage.getItem('mwz_token') || ''
}

export function setToken(token: string) {
  localStorage.setItem('mwz_token', token)
}

export function clearToken() {
  localStorage.removeItem('mwz_token')
}

export function isLoggedIn(): boolean {
  return !!getToken()
}

/** 解包后端分页/列表的三种形态：PageResponse{items} / {records} / {list} / 裸数组 */
export function unpackList<T>(data: any): { items: T[]; total: number } {
  if (Array.isArray(data)) return { items: data, total: data.length }
  if (!data) return { items: [], total: 0 }
  const items = data.items ?? data.records ?? data.list ?? []
  return { items: Array.isArray(items) ? items : [], total: data.total ?? items.length ?? 0 }
}

/**
 * 后端（生产 jar 实测）返回 snake_case 字段（title、blog_sort_uid、click_count、
 * create_time……），而前端模板统一用 camelCase（blogTitle、blogSortUid……）。
 * 原站前端在客户端做过同样的转换，重建时漏了，导致 SSR 标题/摘要全空。
 * 这里把所有响应递归转换：保留原 key 的同时补 camelCase key（双 key 兼容），
 * 特例 tag_uids（逗号字符串）另外补 tagUid。
 */
function toCamelKey(key: string): string {
  return key.replace(/_([a-z])/g, (_, c: string) => c.toUpperCase())
}

export function normalizeKeys(value: any): any {
  if (Array.isArray(value)) return value.map(normalizeKeys)
  if (value && typeof value === 'object') {
    const out: Record<string, any> = {}
    for (const [k, v] of Object.entries(value)) {
      const nv = normalizeKeys(v)
      out[k] = nv
      const ck = toCamelKey(k)
      if (ck !== k) out[ck] = nv
      if (k === 'tag_uids') out.tagUid = v
      // 后端 DTO 字段名与前端命名不是单纯的下划线/驼峰之别，而是改名：
      // title→blogTitle、summary→blogSummary、content→blogContent
      if (k === 'title') out.blogTitle = v
      if (k === 'summary') out.blogSummary = v
      if (k === 'content') out.blogContent = v
    }
    return out
  }
  return value
}

export function useApi() {
  const config = useRuntimeConfig()
  const base = config.public.apiBase as string

  async function request<T>(path: string, opts: { method?: string; body?: any; query?: Record<string, any>; auth?: boolean } = {}): Promise<T> {
    const headers: Record<string, string> = {}
    const token = getToken()
    if (token) headers.Authorization = `Bearer ${token}`
    const clientId = getClientId()
    if (clientId) headers['x-client-id'] = clientId
    if (opts.body && !(opts.body instanceof FormData)) headers['Content-Type'] = 'application/json'
    // 浏览器端走同源 Nitro 代理 /api/*；SSR 端直接调后端基地址。
    const url = import.meta.client ? `/api${path}` : `${base}/api${path}`
    const res = await $fetch<T>(url, {
      method: opts.method || 'GET',
      headers,
      query: opts.query,
      body: opts.body,
    })
    return normalizeKeys(res) as T
  }

  return {
    get: <T>(path: string, query?: Record<string, any>) => request<T>(path, { query }),
    post: <T>(path: string, body?: any) => request<T>(path, { method: 'POST', body }),
    put: <T>(path: string, body?: any) => request<T>(path, { method: 'PUT', body }),
    patch: <T>(path: string, body?: any) => request<T>(path, { method: 'PATCH', body }),
    del: <T>(path: string) => request<T>(path, { method: 'DELETE' }),
    upload: async (file: File) => {
      const form = new FormData()
      form.append('file', file)
      return await request<{ url: string; fileName?: string; size?: number; uid?: string }>('/admin/upload', { method: 'POST', body: form })
    },
  }
}
