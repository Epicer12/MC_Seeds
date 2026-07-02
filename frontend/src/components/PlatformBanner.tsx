import type { PlatformInfo } from '../api/types'

interface PlatformBannerProps {
  platform: PlatformInfo | null
  loading: boolean
  error: string | null
  variant?: 'banner' | 'footer'
}

export function PlatformBanner({
  platform,
  loading,
  error,
  variant = 'banner',
}: PlatformBannerProps) {
  const className = variant === 'footer' ? 'banner footer-banner' : 'banner'

  if (loading) {
    return <p className={`${className} muted`}>Loading platform info…</p>
  }

  if (error) {
    return (
      <p className={`${className} error`} role="alert">
        Could not reach the API: {error}. Is GlassFish running at port 8080?
      </p>
    )
  }

  if (!platform) {
    return null
  }

  return (
    <div className={className}>
      <p className="scope">{platform.scope}</p>
      <p className="muted">
        Default version: <strong>{platform.defaultVersion}</strong> · Simulated:{' '}
        <strong>{platform.targetVersion}</strong>
      </p>
    </div>
  )
}
