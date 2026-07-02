import type {
  ConstraintResult,
  ItemRollUsage,
  LootPool,
  LootTable,
  PoolAllocation,
  PoolRollUsage,
} from './types'
import {
  maxAchievableInPool,
  maxObtainable,
  maxPerRoll,
  maxRolls,
  normalizeItemId,
  poolDisplayLabel,
  poolsByItem,
  rollLabel,
  tableContainsItem,
} from './fromCatalog'

interface SplitCandidate {
  allocations: PoolAllocation[]
  usage: PoolRollUsage[]
}

export function minRollsForItemAmount(amount: number, maxPerRoll: number): number {
  if (amount <= 0 || maxPerRoll <= 0) {
    return 0
  }
  return Math.ceil(amount / maxPerRoll)
}

export function formatMaxObtainableError(item: string, max: number): string {
  return `Maximum obtainable ${item.replace(/_/g, ' ')} is ${max}.`
}

export function formatPoolOverBudget(usage: PoolRollUsage): string {
  return `${usage.poolLabel} requires ${usage.rollsRequired} rolls but only ${usage.maxRolls} are possible.`
}

export function formatPoolLabel(usage: PoolRollUsage): string {
  return `${usage.poolLabel} (${usage.rollLabel} rolls)`
}

function tryAssignRolls(
  pool: LootPool,
  remaining: Map<string, number>,
  used: number,
  maxRollCount: number,
): boolean {
  if ([...remaining.values()].every((c) => c <= 0)) {
    return true
  }
  if (used >= maxRollCount) {
    return false
  }
  for (const entry of pool.entries) {
    const next = new Map(remaining)
    if (next.has(entry.item)) {
      next.set(entry.item, (next.get(entry.item) ?? 0) - entry.maxCount)
    }
    if (tryAssignRolls(pool, next, used + 1, maxRollCount)) {
      return true
    }
  }
  return false
}

export function canMeetWithRolls(
  pool: LootPool,
  needs: Map<string, number>,
  rolls: number,
): boolean {
  const remaining = new Map<string, number>()
  for (const [item, count] of needs) {
    if (count > 0) {
      remaining.set(item, count)
    }
  }
  if (remaining.size === 0) {
    return true
  }
  return tryAssignRolls(pool, remaining, 0, rolls)
}

export function minRollsForPool(pool: LootPool, needs: Map<string, number>): number {
  if ([...needs.values()].every((c) => c <= 0)) {
    return 0
  }

  let lowerBound = 0
  for (const [item, count] of needs) {
    if (count <= 0) {
      continue
    }
    const perRoll = maxPerRoll(pool, item)
    if (perRoll <= 0) {
      return Number.POSITIVE_INFINITY
    }
    lowerBound += minRollsForItemAmount(count, perRoll)
  }

  const cap = maxRolls(pool)
  for (let rolls = lowerBound; rolls <= cap; rolls++) {
    if (canMeetWithRolls(pool, needs, rolls)) {
      return rolls
    }
  }
  return Number.POSITIVE_INFINITY
}

export function buildPoolUsage(pool: LootPool, needs: Map<string, number>): PoolRollUsage {
  let rollsRequired = minRollsForPool(pool, needs)
  if (!Number.isFinite(rollsRequired)) {
    rollsRequired = maxRolls(pool) + 1
  }

  const itemRolls: ItemRollUsage[] = []
  for (const [item, amount] of needs) {
    if (amount <= 0) {
      continue
    }
    const perRoll = maxPerRoll(pool, item)
    itemRolls.push({
      item,
      amount,
      rollsRequired: minRollsForItemAmount(amount, perRoll),
      maxPerRoll: perRoll,
    })
  }

  return {
    poolName: pool.name,
    poolLabel: poolDisplayLabel(pool),
    rollLabel: rollLabel(pool),
    rollsRequired,
    maxRolls: maxRolls(pool),
    rollMin: pool.rollMin,
    itemRolls,
  }
}

function normalizeTotals(requests: Record<string, number>): Map<string, number> {
  const totals = new Map<string, number>()
  for (const [item, count] of Object.entries(requests)) {
    const key = normalizeItemId(item)
    totals.set(key, (totals.get(key) ?? 0) + count)
  }
  return totals
}

function copyNeeds(base: Map<string, Map<string, number>>): Map<string, Map<string, number>> {
  const copy = new Map<string, Map<string, number>>()
  for (const [poolName, needs] of base) {
    copy.set(poolName, new Map(needs))
  }
  return copy
}

