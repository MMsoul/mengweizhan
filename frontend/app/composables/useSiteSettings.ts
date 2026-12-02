import type { SettingsResponse } from './useApi'

export function useSiteSettings() {
  const { get } = useApi()
  const settings = useState<SettingsResponse>('site-settings', () => ({}))

  async function load() {
    if (settings.value.site_name || settings.value.siteName) return settings.value
    try {
      const data = await get<SettingsResponse>('/settings')
      settings.value = data || {}
    } catch {
      // 后端不可用时用内置默认值降级展示
      settings.value = {
        site_name: '梦伟栈',
        summary: '专注技术分享：Java 后端、MySQL、Redis 面试系列，AI 编程工具与建站手记。',
        slogan: '共同学习 · 乐于分享 · 拥抱开源',
        author: '伟伟',
        record_num: '豫ICP备2023004300号-1',
      }
    }
    return settings.value
  }

  const siteName = computed(() => settings.value.site_name || settings.value.siteName || '梦伟栈')
  const slogan = computed(() => settings.value.slogan || '共同学习 · 乐于分享 · 拥抱开源')
  const summary = computed(() => settings.value.summary || '')
  const author = computed(() => settings.value.author || '伟伟')
  const recordNum = computed(() => settings.value.record_num || settings.value.recordNum || '豫ICP备2023004300号-1')

  return { settings, load, siteName, slogan, summary, author, recordNum }
}
