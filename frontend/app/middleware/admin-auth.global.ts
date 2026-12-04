/**
 * 后台路由守卫（项 2）：/admin 下所有页面，未登录跳转 /login。
 * token 只存在 localStorage（mwz_token），服务端渲染时读不到，
 * 所以服务端放行、由 AdminShell 只渲染“正在验证登录…”占位不输出后台内容；
 * 客户端导航与挂载后在这里（及 AdminShell 的 onMounted）做跳转，
 * 已登录用户不受影响。
 */
export default defineNuxtRouteMiddleware((to) => {
  if (!to.path.startsWith('/admin')) return
  if (!import.meta.client) return
  if (isLoggedIn()) return
  return navigateTo({ path: '/login', query: { redirect: to.fullPath } })
})
