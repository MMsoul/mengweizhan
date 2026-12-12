/**
 * 静态图片 / 上传资源域名解析（支持 NUXT_PUBLIC_ASSET_BASE，如 https://img.mengweizhan.com）。
 * - 未配置时原样返回相对路径（/uploads/...、/hero/...），零破坏本地开发与回滚；
 * - 配置后将 /uploads/** 与 /hero/** 改写为 OSS/CDN 绝对地址，省去服务器小带宽与 301 重定向。
 */
export function resolveAssetUrl(url: string | undefined | null, assetBase?: string): string {
  if (!url) return ''
  const base = (assetBase || '').trim().replace(/\/+$/, '')
  if (!base) return url
  if (url.startsWith('/uploads/') || url.startsWith('/hero/')) {
    return `${base}${url}`
  }
  return url
}

/** 将正文 HTML 片段里的相对 /uploads/ 图片地址改写为 OSS 绝对地址 */
export function rewriteHtmlUploads(html: string, assetBase?: string): string {
  if (!html) return ''
  const base = (assetBase || '').trim().replace(/\/+$/, '')
  if (!base) return html
  return html.replace(/(\bsrc=)(["'])\/uploads\//gi, `$1$2${base}/uploads/`)
}
