import { useEffect, useMemo, useState } from 'react'
import { formatItemLabel, itemBaseName, itemIconCandidates } from '../lib/itemIcons'

interface ItemIconProps {
  item: string
  /** Pixel size; omit when parent CSS sets dimensions (chest slots). */
  size?: number
  title?: string
  className?: string
}

export function ItemIcon({ item, size, title, className }: ItemIconProps) {
  const candidates = useMemo(() => itemIconCandidates(item), [item])
  const [candidateIndex, setCandidateIndex] = useState(0)

  useEffect(() => {
    setCandidateIndex(0)
  }, [item, candidates])

  const exhausted = candidateIndex >= candidates.length
  const label = formatItemLabel(item)
  const dimensionStyle =
    size != null ? ({ width: size, height: size } as const) : undefined

  if (exhausted) {
    return (
      <span
        className={className ? `item-icon-fallback ${className}` : 'item-icon-fallback'}
        style={{
          ...dimensionStyle,
          fontSize: size != null ? Math.max(10, size * 0.4) : undefined,
        }}
        title={title ?? label}
        aria-hidden
      >
        {itemBaseName(item).charAt(0).toUpperCase()}
      </span>
    )
  }

  return (
    <img
      src={candidates[candidateIndex]}
      {...(size != null ? { width: size, height: size } : {})}
      alt=""
      title={title ?? label}
      className={className ? `item-icon ${className}` : 'item-icon'}
      style={dimensionStyle}
      draggable={false}
      onError={() => setCandidateIndex((i) => i + 1)}
    />
  )
}
