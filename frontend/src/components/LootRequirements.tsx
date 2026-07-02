import { useEffect, useMemo, useState } from 'react'
import { fetchLootCatalog } from '../api/client'
import type { LootItemRequirement } from '../api/types'
import { evaluateLootRequest } from '../lib/loot'
import { ChestLootPicker } from './ChestLootPicker'

interface LootRequirementsProps {
  structure: string
  version: string
  lootSearchStructures: string[]
  requirements: LootItemRequirement[]
  onChange: (requirements: LootItemRequirement[]) => void
  onRollBudgetErrorsChange?: (errors: string[]) => void
}

export function LootRequirements({
  structure,
  version,
  lootSearchStructures,
  requirements,
  onChange,
  onRollBudgetErrorsChange,
}: LootRequirementsProps) {
  const [catalog, setCatalog] = useState<Awaited<ReturnType<typeof fetchLootCatalog>> | null>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const supportsLoot = lootSearchStructures.includes(structure)
  const rollBudgetErrors = useMemo(
    () => (catalog ? evaluateLootRequest(catalog, requirements).constraint.errors : []),
    [catalog, requirements],
  )

  useEffect(() => {
    onRollBudgetErrorsChange?.(rollBudgetErrors)
  }, [onRollBudgetErrorsChange, rollBudgetErrors])

  useEffect(() => {
    if (!supportsLoot) {
      setCatalog(null)
      setError(null)
      return
    }

    let cancelled = false
    setLoading(true)
    setError(null)

    void fetchLootCatalog(structure, version)
      .then((data) => {
        if (!cancelled) {
          setCatalog(data)
        }
      })
      .catch((err) => {
        if (!cancelled) {
          setError(err instanceof Error ? err.message : 'Failed to load loot catalog')
          setCatalog(null)
        }
      })
      .finally(() => {
        if (!cancelled) {
          setLoading(false)
        }
      })

    return () => {
      cancelled = true
    }
  }, [structure, version, supportsLoot])

  if (!supportsLoot) {
    return null
  }

  return (
    <section className="loot-requirements">
      <h3>Chest loot</h3>
      <p className="muted">
        Pick items from the catalog. One chest must contain all selected items. Leave empty for
        structure-only search.
      </p>

      {loading && <p className="muted">Loading loot table…</p>}
      {error && (
        <p className="error" role="alert">
          {error}
        </p>
      )}

      {catalog && (
        <>
          <p className="muted catalog-meta">
            {catalog.chestCount} chest(s) ·{' '}
            <a href={catalog.referenceUrl} target="_blank" rel="noreferrer">
              Vanilla loot table (MC Assets)
            </a>
          </p>
          <ChestLootPicker catalog={catalog} requirements={requirements} onChange={onChange} />
        </>
      )}
    </section>
  )
}
