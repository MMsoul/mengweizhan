/**
 * /llms.txt 由 Nitro 动态直出（遵循 llmstxt.org 规范）：
 * 为 AI 搜索引擎与编程助手（ChatGPT / Claude / DeepSeek / Cursor 等）
 * 提供结构化的全站专栏与文章索引，提升 GEO 引用准确度。
 */
export default defineEventHandler(async (event) => {
  const config = useRuntimeConfig()
  const apiBase = String(config.public.apiBase || 'http://127.0.0.1:18080').replace(/\/$/, '')
  const siteUrl = String(config.public.siteUrl || 'https://www.mengweizhan.com').replace(/\/$/, '')

  const lines: string[] = [
    '# 梦伟栈',
    '',
    '> 共同学习 · 乐于分享 · 拥抱开源 —— 伟伟爱编程的个人技术博客，聚焦 Java 后端、MySQL、Redis、面试学习与 AI 工程实践。',
    '',
    `- 站点首页: ${siteUrl}/`,
    `- 网站地图: ${siteUrl}/sitemap.xml`,
    '',
    '## 核心页面',
    '',
    `- [首页](${siteUrl}/): 最新技术文章与分类筛选`,
    `- [精选专栏](${siteUrl}/subject): 系统化专题系列文章`,
    `- [分类与归档](${siteUrl}/sort): 按分类、标签与月份归档浏览`,
    `- [开发工具箱](${siteUrl}/tools): JSON/Java 类生成、时间戳、SQL IN 拼接、编解码、正则、Token 估算与实战 Prompt 模板`,
    `- [关于梦伟栈](${siteUrl}/about): 站长简介、常用技术栈与友情链接`,
  ]

  try {
    const subData: any = await $fetch(`${apiBase}/api/subjects`)
    const subjects = subData?.items ?? subData?.records ?? subData?.list ?? (Array.isArray(subData) ? subData : [])
    const subjectLines: string[] = []
    for (const s of subjects) {
      // Nitro 服务端直连后端跳过前端 useApi().normalizeKeys()，需兼容原始 snake_case 字段
      const name = String(s.subjectName || s.subject_name || s.name || '').replace(/\s+/g, ' ').trim()
      if (!name || !s.uid) continue
      const summary = String(s.summary || '').replace(/\s+/g, ' ').trim()
      const itemsCount = s.itemsCount ?? s.items_count
      const countPart = itemsCount != null ? `（共 ${itemsCount} 篇）` : ''
      subjectLines.push(`- [${name}](${siteUrl}/subject/${s.uid})${summary ? `: ${summary}` : ''}${countPart}`)
    }
    if (subjectLines.length) {
      lines.push('', `## 精选专栏（共 ${subjectLines.length} 个）`, '', ...subjectLines)
    }
  } catch { /* 后端不可用时降级输出固定导航 */ }

  try {
    const seen = new Set<string>()
    const articleLines: string[] = []
    for (let page = 1; page <= 50; page++) {
      const data: any = await $fetch(`${apiBase}/api/blogs`, { query: { status: 1, page, size: 100 } })
      const items = data?.items ?? data?.records ?? data?.list ?? []
      if (!items.length) break
      for (const b of items) {
        if (b?.oid == null) continue
        const url = `${siteUrl}/info/${b.oid}`
        if (seen.has(url)) continue
        seen.add(url)
        const title = String(b.blogTitle || b.title || '').replace(/\s+/g, ' ').trim()
        if (!title) continue
        const summary = String(b.blogSummary || b.summary || '').replace(/\s+/g, ' ').trim()
        const date = String(b.createTime || b.create_time || '').slice(0, 10)
        const suffix = [summary, date ? `(${date})` : ''].filter(Boolean).join(' ')
        articleLines.push(`- [${title}](${url})${suffix ? `: ${suffix}` : ''}`)
      }
      if (items.length < 100) break
    }
    if (articleLines.length) {
      lines.push('', `## 全部文章（共 ${articleLines.length} 篇）`, '', ...articleLines)
    }
  } catch { /* 后端不可用时忽略文章段 */ }

  setHeader(event, 'content-type', 'text/plain; charset=utf-8')
  setHeader(event, 'cache-control', 'public, max-age=300')
  return lines.join('\n') + '\n'
})
