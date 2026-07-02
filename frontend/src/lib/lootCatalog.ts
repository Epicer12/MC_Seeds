import type { LootItemRequirement, LootItemSummary, LootCatalogEntry, LootPoolCatalog, StructureLootCatalog } from '../api/types'

export function formatChestChance(percent: number): string {
  if (percent <= 0) {
    return '—'
  }
  if (percent < 0.01) {
    return '<0.01%'
  }
  if (percent < 1) {
    return `~${percent.toFixed(2)}%`
  }
  return `~${percent.toFixed(1)}%`
}

/** Per-roll % is exact from weight ratio (no ~ prefix). */
export function formatRollChance(percent: number): string {
  if (percent <= 0) {
    return '—'
  }
  if (percent < 0.01) {
    return '<0.01%'
  }
  if (percent < 1) {
    return `${percent.toFixed(2)}%`
  }
  return `${percent.toFixed(1)}%`
}

/**
 * Per-chest chance for an item across the whole structure.
 * Single pool: that pool's per-chest %. Multiple pools: sum of each pool's per-chest % (capped at 100).
 */
export function combinedChancePerChestPercent(
  catalog: StructureLootCatalog,
  itemId: string,
): number {
  const normalized = normalizeItemId(itemId)
  let sum = 0
  for (const pool of catalog.pools) {
    const entry = pool.entries.find((e) => e.item === normalized)
    if (entry) {
      sum += entry.chancePerChestInPool ?? 0
    }
  }
  return Math.min(100, sum)
}

export function poolCountForItem(catalog: StructureLootCatalog, itemId: string): number {
  const normalized = normalizeItemId(itemId)
  let count = 0
  for (const pool of catalog.pools) {
    if (pool.entries.some((e) => e.item === normalized)) {
      count++
    }
  }
  return count
}

export function entryToPoolSummary(pool: LootPoolCatalog, entry: LootCatalogEntry): LootItemSummary {
  return {
    item: entry.item,
    maxPerChest: entry.maxPerChestInPool ?? entry.maxCount,
    maxCountPerStack: entry.maxCount,
    chancePerChestPercent: entry.chancePerChestInPool ?? 0,
    rollChancePercent: entry.rollChancePercent ?? 0,
    pools: [pool.name],
  }
}

export function catalogItemSummaries(catalog: StructureLootCatalog): LootItemSummary[] {
  if (catalog.items?.length) {
    return [...catalog.items].sort((a, b) => a.item.localeCompare(b.item))
  }
  const byItem = new Map<string, LootItemSummary>()
  for (const pool of catalog.pools) {
    for (const entry of pool.entries) {
      const summary = entryToPoolSummary(pool, entry)
      const existing = byItem.get(entry.item)
      if (!existing) {
        byItem.set(entry.item, summary)
      } else {
        const combined =
          100 * (1 - (1 - existing.chancePerChestPercent / 100) * (1 - summary.chancePerChestPercent / 100))
        byItem.set(entry.item, {
          ...existing,
          maxPerChest: Math.max(existing.maxPerChest, summary.maxPerChest),
          maxCountPerStack: Math.max(existing.maxCountPerStack, summary.maxCountPerStack),
          chancePerChestPercent: combined,
          rollChancePercent: Math.max(existing.rollChancePercent, summary.rollChancePercent),
          pools: [...new Set([...existing.pools, pool.name])],
        })
      }
    }
  }
  return [...byItem.values()].sort((a, b) => a.item.localeCompare(b.item))
}

export function summaryForItem(
  catalog: StructureLootCatalog,
  itemId: string,
): LootItemSummary | undefined {
  const normalized = itemId.includes(':') ? itemId.split(':')[1] : itemId
  return catalogItemSummaries(catalog).find((s) => s.item === normalized)
}

export function summaryForPoolItem(
  catalog: StructureLootCatalog,
  poolName: string,
  itemId: string,
): LootItemSummary | undefined {
  const normalized = itemId.includes(':') ? itemId.split(':')[1] : itemId
  const pool = catalog.pools.find((p) => p.name === poolName)
  if (!pool) {
    return undefined
  }
  const entry = pool.entries.find((e) => e.item === normalized)
  return entry ? entryToPoolSummary(pool, entry) : undefined
}

export function maxCountForItem(catalog: StructureLootCatalog, itemId: string): number {
  return summaryForItem(catalog, itemId)?.maxPerChest ?? 64
}

function normalizeItemId(itemId: string): string {
  return itemId.includes(':') ? itemId.split(':')[1] : itemId
}

export function requirementCount(requirements: LootItemRequirement[], itemId: string): number {
  const normalized = normalizeItemId(itemId)
  return requirements
    .filter((r) => normalizeItemId(r.item) === normalized)
    .reduce((sum, r) => sum + r.minCount, 0)
}

export function requirementCountForPool(
  requirements: LootItemRequirement[],
  itemId: string,
  poolKey: string,
): number {
  const normalized = normalizeItemId(itemId)
  return requirements
    .filter((r) => r.pool === poolKey && normalizeItemId(r.item) === normalized)
    .reduce((sum, r) => sum + r.minCount, 0)
}

export function itemsByPool(catalog: StructureLootCatalog): Map<string, LootItemSummary[]> {
  const byPool = new Map<string, LootItemSummary[]>()

  for (const pool of catalog.pools) {
    const poolItems = pool.entries.map((entry) => entryToPoolSummary(pool, entry))
    poolItems.sort((a, b) => a.item.localeCompare(b.item))
    byPool.set(pool.name, poolItems)
  }
  return byPool
}

export function formatPoolDisplayName(poolName: string): string {
  const match = poolName.match(/^(.+)_pool_(\d+)$/)
  if (!match) {
    return poolName
  }
  const base = match[1].replace(/_/g, ' ')
  return `${base} — pool ${match[2]}`
}
