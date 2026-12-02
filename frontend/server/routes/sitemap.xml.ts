/**
 * sitemap.xml 由 Nitro 直出：固定页 + 最近 100 篇已发布文章。
 */
export default defineEventHandler(async (event) => {
  const config = useRuntimeConfig()
  const apiBase = (config.public.apiBase as string) || 'http://127.0.0.1:18080'
  const siteUrl = (config.public.siteUrl as string) || 'https://www.mengweizhan.com'
  const fixed = ['/', '/subject', '/sort', '/question']
  let urls = fixed.map(p => ({ loc: `${siteUrl}${p}`, lastmod: new Date().toISOString().slice(0, 10) }))
  try {
    const data: any = await $fetch(`${apiBase}/api/blogs`, { query: { status: 1, page: 1, size: 100 } })
    const items = data?.items ?? data?.records ?? data?.list ?? []
    for (const b of items) {
      urls.push({ loc: `${siteUrl}/info/${b.oid}`, lastmod: (b.updateTime || b.createTime || '').slice(0, 10) || new Date().toISOString().slice(0, 10) })
    }
  } catch { /* 后端不可用时只出固定页 */ }
  setHeader(event, 'content-type', 'application/xml')
  return `<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">\n${urls.map(u => `  <url><loc>${u.loc}</loc><lastmod>${u.lastmod}</lastmod></url>`).join('\n')}\n</urlset>`
})