function distributeItem(
  remaining: number,
  poolIndex: number,
  pools: LootPool[],
  splits: number[],
  item: string,
  consumer: (splits: number[]) => void,
): void {
  if (poolIndex >= pools.length) {
    if (remaining === 0) {
      consumer(splits)
    }
    return
  }
  const pool = pools[poolIndex]
  const maxInPool = maxAchievableInPool(pool, item)
  const maxHere = Math.min(remaining, maxInPool)
  for (let amount = 0; amount <= maxHere; amount++) {
    splits[poolIndex] = amount
    distributeItem(remaining - amount, poolIndex + 1, pools, splits, item, consumer)
  }
}

function splitSharedItems(
  sharedItems: string[],
  index: number,
  totals: Map<string, number>,
  poolsByItemMap: Map<string, Set<string>>,
  pools: LootPool[],
  baseNeeds: Map<string, Map<string, number>>,
  out: SplitCandidate[],
): void {
  if (index >= sharedItems.length) {
    const allocations: PoolAllocation[] = []
    const usage: PoolRollUsage[] = []
    for (const pool of pools) {
      const needs = baseNeeds.get(pool.name) ?? new Map()
      const amounts: Record<string, number> = {}
      for (const [item, count] of needs) {
        amounts[item] = count
      }
      allocations.push({ poolName: pool.name, amounts })
      usage.push(buildPoolUsage(pool, needs))
    }
    out.push({ allocations, usage })
    return
  }

  const item = sharedItems[index]
  const total = totals.get(item) ?? 0
  const containingPools = pools.filter((pool) => poolsByItemMap.get(item)?.has(pool.name))

  distributeItem(total, 0, containingPools, new Array(containingPools.length).fill(0), item, (splits) => {
    const needs = copyNeeds(baseNeeds)
    for (let i = 0; i < containingPools.length; i++) {
      if (splits[i] > 0) {
        needs.get(containingPools[i].name)?.set(item, splits[i])
      }
    }
    splitSharedItems(sharedItems, index + 1, totals, poolsByItemMap, pools, needs, out)
  })
}

export function validateConstraints(
  table: LootTable,
  requests: Record<string, number>,
): ConstraintResult {
  if (Object.keys(requests).length === 0) {
    return { feasible: true, errors: [], poolUsage: [], allocations: [] }
  }

  const totals = normalizeTotals(requests)
  const errors: string[] = []

  for (const [item, count] of totals) {
    if (!tableContainsItem(table, item)) {
      errors.push(`Item not in loot table: ${item}`)
      continue
    }
    const max = maxObtainable(table, item)
    if (count > max) {
      errors.push(formatMaxObtainableError(item, max))
    }
  }

  if (errors.length > 0) {
    return { feasible: false, errors, poolUsage: [], allocations: [] }
  }

  const poolsByItemMap = poolsByItem(table)
  const sharedItems: string[] = []
  for (const [item] of totals) {
    const containing = poolsByItemMap.get(item)
    if (containing && containing.size > 1) {
      sharedItems.push(item)
    }
  }

  const baseNeeds = new Map<string, Map<string, number>>()
  for (const pool of table.pools) {
    baseNeeds.set(pool.name, new Map())
  }
  for (const [item, count] of totals) {
    const containing = poolsByItemMap.get(item)
    if (containing?.size === 1) {
      baseNeeds.get([...containing][0])?.set(item, count)
    }
  }

  const candidates: SplitCandidate[] = []
  splitSharedItems(sharedItems, 0, totals, poolsByItemMap, table.pools, baseNeeds, candidates)

  let best: SplitCandidate | null = null
  for (const candidate of candidates) {
    const over = candidate.usage.some((u) => u.rollsRequired > u.maxRolls)
    if (!over && (!best || totalRolls(candidate.usage) < totalRolls(best.usage))) {
      best = candidate
    }
  }

  if (best) {
    return {
      feasible: true,
      errors: [],
      poolUsage: best.usage,
      allocations: best.allocations,
    }
  }

  const failErrors: string[] = []
  for (const pool of table.pools) {
    const needs = baseNeeds.get(pool.name) ?? new Map()
    const usage = buildPoolUsage(pool, needs)
    if (usage.rollsRequired > usage.maxRolls) {
      failErrors.push(formatPoolOverBudget(usage))
    }
  }
  if (failErrors.length === 0 && sharedItems.length > 0) {
    failErrors.push(
      `Requirements cannot be satisfied across ${table.pools.length} loot pools for shared items: ${sharedItems.join(', ')}`,
    )
  }
  if (failErrors.length === 0) {
    failErrors.push('Loot requirements exceed per-pool roll limits for this chest table.')
  }

  const overUsage = table.pools.map((pool) => buildPoolUsage(pool, baseNeeds.get(pool.name) ?? new Map()))
  return { feasible: false, errors: failErrors, poolUsage: overUsage, allocations: [] }
}

