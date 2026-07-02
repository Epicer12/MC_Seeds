import type { StructureLootCatalog } from '../../api/types'
import type { LootEntry, LootPool, LootTable } from './types'

export function lootTableFromCatalog(catalog: StructureLootCatalog): LootTable {
  const tableId = catalog.lootTableIds[0] ?? catalog.structure
  const pools: LootPool[] = catalog.pools.map((pool, index) => {
    let rollMin: number | null = null
    let rollMax: number | null = null
    let rollFixed: number | null = null
    if (pool.rolls.type === 'constant' && pool.rolls.value != null) {
      rollFixed = pool.rolls.value
    } else if (pool.rolls.type === 'uniform') {
      rollMin = pool.rolls.min ?? null
      rollMax = pool.rolls.max ?? null
    }

    const entries: LootEntry[] = pool.entries.map((entry) => ({
      item: entry.item,
      weight: entry.weight,
      minCount: entry.minCount,
      maxCount: entry.maxCount,
    }))

    return {
      name: pool.name,
      index,
      rollMin,
      rollMax,
      rollFixed,
      totalWeight: pool.poolTotalWeight ?? entries.reduce((s, e) => s + e.weight, 0),
      entries,
    }
  })

  return { id: tableId, pools }
}

export function maxRolls(pool: LootPool): number {
  if (pool.rollFixed != null) {
    return pool.rollFixed
  }
  return pool.rollMax ?? 0
}

export function rollLabel(pool: LootPool): string {
  if (pool.rollFixed != null) {
    return String(pool.rollFixed)
  }
  if (pool.rollMin != null && pool.rollMax != null) {
    return `${pool.rollMin}–${pool.rollMax}`
  }
  return '?'
}

export function poolDisplayLabel(pool: LootPool): string {
  return `Pool ${pool.index + 1}`
}

export function maxPerRoll(pool: LootPool, itemId: string): number {
  let best = 0
  for (const entry of pool.entries) {
    if (entry.item === itemId) {
      best = Math.max(best, entry.maxCount)
    }
  }
  return best
}

export function maxAchievableInPool(pool: LootPool, itemId: string): number {
  const perRoll = maxPerRoll(pool, itemId)
  return perRoll <= 0 ? 0 : maxRolls(pool) * perRoll
}

export function maxObtainable(table: LootTable, itemId: string): number {
  let total = 0
  for (const pool of table.pools) {
    total += maxAchievableInPool(pool, itemId)
  }
  return total
}

export function poolsByItem(table: LootTable): Map<string, Set<string>> {
  const map = new Map<string, Set<string>>()
  for (const pool of table.pools) {
    for (const entry of pool.entries) {
      const set = map.get(entry.item) ?? new Set<string>()
      set.add(pool.name)
      map.set(entry.item, set)
    }
  }
  return map
}

export function tableContainsItem(table: LootTable, itemId: string): boolean {
  return poolsByItem(table).has(itemId)
}

export function normalizeItemId(itemId: string): string {
  return itemId.includes(':') ? itemId.split(':')[1] : itemId
}
