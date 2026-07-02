import type { ChestPreview, ConstraintResult, LootTable, PreviewStack } from './types'
import { maxPerRoll } from './fromCatalog'

export const CHEST_SIZE = 27

export const PREVIEW_DISCLAIMER =
  'This is one valid visualization of the requested loot. Actual slot positions may differ because Minecraft shuffles generated loot into chest slots.'

/** Greedy largest-first stacks: 18 with max 8 → 8, 8, 2 */
export function splitIntoStacks(item: string, total: number, maxPerStack: number): PreviewStack[] {
  const stacks: PreviewStack[] = []
  if (total <= 0 || maxPerStack <= 0) {
    return stacks
  }
  let remaining = total
  while (remaining > 0) {
    const size = Math.min(remaining, maxPerStack)
    stacks.push({ item, count: size })
    remaining -= size
  }
  return stacks
}

function hashTotals(totals: Record<string, number>): number {
  let hash = 0
  const keys = Object.keys(totals).sort()
  for (const key of keys) {
    hash = (hash * 31 + key.charCodeAt(0)) | 0
    hash = (hash * 31 + (totals[key] ?? 0)) | 0
  }
  return hash
}

function findPoolForItem(table: LootTable, poolName: string) {
  return table.pools.find((pool) => pool.name === poolName)
}

export function generateChestPreview(
  table: LootTable,
  result: ConstraintResult,
  totals: Record<string, number> = {},
): ChestPreview {
  if (!result.feasible || result.allocations.length === 0) {
    return { slots: Array(CHEST_SIZE).fill(null), disclaimer: PREVIEW_DISCLAIMER }
  }

  const stacks: PreviewStack[] = []
  for (const allocation of result.allocations) {
    const pool = findPoolForItem(table, allocation.poolName)
    if (!pool) {
      continue
    }
    for (const [item, amount] of Object.entries(allocation.amounts)) {
      if (amount > 0) {
        stacks.push(...splitIntoStacks(item, amount, maxPerRoll(pool, item)))
      }
    }
  }

  const slots = placeInChest(stacks, hashTotals(totals))
  return { slots, disclaimer: PREVIEW_DISCLAIMER }
}

function placeInChest(stacks: PreviewStack[], seed: number): (PreviewStack | null)[] {
  const slots: (PreviewStack | null)[] = Array(CHEST_SIZE).fill(null)
  if (stacks.length === 0) {
    return slots
  }

  const indices = Array.from({ length: CHEST_SIZE }, (_, i) => i)
  let state = seed || 1
  for (let i = indices.length - 1; i > 0; i--) {
    state = (state * 1103515245 + 12345) | 0
    const j = Math.abs(state) % (i + 1)
    ;[indices[i], indices[j]] = [indices[j], indices[i]]
  }

  const placeCount = Math.min(stacks.length, CHEST_SIZE)
  for (let i = 0; i < placeCount; i++) {
    slots[indices[i]] = stacks[i]
  }
  return slots
}
