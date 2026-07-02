import type { LootItemRequirement, StructureLootCatalog } from '../../api/types'
import type { ChestPreview, ConstraintResult, LootTable } from './types'
import { generateChestPreview } from './chestPreviewGenerator'
import { validateConstraints, validatePoolPinnedConstraints } from './constraintEngine'
import { lootTableFromCatalog, normalizeItemId } from './fromCatalog'

export interface LootRequestEvaluation {
  table: LootTable
  constraint: ConstraintResult
  preview: ChestPreview
  totals: Record<string, number>
  poolNeeds: Map<string, Map<string, number>>
  poolPinned: boolean
}

export function requirementsToTotals(requirements: LootItemRequirement[]): Record<string, number> {
  const totals: Record<string, number> = {}
  for (const req of requirements) {
    const key = normalizeItemId(req.item)
    totals[key] = (totals[key] ?? 0) + req.minCount
  }
  return totals
}

export function requirementsToPoolNeeds(
  requirements: LootItemRequirement[],
): Map<string, Map<string, number>> {
  const poolNeeds = new Map<string, Map<string, number>>()
  for (const req of requirements) {
    if (!req.pool) {
      continue
    }
    const item = normalizeItemId(req.item)
    const needs = poolNeeds.get(req.pool) ?? new Map<string, number>()
    needs.set(item, (needs.get(item) ?? 0) + req.minCount)
    poolNeeds.set(req.pool, needs)
  }
  return poolNeeds
}

export function requirementsUsePoolPins(requirements: LootItemRequirement[]): boolean {
  return requirements.some((req) => Boolean(req.pool))
}

export function evaluateLootRequest(
  catalog: StructureLootCatalog,
  requirements: LootItemRequirement[],
): LootRequestEvaluation {
  const table = lootTableFromCatalog(catalog)
  const totals = requirementsToTotals(requirements)
  const poolNeeds = requirementsToPoolNeeds(requirements)
  const poolPinned = requirementsUsePoolPins(requirements)
  const constraint = poolPinned
    ? validatePoolPinnedConstraints(table, poolNeeds)
    : validateConstraints(table, totals)
  const preview = generateChestPreview(table, constraint, totals)
  return { table, constraint, preview, totals, poolNeeds, poolPinned }
}
