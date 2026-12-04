/**
 * 全站「月夜水阁 / 晨雾宣纸」双天色状态管理：
 * - 自动模式：按访客本地时间区分（06:00–18:59 晨雾宣纸；19:00–05:59 月夜水阁）
 * - 手动切换：写入 localStorage 并绑定当前昼夜时段（同一时段内刷新保持手动选择，
 *   到下一个日出/日落节点自动恢复随时间同步，避免永久卡死在相反时段）
 */
export type SiteTheme = 'night' | 'dawn'

const STORAGE_KEY = 'mwz_theme_v2'

export function getAutoThemeForDate(d = new Date()): { theme: SiteTheme; slot: string } {
  const h = d.getHours()
  const isDay = h >= 6 && h < 19
  const ref = new Date(d)
  if (h < 6) ref.setDate(ref.getDate() - 1)
  const y = ref.getFullYear()
  const m = String(ref.getMonth() + 1).padStart(2, '0')
  const day = String(ref.getDate()).padStart(2, '0')
  const theme: SiteTheme = isDay ? 'dawn' : 'night'
  return { theme, slot: `${y}-${m}-${day}-${theme}` }
}

function readStoredOverride(currentSlot: string): SiteTheme | null {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (!raw) return null
    const parsed = JSON.parse(raw) as { theme?: SiteTheme; slot?: string }
    if (parsed && parsed.slot === currentSlot && (parsed.theme === 'night' || parsed.theme === 'dawn')) {
      return parsed.theme
    }
  } catch {
    // 忽略损坏的本地存储
  }
  return null
}

function applyThemeToDom(theme: SiteTheme) {
  if (!import.meta.client) return
  document.documentElement.dataset.theme = theme
}

function resolveInitialClientTheme(): { theme: SiteTheme; isManual: boolean } {
  const { theme: autoTheme, slot } = getAutoThemeForDate()
  const override = readStoredOverride(slot)
  if (override) return { theme: override, isManual: true }
  return { theme: autoTheme, isManual: false }
}

let timerStarted = false

export function useTheme() {
  const theme = useState<SiteTheme>('mwz-theme', () => {
    if (import.meta.client) {
      const domTheme = document.documentElement.dataset.theme
      if (domTheme === 'dawn' || domTheme === 'night') return domTheme
      return resolveInitialClientTheme().theme
    }
    return 'night'
  })
  const isManual = useState<boolean>('mwz-theme-manual', () => false)

  function syncFromClock() {
    if (!import.meta.client) return
    const resolved = resolveInitialClientTheme()
    theme.value = resolved.theme
    isManual.value = resolved.isManual
    applyThemeToDom(theme.value)
  }

  function initTheme() {
    if (!import.meta.client) return
    syncFromClock()
    if (!timerStarted) {
      timerStarted = true
      window.setInterval(syncFromClock, 60_000)
    }
  }

  function setTheme(next: SiteTheme) {
    theme.value = next
    if (import.meta.client) {
      const { theme: autoTheme, slot } = getAutoThemeForDate()
      applyThemeToDom(next)
      if (next === autoTheme) {
        isManual.value = false
        try { localStorage.removeItem(STORAGE_KEY) } catch {}
      } else {
        isManual.value = true
        try { localStorage.setItem(STORAGE_KEY, JSON.stringify({ theme: next, slot })) } catch {}
      }
    }
  }

  function toggleTheme() {
    setTheme(theme.value === 'night' ? 'dawn' : 'night')
  }

  return { theme, isManual, initTheme, setTheme, toggleTheme }
}