function totalRolls(usage: PoolRollUsage[]): number {
  return usage.reduce((sum, pool) => sum + pool.rollsRequired, 0)
}

/**
 * Validate when each requirement is pinned to a specific pool.
 * Items in multiple pools are independent — no cross-pool splitting or stacking.
 */
export function validatePoolPinnedConstraints(
  table: LootTable,
  poolNeeds: Map<string, Map<string, number>>,
): ConstraintResult {
  const errors: string[] = []
  const allocations: PoolAllocation[] = []
  const usage: PoolRollUsage[] = []

  for (const pool of table.pools) {
    const needs = poolNeeds.get(pool.name) ?? new Map<string, number>()
    for (const [item, count] of needs) {
      if (count <= 0) {
        continue
      }
      if (!tableContainsItem(table, item)) {
        errors.push(`Item not in loot table: ${item}`)
        continue
      }
      const maxInPool = maxAchievableInPool(pool, item)
      if (count > maxInPool) {
        errors.push(
          `Maximum obtainable ${item.replace(/_/g, ' ')} in ${poolDisplayLabel(pool)} is ${maxInPool}.`,
        )
      }
    }
  }

  if (errors.length > 0) {
    return { feasible: false, errors, poolUsage: [], allocations: [] }
  }

  for (const pool of table.pools) {
    const needs = poolNeeds.get(pool.name) ?? new Map<string, number>()
    const amounts: Record<string, number> = {}
    for (const [item, count] of needs) {
      if (count > 0) {
        amounts[item] = count
      }
    }
    const poolUsage = buildPoolUsage(pool, needs)
    if (poolUsage.rollsRequired > poolUsage.maxRolls) {
      errors.push(formatPoolOverBudget(poolUsage))
    }
    allocations.push({ poolName: pool.name, amounts })
    usage.push(poolUsage)
  }

  if (errors.length > 0) {
    return { feasible: false, errors, poolUsage: usage, allocations: [] }
  }

  return { feasible: true, errors: [], poolUsage: usage, allocations }
}

export function canSetItemTotalInPool(
  table: LootTable,
  poolNeeds: Map<string, Map<string, number>>,
  poolName: string,
  itemId: string,
  nextCountInPool: number,
): boolean {
  const pool = poolByName(table, poolName)
  if (!pool) {
    return false
  }
  const id = normalizeItemId(itemId)
  if (nextCountInPool <= 0) {
    return true
  }
  if (nextCountInPool > maxAchievableInPool(pool, id)) {
    return false
  }

  const needs = new Map(poolNeeds.get(poolName) ?? new Map())
  needs.set(id, nextCountInPool)
  const rolls = minRollsForPool(pool, needs)
  return Number.isFinite(rolls) && rolls <= maxRolls(pool)
}

export function poolByName(table: LootTable, poolName: string): LootPool | undefined {
  return table.pools.find((pool) => pool.name === poolName)
}

export function poolsContainingItem(table: LootTable, itemId: string): LootPool[] {
  const id = normalizeItemId(itemId)
  return table.pools.filter((pool) => pool.entries.some((entry) => entry.item === id))
}

/** Needs map for items that exist only in this pool (ignores other pools entirely). */
export function buildExclusivePoolNeeds(
  table: LootTable,
  totals: Record<string, number>,
  pool: LootPool,
): Map<string, number> {
  const byItem = poolsByItem(table)
  const needs = new Map<string, number>()
  for (const [item, count] of Object.entries(totals)) {
    if (count <= 0) {
      continue
    }
    const pools = byItem.get(item)
    if (pools?.size === 1 && pools.has(pool.name)) {
      needs.set(item, count)
    }
  }
  return needs
}

function allPoolsWithinBudget(table: LootTable, needsByPool: Map<string, Map<string, number>>): boolean {
  for (const pool of table.pools) {
    const needs = needsByPool.get(pool.name) ?? new Map()
    const rolls = minRollsForPool(pool, needs)
    if (!Number.isFinite(rolls) || rolls > maxRolls(pool)) {
      return false
    }
  }
  return true
}

