export type AppPage = 'structure' | 'loot'

export function parseAppPage(hash: string): AppPage {
  return hash === '#loot' ? 'loot' : 'structure'
}

export function pageHash(page: AppPage): string {
  return page === 'loot' ? '#loot' : '#structure'
}

interface AppNavProps {
  active: AppPage
}

export function AppNav({ active }: AppNavProps) {
  return (
    <nav className="app-nav" aria-label="Search mode">
      <a
        href="#structure"
        className={`app-nav__link${active === 'structure' ? ' app-nav__link--active' : ''}`}
      >
        Structure search
      </a>
      <a
        href="#loot"
        className={`app-nav__link${active === 'loot' ? ' app-nav__link--active' : ''}`}
      >
        Chest loot search
      </a>
    </nav>
  )
}
