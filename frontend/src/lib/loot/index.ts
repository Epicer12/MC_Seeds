/** Generic loot constraint engine — all logic derived from parsed loot tables. */

export type { LootTable, LootPool, LootEntry, ItemRollUsage, PoolRollUsage, ConstraintResult, PreviewStack, ChestPreview } from './types'
export {
  lootTableFromCatalog,
  maxObtainable,
  maxAchievableInPool,
  maxPerRoll,
  normalizeItemId,
} from './fromCatalog'
export {
  validateConstraints,
  validatePoolPinnedConstraints,
  minRollsForItemAmount,
  minRollsForPool,
  canSetItemTotal,
  canSetItemTotalInPool,
  canAddItemTotal,
  canAddItemInPool,
  canIncreaseItemTotal,
  formatPoolLabel,
  formatMaxObtainableError,
  buildExclusivePoolNeeds,
  poolByName,
} from './constraintEngine'
export { generateChestPreview, splitIntoStacks, CHEST_SIZE, PREVIEW_DISCLAIMER } from './chestPreviewGenerator'
export {
  evaluateLootRequest,
  requirementsToTotals,
  requirementsToPoolNeeds,
  requirementsUsePoolPins,
  type LootRequestEvaluation,
} from './evaluateLootRequest'