/** Try to satisfy shared-item totals while prioritizing {@code preferredPoolName} for those items. */
function canSatisfyWithPreferredPool(
  table: LootTable,
  totals: Record<string, number>,
  preferredPoolName: string,
): boolean {
  const byItem = poolsByItem(table)
  const needsByPool = new Map<string, Map<string, number>>()
  for (const pool of table.pools) {
    needsByPool.set(pool.name, new Map())
  }

  const sharedItems: string[] = []
  for (const [item, count] of Object.entries(totals)) {
    if (count <= 0) {
      continue
    }
    const pools = byItem.get(item)
    if (!pools || pools.size === 0) {
      continue
    }
    if (pools.size === 1) {
      needsByPool.get([...pools][0])!.set(item, count)
    } else {
      sharedItems.push(item)
    }
  }

  const preferredPool = poolByName(table, preferredPoolName)
  if (!preferredPool) {
    return false
  }

  function assignShared(index: number, needsByPool: Map<string, Map<string, number>>): boolean {
    if (index >= sharedItems.length) {
      return allPoolsWithinBudget(table, needsByPool)
    }
    const item = sharedItems[index]
    const total = totals[item] ?? 0
    const pools = poolsContainingItem(table, item)
    const preferFirst: LootPool[] = pools.some((p) => p.name === preferredPoolName)
      ? [preferredPool as LootPool, ...pools.filter((p) => p.name !== preferredPoolName)]
      : pools

    function distribute(
      poolIndex: number,
      remaining: number,
      splits: number[],
      working: Map<string, Map<string, number>>,
    ): boolean {
      if (poolIndex >= preferFirst.length) {
        if (remaining !== 0) {
          return false
        }
        for (let i = 0; i < preferFirst.length; i++) {
          const p = preferFirst[i]
          if (p && splits[i] > 0) {
            working.get(p.name)!.set(item, splits[i])
          }
        }
        const ok = assignShared(index + 1, working)
        if (!ok) {
          for (const pool of preferFirst) {
            working.get(pool.name)!.delete(item)
          }
        }
        return ok
      }
      const pool = preferFirst[poolIndex]
      if (!pool) {
        return false
      }
      const maxHere = Math.min(remaining, maxAchievableInPool(pool, item))
      for (let amount = maxHere; amount >= 0; amount--) {
        splits[poolIndex] = amount
        if (distribute(poolIndex + 1, remaining - amount, splits, working)) {
          return true
        }
      }
      return false
    }

    return distribute(0, total, new Array(preferFirst.length).fill(0), needsByPool)
  }

  return assignShared(0, needsByPool)
}

/**
 * Can the user set this item to {@code nextTotal}? Pool-aware: a full pool does not block
 * items that only belong to another pool.
 */
export function canSetItemTotal(
  table: LootTable,
  currentTotals: Record<string, number>,
  itemId: string,
  nextTotal: number,
  preferredPoolName?: string,
): boolean {
  const id = normalizeItemId(itemId)
  if (nextTotal <= 0) {
    return true
  }
  if (nextTotal > maxObtainable(table, id)) {
    return false
  }

  const simulated = { ...currentTotals, [id]: nextTotal }
  if (validateConstraints(table, simulated).feasible) {
    return true
  }

  const containing = poolsByItem(table).get(id) ?? new Set()

  if (containing.size === 1) {
    const pool = poolByName(table, [...containing][0])!
    if (nextTotal > maxAchievableInPool(pool, id)) {
      return false
    }
    const needs = buildExclusivePoolNeeds(table, simulated, pool)
    const rolls = minRollsForPool(pool, needs)
    return Number.isFinite(rolls) && rolls <= maxRolls(pool)
  }

  if (preferredPoolName) {
    return canSatisfyWithPreferredPool(table, simulated, preferredPoolName)
  }

  return false
}

export function canAddItemTotal(
  table: LootTable,
  currentTotals: Record<string, number>,
  itemId: string,
): boolean {
  const id = normalizeItemId(itemId)
  const current = currentTotals[id] ?? 0
  return canSetItemTotal(table, currentTotals, id, current + 1)
}

/** Catalog tile: can add one more of this item when sourcing from a specific pool section. */
export function canAddItemInPool(
  table: LootTable,
  poolNeeds: Map<string, Map<string, number>>,
  itemId: string,
  poolName: string,
): boolean {
  const id = normalizeItemId(itemId)
  const pool = poolByName(table, poolName)
  if (!pool || maxPerRoll(pool, id) === 0) {
    return false
  }
  const current = poolNeeds.get(poolName)?.get(id) ?? 0
  return canSetItemTotalInPool(table, poolNeeds, poolName, id, current + 1)
}

export function canIncreaseItemTotal(
  table: LootTable,
  currentTotals: Record<string, number>,
  itemId: string,
): boolean {
  const id = normalizeItemId(itemId)
  const current = currentTotals[id] ?? 0
  return canSetItemTotal(table, currentTotals, id, current + 1)
}
