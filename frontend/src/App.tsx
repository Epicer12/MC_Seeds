import { useEffect, useState } from 'react'
import { fetchPlatform } from './api/client'
import type { PlatformInfo } from './api/types'
import { AppNav, parseAppPage, type AppPage } from './components/AppNav'
import { PlatformBanner } from './components/PlatformBanner'
import { LootSearchPage } from './pages/LootSearchPage'
import { StructureSearchPage } from './pages/StructureSearchPage'
import './App.css'
import './styles/minecraft-theme.css'

function App() {
  const [platform, setPlatform] = useState<PlatformInfo | null>(null)
  const [platformError, setPlatformError] = useState<string | null>(null)
  const [platformLoading, setPlatformLoading] = useState(true)
  const [page, setPage] = useState<AppPage>(() => parseAppPage(window.location.hash))

  useEffect(() => {
    let cancelled = false

    async function loadPlatform() {
      setPlatformLoading(true)
      try {
        const info = await fetchPlatform()
        if (!cancelled) {
          setPlatform(info)
          setPlatformError(null)
        }
      } catch (err) {
        if (!cancelled) {
          setPlatformError(err instanceof Error ? err.message : 'Failed to load platform')
        }
      } finally {
        if (!cancelled) {
          setPlatformLoading(false)
        }
      }
    }

    void loadPlatform()
    return () => {
      cancelled = true
    }
  }, [])

  useEffect(() => {
    const onHashChange = () => setPage(parseAppPage(window.location.hash))
    window.addEventListener('hashchange', onHashChange)
    return () => window.removeEventListener('hashchange', onHashChange)
  }, [])

  return (
    <div className="app mc-app">
      <header className="hero-header">
        <h1>MC Seed Platform</h1>
        <p className="tagline">Constraint-based seed search for Minecraft 1.17 and below</p>
        <AppNav active={page} />
      </header>

      <main>
        {page === 'structure' ? (
          <StructureSearchPage platform={platform} />
        ) : (
          <LootSearchPage platform={platform} />
        )}
      </main>

      <footer className="app-footer">
        <PlatformBanner
          platform={platform}
          loading={platformLoading}
          error={platformError}
          variant="footer"
        />
      </footer>
    </div>
  )
}

export default App
