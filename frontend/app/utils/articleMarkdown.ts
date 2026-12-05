/**
 * 将文章 HTML 内容转为干净易读的 Markdown，供读者「复制全文给 AI」或「复制 Markdown」使用。
 * 纯字符串规则实现，无额外依赖，兼容 SSR 与浏览器环境。
 */
function decodeEntities(str: string): string {
  return str
    .replace(/&nbsp;/gi, ' ')
    .replace(/&lt;/gi, '<')
    .replace(/&gt;/gi, '>')
    .replace(/&amp;/gi, '&')
    .replace(/&quot;/gi, '"')
    .replace(/&#39;/gi, "'")
}

export function htmlToReadableMarkdown(html: string): string {
  if (!html) return ''
  const codePlaceholders: string[] = []

  // 先提取代码块，避免内部换行与标签被后续规则破坏
  let out = html.replace(/<pre[^>]*>\s*<code(?:[^>]*class="[^"]*language-([a-z0-9_+-]+)[^"]*")?[^>]*>([\s\S]*?)<\/code>\s*<\/pre>/gi, (_, lang, code) => {
    const clean = decodeEntities(String(code || '').replace(/<[^>]+>/g, '')).replace(/\r\n/g, '\n').trimEnd()
    const idx = codePlaceholders.length
    codePlaceholders.push(`\n\`\`\`${lang || ''}\n${clean}\n\`\`\`\n`)
    return `\n__CODE_BLOCK_${idx}__\n`
  })

  out = out
    .replace(/<h1[^>]*>([\s\S]*?)<\/h1>/gi, '\n# $1\n')
    .replace(/<h2[^>]*>([\s\S]*?)<\/h2>/gi, '\n## $1\n')
    .replace(/<h3[^>]*>([\s\S]*?)<\/h3>/gi, '\n### $1\n')
    .replace(/<h4[^>]*>([\s\S]*?)<\/h4>/gi, '\n#### $1\n')
    .replace(/<blockquote[^>]*>([\s\S]*?)<\/blockquote>/gi, (_, inner) => {
      const text = decodeEntities(String(inner || '').replace(/<[^>]+>/g, '')).trim()
      return `\n${text.split('\n').map(l => `> ${l.trim()}`).join('\n')}\n`
    })
    .replace(/<li[^>]*>([\s\S]*?)<\/li>/gi, '- $1\n')
    .replace(/<code[^>]*>([\s\S]*?)<\/code>/gi, (_, c) => `\`${decodeEntities(String(c || '').replace(/<[^>]+>/g, ''))}\``)
    .replace(/<a[^>]*href="([^"]+)"[^>]*>([\s\S]*?)<\/a>/gi, '[$2]($1)')
    .replace(/<(strong|b)[^>]*>([\s\S]*?)<\/\1>/gi, '**$2**')
    .replace(/<br\s*\/?>/gi, '\n')
    .replace(/<\/(p|div|section|article|ul|ol|tr|figure)>/gi, '\n\n')
    .replace(/<hr\s*\/?>/gi, '\n---\n')
    .replace(/<[^>]+>/g, '')

  out = decodeEntities(out)
    .replace(/\r\n/g, '\n')
    .replace(/[ \t]+\n/g, '\n')
    .replace(/\n{3,}/g, '\n\n')
    .trim()

  out = out.replace(/__CODE_BLOCK_(\d+)__/g, (_, i) => codePlaceholders[Number(i)] || '')
  return out.replace(/\n{3,}/g, '\n\n').trim()
}

export function buildArticleMarkdown(opts: {
  title: string
  url: string
  author?: string
  date?: string
  sortName?: string
  html: string
  withAiPrompt?: boolean
}): string {
  const metaParts = [
    opts.author ? `作者：${opts.author}` : '',
    opts.date ? `日期：${opts.date}` : '',
    opts.sortName ? `分类：${opts.sortName}` : '',
    `原文：${opts.url}`,
  ].filter(Boolean)

  const body = htmlToReadableMarkdown(opts.html)
  const doc = `# ${opts.title}\n\n${metaParts.join(' | ')}\n\n${body}`

  if (!opts.withAiPrompt) return doc
  return `以下是一篇来自「梦伟栈」的技术文章。请先通读原文，然后帮我总结核心要点，并准备回答我接下来的追问：\n\n---\n\n${doc}`
}
