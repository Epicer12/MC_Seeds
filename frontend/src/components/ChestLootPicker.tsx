import { useMemo } from 'react'
import type { LootItemRequirement, StructureLootCatalog } from '../api/types'
import { UI } from '../lib/assets'
import { chestFrameCssVars } from '../lib/chestLayout'
import { formatItemLabel } from '../lib/itemIcons'
import {
  formatPoolDisplayName,
  itemsByPool,
  summaryForPoolItem,
} from '../lib/lootCatalog'
import {
  canAddItemInPool,
  canSetItemTotalInPool,
  evaluateLootRequest,
  formatPoolLabel,
  maxAchievableInPool,
  poolByName,
} from '../lib/loot'
import { ItemCatalogGrid } from './ItemCatalogGrid'
import { ItemIcon } from './ItemIcon'

const CHEST_SLOTS = 27

interface ChestLootPickerProps {
  catalog: StructureLootCatalog
  requirements: LootItemRequirement[]
  onChange: (requirements: LootItemRequirement[]) => void
}

export function ChestLootPicker({ catalog, requirements, onChange }: ChestLootPickerProps) {
  const evaluation = useMemo(
    () => evaluateLootRequest(catalog, requirements),
    [catalog, requirements],
  )
  const poolCatalog = useMemo(() => itemsByPool(catalog), [catalog])

  function upsertItem(itemId: string, poolKey: string) {
    if (!canAddItemInPool(evaluation.table, evaluation.poolNeeds, itemId, poolKey)) {
      return
    }
    const normalized = itemId.includes(':') ? itemId.split(':')[1] : itemId
    const index = requirements.findIndex(
      (r) => r.pool === poolKey && (r.item.includes(':') ? r.item.split(':')[1] : r.item) === normalized,
    )
    if (index >= 0) {
      onChange(
        requirements.map((r, i) => (i === index ? { ...r, minCount: r.minCount + 1 } : r)),
      )
      return
    }
    onChange([...requirements, { item: normalized, minCount: 1, pool: poolKey }])
  }

  function updateCount(index: number, delta: number) {
    const row = requirements[index]
    if (!row || !row.pool) {
      return
    }
    const nextCount = row.minCount + delta
    if (nextCount <= 0) {
      onChange(requirements.filter((_, i) => i !== index))
      return
    }
    if (!canSetItemTotalInPool(evaluation.table, evaluation.poolNeeds, row.pool, row.item, nextCount)) {
      return
    }
    onChange(requirements.map((r, i) => (i === index ? { ...r, minCount: nextCount } : r)))
  }

  function removeAt(index: number) {
    onChange(requirements.filter((_, i) => i !== index))
  }

  const { constraint, preview } = evaluation

  return (
    <div className="chest-loot-picker">
      {constraint.poolUsage.length > 0 && (
        <div className="pool-roll-meters">
          {constraint.poolUsage.map((pool) => {
            const over = pool.rollsRequired > pool.maxRolls
            const hasItems = pool.itemRolls.length > 0
            if (!hasItems) {
              return null
            }
            return (
              <div
                key={pool.poolName}
                className={`pool-roll-meter${over ? ' pool-roll-meter--over' : ''}`}
              >
                <div className="pool-roll-meter-header">
                  <span className="pool-roll-meter-label">{formatPoolLabel(pool)}</span>
                  <span className="pool-roll-meter-value">
                    {Math.min(pool.rollsRequired, pool.maxRolls + 1)} / {pool.maxRolls} rolls
                  </span>
                </div>
                {pool.itemRolls.length > 0 && (
                  <ul className="pool-item-roll-breakdown">
                    {pool.itemRolls.map((item) => (
                      <li key={item.item}>
                        {formatItemLabel(item.item)} ×{item.amount} → {item.rollsRequired} roll
                        {item.rollsRequired !== 1 ? 's' : ''} (max {item.maxPerRoll}/roll)
                      </li>
                    ))}
                  </ul>
                )}
              </div>
            )
          })}
        </div>
      )}

      <div className="chest-picker-layout">
        <div className="chest-panel">
          <p className="chest-panel-label">Requested totals (one chest)</p>

          {requirements.length === 0 ? (
            <p className="muted chest-empty-hint">
              Click items in a pool section below. Each pool has its own roll budget — items from
              different pools stay separate in the chest preview.
            </p>
          ) : (
            <ul className="requirement-list">
              {requirements.map((req, index) => {
                const pool = req.pool ? poolByName(evaluation.table, req.pool) : undefined
                const summary = req.pool ? summaryForPoolItem(catalog, req.pool, req.item) : undefined
                const maxInPool = pool ? maxAchievableInPool(pool, req.item) : 0
                const canIncrease = req.pool
                  ? canSetItemTotalInPool(
                      evaluation.table,
                      evaluation.poolNeeds,
                      req.pool,
                      req.item,
                      req.minCount + 1,
                    )
                  : false
                return (
                  <li key={`${req.pool ?? 'any'}-${req.item}-${index}`} className="requirement-row">
                    <ItemIcon item={req.item} size={32} />
                    <span className="requirement-row-label">
                      {formatItemLabel(req.item)}
                      {req.pool && (
                        <span className="requirement-row-pool muted">
                          {' '}
                          · {formatPoolDisplayName(req.pool)}
                        </span>
                      )}
                    </span>
                    <div className="count-stepper">
                      <button
                        type="button"
                        className="mc-button mc-button--small"
                        onClick={() => updateCount(index, -1)}
                        aria-label={`Decrease ${req.item}`}
                      >
                        −
                      </button>
                      <span className="count-value">{req.minCount}</span>
                      <button
                        type="button"
                        className="mc-button mc-button--small"
                        onClick={() => updateCount(index, 1)}
                        disabled={!canIncrease}
                        aria-label={`Increase ${req.item}`}
                      >
                        +
                      </button>
                    </div>
                    <button
                      type="button"
                      className="mc-button mc-button--small"
                      onClick={() => removeAt(index)}
                    >
                      Remove
                    </button>
                    {summary && pool && (
                      <span className="muted requirement-cap-hint">
                        Max {maxInPool} in this pool · up to {summary.maxCountPerStack} per roll
                      </span>
                    )}
                  </li>
                )
              })}
            </ul>
          )}

          {constraint.feasible && requirements.length > 0 && (
            <div className="chest-grid-wrap chest-grid-wrap--preview">
              <p className="muted chest-preview-label">Chest preview</p>
              <div className="chest-frame" style={chestFrameCssVars()}>
                <div
                  className="chest-frame__bg"
                  style={{ backgroundImage: `url(${UI.chestBackground})` }}
                  aria-hidden
                />
                <div className="chest-slots">
                  {Array.from({ length: CHEST_SLOTS }, (_, slotIndex) => {
                    const stack = preview.slots[slotIndex]
                    return (
                      <div
                        key={`preview-slot-${slotIndex}`}
                        className={`chest-slot${stack ? ' chest-slot--filled chest-slot--preview' : ''}`}
                        style={{ backgroundImage: `url(${UI.chestSlot})` }}
                        title={
                          stack
                            ? `${formatItemLabel(stack.item)} ×${stack.count}`
                            : undefined
                        }
                      >
                        {stack && (
                          <>
                            <ItemIcon item={stack.item} />
                            <span className="chest-slot-count">{stack.count}</span>
                          </>
                        )}
                      </div>
                    )
                  })}
                </div>
              </div>
              <p className="muted chest-preview-disclaimer">{preview.disclaimer}</p>
            </div>
          )}
        </div>

        <div className="catalog-pools">
          <h4 className="catalog-grid-title">Loot catalog</h4>
          <p className="muted catalog-grid-hint">
            Each section is one loot pool with its own rolls. Selection is per pool — items from
            different pools stay separate.
            <span className="catalog-chance-legend">
              {' '}
              <span className="catalog-tile-chance catalog-tile-chance--roll">Gold</span> = per roll
              (this pool) ·{' '}
              <span className="catalog-tile-chance catalog-tile-chance--chest">Blue</span> = per
              chest (pools summed when item appears in more than one)
            </span>
          </p>
          {[...poolCatalog.entries()].map(([poolKey, items]) => (
            <ItemCatalogGrid
              key={poolKey}
              catalog={catalog}
              table={evaluation.table}
              poolNeeds={evaluation.poolNeeds}
              items={items}
              requirements={requirements}
              poolKey={poolKey}
              poolName={formatPoolDisplayName(poolKey)}
              onPick={(itemId) => upsertItem(itemId, poolKey)}
            />
          ))}
        </div>
      </div>

      {constraint.errors.length > 0 && (
        <div className="roll-budget-errors roll-budget-errors--inline" role="alert">
          {constraint.errors.map((message) => (
            <p key={message} className="error">
              {message}
            </p>
          ))}
        </div>
      )}
    </div>
  )
}
