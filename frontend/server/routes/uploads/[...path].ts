/**
 * /uploads/** 只代理 GET 图片到后端 uploads 静态目录。
 */
export default defineEventHandler(async (event) => {
  const config = useRuntimeConfig()
  const apiBase = (config.public.apiBase as string) || 'http://127.0.0.1:18080'
  const path = event.context.params?.path || ''
  if (getMethod(event) !== 'GET') {
    setResponseStatus(event, 405)
    return { error: '仅支持 GET' }
  }
  try {
    const res = await $fetch.raw(`${apiBase}/uploads/${path}`, { method: 'GET', responseType: 'arrayBuffer' })
    setResponseStatus(event, res.status)
    const ct = res.headers.get('content-type')
    if (ct) setHeader(event, 'content-type', ct)
    return Buffer.from(res._data as ArrayBuffer)
  } catch {
    setResponseStatus(event, 404)
    return { error: '图片不存在' }
  }
})
