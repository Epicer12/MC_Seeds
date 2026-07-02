import { useEffect, useMemo, useState } from 'react'
import {
  formatStructureLabel,
  structureIconCandidates,
} from '../lib/structureIcons'

interface StructureIconProps {
  structureId: string
  size?: number
  className?: string
}

export function StructureIcon({ structureId, size = 48, className }: StructureIconProps) {
  const candidates = useMemo(() => structureIconCandidates(structureId), [structureId])
  const [candidateIndex, setCandidateIndex] = useState(0)

  useEffect(() => {
    setCandidateIndex(0)
  }, [structureId, candidates])

  const exhausted = candidateIndex >= candidates.length
  const label = formatStructureLabel(structureId)
  const iconClass = className ? `structure-icon ${className}` : 'structure-icon'

  if (exhausted) {
    return (
      <span
        className={`structure-icon-fallback ${className ?? ''}`.trim()}
        style={{ width: size, height: size, fontSize: Math.max(12, size * 0.35) }}
        title={label}
        aria-hidden
      >
        {structureId.charAt(0).toUpperCase()}
      </span>
    )
  }

  return (
    <img
      src={candidates[candidateIndex]}
      width={size}
      height={size}
      alt=""
      title={label}
      className={iconClass}
      draggable={false}
      onError={() => setCandidateIndex((i) => i + 1)}
    />
  )
}
