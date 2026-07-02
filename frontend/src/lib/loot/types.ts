export interface LootEntry {
  item: string
  weight: number
  minCount: number
  maxCount: number
}

export interface LootPool {
  name: string
  index: number
  rollMin: number | null
  rollMax: number | null
  rollFixed: number | null
  totalWeight: number
  entries: LootEntry[]
}

export interface LootTable {
  id: string
  pools: LootPool[]
}

export interface ItemRollUsage {
  item: string
  amount: number
  rollsRequired: number
  maxPerRoll: number
}

export interface PoolRollUsage {
  poolName: string
  poolLabel: string
  rollLabel: string
  rollsRequired: number
  maxRolls: number
  rollMin: number | null
  itemRolls: ItemRollUsage[]
}

export interface PoolAllocation {
  poolName: string
  amounts: Record<string, number>
}

export interface ConstraintResult {
  feasible: boolean
  errors: string[]
  poolUsage: PoolRollUsage[]
  allocations: PoolAllocation[]
}

export interface PreviewStack {
  item: string
  count: number
}

export interface ChestPreview {
  slots: (PreviewStack | null)[]
  disclaimer: string
}
