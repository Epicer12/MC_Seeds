import { useState } from 'react'
import type { LootItemRequirement } from '../api/types'
import {
  filterStructureGroups,
  firstStructureId,
  formatStructureLabel,
  totalStructures,
  type StructureGroups,
} from '../lib/structureIcons'
import { LootRequirements } from './LootRequirements'
import { StructureIcon } from './StructureIcon'
import { SearchFields, type StructureSearchValues } from './SearchFields'

export interface LootSearchValues extends StructureSearchValues {
  lootItems: LootItemRequirement[]
}

interface LootQueryFormProps {
  structureGroups: StructureGroups
  lootSearchStructures: string[]
  defaultVersion: string
  submitting: boolean
  onSubmit: (values: LootSearchValues) => void
}

export function LootQueryForm({
  structureGroups,
  lootSearchStructures,
  defaultVersion,
  submitting,
  onSubmit,
}: LootQueryFormProps) {
  const lootGroups = filterStructureGroups(structureGroups, lootSearchStructures)
  const hasStructures = totalStructures(lootGroups) > 0
  const [structure, setStructure] = useState(
    () => firstStructureId(lootGroups, 'desert_pyramid'),
  )
  const [version, setVersion] = useState(defaultVersion)
  const [lootItems, setLootItems] = useState<LootItemRequirement[]>([])
  const [rollBudgetErrors, setRollBudgetErrors] = useState<string[]>([])

  return (
    <form
      className="query-form mc-panel"
      onSubmit={(event) => {
        event.preventDefault()
        const form = event.currentTarget
        const data = new FormData(form)
        const items = lootItems.filter((item) => item.item && item.minCount > 0)

        if (items.length === 0) {
          return
        }

        onSubmit({
          structure,
          maxDistanceBlocks: Number(data.get('maxDistanceBlocks')),
          maxResults: Number(data.get('maxResults')),
          maxSeedsToCheck: Number(data.get('maxSeedsToCheck')),
          version,
          requireBiomeAndTerrain: data.get('requireBiomeAndTerrain') === 'on',
          lootItems: items,
        })
      }}
    >
      <h2>Find Seeds — Chest Loot</h2>
      <p className="muted">
        Structure must spawn near spawn with a chest containing all selected items.
      </p>

      <label className="mc-field">
        Structure
        <div className="structure-select-row">
          <StructureIcon structureId={structure} size={56} />
          <select
            name="structure"
            value={structure}
            onChange={(e) => {
              setStructure(e.target.value)
              setLootItems([])
            }}
            required
            disabled={!hasStructures}
          >
            {!hasStructures ? (
              <option value="">No loot structures loaded</option>
            ) : (
              <>
                {lootGroups.overworld.length > 0 && (
                  <optgroup label="Overworld">
                    {lootGroups.overworld.map((id) => (
                      <option key={id} value={id}>
                        {formatStructureLabel(id)}
                      </option>
                    ))}
                  </optgroup>
                )}
                {lootGroups.nether.length > 0 && (
                  <optgroup label="Nether">
                    {lootGroups.nether.map((id) => (
                      <option key={id} value={id}>
                        {formatStructureLabel(id)}
                      </option>
                    ))}
                  </optgroup>
                )}
                {lootGroups.end.length > 0 && (
                  <optgroup label="End">
                    {lootGroups.end.map((id) => (
                      <option key={id} value={id}>
                        {formatStructureLabel(id)}
                      </option>
                    ))}
                  </optgroup>
                )}
              </>
            )}
          </select>
        </div>
      </label>

      <LootRequirements
        structure={structure}
        version={version}
        lootSearchStructures={lootSearchStructures}
        requirements={lootItems}
        onChange={setLootItems}
        onRollBudgetErrorsChange={setRollBudgetErrors}
      />

      <SearchFields version={version} onVersionChange={setVersion} />

      <button
        type="submit"
        className="mc-button mc-button--primary mc-button--submit"
        disabled={submitting || !hasStructures || lootItems.length === 0 || rollBudgetErrors.length > 0}
      >
        {submitting ? 'Searching…' : 'Start search'}
      </button>
      {lootItems.length === 0 && hasStructures && (
        <p className="muted form-hint">Select at least one item from the loot catalog.</p>
      )}
    </form>
  )
}
