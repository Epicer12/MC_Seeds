import type { LootItemRequirement, LootItemSummary, StructureLootCatalog } from '../api/types'
import { formatItemLabel } from '../lib/itemIcons'
import {
  combinedChancePerChestPercent,
  formatChestChance,
  formatRollChance,
  poolCountForItem,
  requirementCountForPool,
} from '../lib/lootCatalog'
import {
  canAddItemInPool,
  maxAchievableInPool,
  maxPerRoll,
  poolByName,
  type LootTable,
} from '../lib/loot'
import { ItemIcon } from './ItemIcon'

interface ItemCatalogGridProps {
  catalog: StructureLootCatalog
  table: LootTable
  poolNeeds: Map<string, Map<string, number>>
  items: LootItemSummary[]
  requirements: LootItemRequirement[]
  /** Internal pool name (e.g. desert_pyramid_pool_2) */
  poolKey: string
  poolName?: string
  onPick: (itemId: string) => void
}

export function ItemCatalogGrid({
  catalog,
  table,
  poolNeeds,
  items,
  requirements,
  poolKey,
  poolName,
  onPick,
}: ItemCatalogGridProps) {
  const pool = poolByName(table, poolKey)

  return (
    <div className="item-catalog-grid">
      {poolName && <h5 className="catalog-pool-title">{poolName}</h5>}
      <div className="catalog-tiles" role="list">
        {items.map((summary) => {
          const selected = requirementCountForPool(requirements, summary.item, poolKey)
          const maxInPool = pool ? maxAchievableInPool(pool, summary.item) : 0
          const perRollMax = pool ? maxPerRoll(pool, summary.item) : summary.maxCountPerStack
          const canAdd = canAddItemInPool(table, poolNeeds, summary.item, poolKey)
          const disabled = !canAdd
          const chestCombined = combinedChancePerChestPercent(catalog, summary.item)
          const inMultiplePools = poolCountForItem(catalog, summary.item) > 1
          const tooltip = [
            `${formatRollChance(summary.rollChancePercent)} per roll (this pool only)`,
            inMultiplePools
              ? `${formatChestChance(chestCombined)} per chest (sum across ${poolCountForItem(catalog, summary.item)} pools)`
              : `${formatChestChance(chestCombined)} per chest (this pool)`,
            `Up to ${maxInPool} from this pool`,
            `Up to ${perRollMax} per roll`,
            !canAdd ? 'Pool roll limit reached for this item' : '',
          ]
            .filter(Boolean)
            .join(' · ')

          return (
            <button
              key={`${poolKey}-${summary.item}`}
              type="button"
              role="listitem"
              className={`catalog-tile${selected > 0 ? ' catalog-tile--selected' : ''}${disabled ? ' catalog-tile--capped' : ''}`}
              title={tooltip}
              disabled={disabled}
              onClick={() => onPick(summary.item)}
            >
              <ItemIcon item={summary.item} size={40} />
              <span className="catalog-tile-name">{formatItemLabel(summary.item)}</span>
              <span className="catalog-tile-chances">
                <span className="catalog-tile-chance catalog-tile-chance--roll">
                  {formatRollChance(summary.rollChancePercent)} roll
                </span>
                <span className="catalog-tile-chance catalog-tile-chance--chest">
                  {formatChestChance(chestCombined)} chest
                </span>
              </span>
              {selected > 0 && <span className="catalog-tile-badge">{selected}</span>}
            </button>
          )
        })}
      </div>
    </div>
  )
}
