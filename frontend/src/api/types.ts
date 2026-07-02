export interface PlatformInfo {
  scope: string
  defaultVersion: string
  maxSupportedMinor: number
  targetVersion: string
  capabilities: string[]
  structures: {
    overworld: string[]
    nether: string[]
    end: string[]
  }
  lootSearchStructures: string[]
  lootPreviewStructures: string[]
}

export interface HealthResponse {
  status: string
  scope: string
  defaultVersion: string
  infrastructure?: {
    jobStore: string
    redis: string
    mongo: string
    workerThreads: number
  }
}

export interface LootItemRequirement {
  item: string
  minCount: number
  /** Loot pool id when the user picks from a specific pool section (e.g. desert_pyramid_pool_2). */
  pool?: string
}

export interface StructureNearSpawnClause {
  type: 'structure_near_spawn'
  structure: string
  maxDistanceBlocks: number
}

export interface StructureLootNearSpawnClause {
  type: 'structure_loot_near_spawn'
  structure: string
  maxDistanceBlocks: number
  items: LootItemRequirement[]
}

export type ConstraintClause = StructureNearSpawnClause | StructureLootNearSpawnClause

export interface SeedQueryRequest {
  version: string
  constraints: {
    operator: 'AND'
    clauses: ConstraintClause[]
  }
  search: {
    maxResults: number
    maxSeedsToCheck: number
    requireBiomeAndTerrain: boolean
  }
}

export type JobStatus = 'pending' | 'running' | 'completed' | 'failed'

export interface MatchedLootChest {
  lootType: string
  chestIndex: number
  position: { x: number; y: number; z: number }
  items: LootItemStack[]
}

export interface StructureMatch {
  type: string
  chunkX: number
  chunkZ: number
  x: number
  z: number
  distanceFromSpawn: number
  matchedChest?: MatchedLootChest
}

export interface SeedMatchResult {
  seed: string
  structures: StructureMatch[]
}

export interface SearchJobResponse {
  jobId: string
  status: JobStatus
  requestedVersion: string
  simulatedVersion: string
  versionWarning?: string
  progress: {
    seedsExamined: number
  }
  results: SeedMatchResult[]
  error?: string
}

export interface SubmitJobResponse {
  jobId: string
  status: JobStatus
  pollUrl: string
  requestedVersion: string
  simulatedVersion: string
}

export interface LootItemStack {
  item: string
  count: number
}

export interface LootCatalogEntry {
  item: string
  weight: number
  minCount: number
  maxCount: number
  rollChancePercent?: number
  chancePerChestInPool?: number
  maxPerChestInPool?: number
}

export interface LootPoolCatalog {
  name: string
  lootTableId: string
  poolTotalWeight?: number
  rolls: { type: string; min?: number; max?: number; value?: number }
  entries: LootCatalogEntry[]
}

export interface LootItemSummary {
  item: string
  maxPerChest: number
  maxCountPerStack: number
  chancePerChestPercent: number
  rollChancePercent: number
  pools: string[]
}

export interface StructureLootCatalog {
  structure: string
  version: string
  lootTableIds: string[]
  referenceUrl: string
  chestCount: number
  pools: LootPoolCatalog[]
  items?: LootItemSummary[]
}

export interface ItemRollUsage {
  item: string
  amount: number
  rollsRequired: number
  maxPerRoll: number
}

export interface PoolUsage {
  name: string
  poolLabel: string
  rollLabel: string
  minRollsNeeded: number
  maxRolls: number
  rollMin?: number
  itemRolls?: ItemRollUsage[]
}

export interface ChestPreviewSlot {
  item?: string
  count?: number
}

export interface ChestPreviewResponse {
  slots: ChestPreviewSlot[]
  disclaimer: string
}

export interface LootValidationResult {
  feasible: boolean
  warnings: string[]
  errors: string[]
  catalog: StructureLootCatalog
  poolUsage?: PoolUsage[]
  chestPreview?: ChestPreviewResponse
  versionWarning?: string
}

export interface LootChestPreview {
  lootType: string
  chestType?: string
  position: { x: number; y: number; z: number }
  items: LootItemStack[]
}

export interface LootPreviewResult {
  seed: string
  structure: string
  chunkX: number
  chunkZ: number
  chests: LootChestPreview[]
  versionWarning?: string
}

export interface LootPreviewParams {
  seed: string
  structure: string
  chunkX: number
  chunkZ: number
  version?: string
}

export interface LootValidateRequest {
  version: string
  structure: string
  items: LootItemRequirement[]
}
