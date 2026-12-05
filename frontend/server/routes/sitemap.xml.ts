/**
 * sitemap.xml 由 Nitro 直出：固定页 + 全部已发布文章（分页拉取，不设 100 篇上限）。
 */
export default defineEventHandler(async (event) => {
  const config = useRuntimeConfig()
  const apiBase = (config.public.apiBase as string) || 'http://127.0.0.1:18080'
  const siteUrl = (config.public.siteUrl as string) || 'https://www.mengweizhan.com'
  const fixed = ['/', '/subject', '/sort', '/tools', '/about']
  const urls = fixed.map(p => ({ loc: `${siteUrl}${p}`, lastmod: new Date().toISOString().slice(0, 10) }))
  try {
    // 分页拉全部已发布文章；每页 100，上限 50 页（5000 篇）防死循环
    const seen = new Set<string>()
    for (let page = 1; page <= 50; page++) {
      const data: any = await $fetch(`${apiBase}/api/blogs`, { query: { status: 1, page, size: 100 } })
      const items = data?.items ?? data?.records ?? data?.list ?? []
      if (!items.length) break
      for (const b of items) {
        const loc = `${siteUrl}/info/${b.oid}`
        if (seen.has(loc)) continue
        seen.add(loc)
        const lastmod = String(b.updateTime || b.update_time || b.createTime || b.create_time || '').slice(0, 10) || new Date().toISOString().slice(0, 10)
        urls.push({ loc, lastmod })
      }
      if (items.length < 100) break
    }
  } catch { /* 后端不可用时只出固定页 */ }
  setHeader(event, 'content-type', 'application/xml')
  return `<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">\n${urls.map(u => `  <url><loc>${u.loc}</loc><lastmod>${u.lastmod}</lastmod></url>`).join('\n')}\n</urlset>`
})
