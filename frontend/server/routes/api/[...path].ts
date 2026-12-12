/**
 * Nitro 代理：/api/** -> 后端 {apiBase}/api/**（原 server/routes/api/[...path].ts 的行为）
 * - 原样转发 method/query/body
 * - 透传 authorization、content-type、user-agent、x-client-id
 * - 真实客户端 IP 写进 x-forwarded-for（仅信任本机/内网来源的 XFF）
 * - 后端不可用时返回 502 + 友好提示，页面降级展示
 */
export default defineEventHandler(async (event) => {
  const config = useRuntimeConfig()
  const apiBase = (config.public.apiBase as string) || 'http://127.0.0.1:18080'
  const path = event.context.params?.path || ''
  const query = getQuery(event)
  const qs = new URLSearchParams(query as Record<string, string>).toString()
  const url = `${apiBase}/api/${path}${qs ? `?${qs}` : ''}`

  const headers: Record<string, string> = {}
  for (const name of ['authorization', 'content-type', 'user-agent', 'x-client-id']) {
    const v = getHeader(event, name)
    if (v) headers[name] = v
  }
  const forwardedFor = getHeader(event, 'x-forwarded-for')
  const clientIp = getRequestIP(event, { xForwardedFor: true })
  headers['x-forwarded-for'] = forwardedFor && /^(127\.0\.0\.1|::1|172\.(17|18)\.)/.test(forwardedFor)
    ? forwardedFor
    : (clientIp || '')

  const method = getMethod(event)
  let body: unknown
  if (method !== 'GET' && method !== 'HEAD') {
    const contentType = getHeader(event, 'content-type') || ''
    if (contentType.includes('multipart/form-data')) {
      // 不要用 readMultipartFormData 解析后再发：解析结果是对象数组，
      // $fetch 会把它序列化成 JSON，而原 content-type 仍是 multipart，
      // 后端 Spring 会报 Required part 'file' is not present。
      // 直接转发原始字节流，保留原 boundary。
      body = await readRawBody(event, false)
    } else {
      body = await readRawBody(event)
    }
  }

  try {
    return await $fetch.raw(url, { method, headers, body })
      .then((res) => {
        setResponseStatus(event, res.status)
        res.headers.forEach((v, k) => {
          const lower = k.toLowerCase()
          if (v && !['content-length', 'connection', 'transfer-encoding', 'content-encoding'].includes(lower)) {
            setHeader(event, k, v)
          }
        })
        return res._data
      })
  } catch (e: any) {
    const status = e?.response?.status
    if (status) {
      setResponseStatus(event, status)
      return e.response._data ?? { error: '后端返回错误' }
    }
    setResponseStatus(event, 502)
    return { error: '后端服务不可用', detail: '无法连接到后端，请确认后端已启动（GET /api/health）' }
  }
})
