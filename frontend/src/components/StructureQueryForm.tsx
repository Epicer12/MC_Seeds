import { useState } from 'react'
import {
  firstStructureId,
  formatStructureLabel,
  totalStructures,
  type StructureGroups,
} from '../lib/structureIcons'
import { StructureIcon } from './StructureIcon'
import { SearchFields, type StructureSearchValues } from './SearchFields'

export type { StructureSearchValues }

interface StructureQueryFormProps {
  structureGroups: StructureGroups
  defaultVersion: string
  submitting: boolean
  onSubmit: (values: StructureSearchValues) => void
}

export function StructureQueryForm({
  structureGroups,
  defaultVersion,
  submitting,
  onSubmit,
}: StructureQueryFormProps) {
  const hasStructures = totalStructures(structureGroups) > 0
  const [structure, setStructure] = useState(
    () => firstStructureId(structureGroups, 'desert_pyramid'),
  )
  const [version, setVersion] = useState(defaultVersion)

  return (
    <form
      className="query-form mc-panel"
      onSubmit={(event) => {
        event.preventDefault()
        const form = event.currentTarget
        const data = new FormData(form)

        onSubmit({
          structure,
          maxDistanceBlocks: Number(data.get('maxDistanceBlocks')),
          maxResults: Number(data.get('maxResults')),
          maxSeedsToCheck: Number(data.get('maxSeedsToCheck')),
          version,
          requireBiomeAndTerrain: data.get('requireBiomeAndTerrain') === 'on',
        })
      }}
    >
      <h2>Find Seeds — Structure</h2>
      <p className="muted">Search for any supported structure near world spawn.</p>

      <label className="mc-field">
        Structure
        <div className="structure-select-row">
          <StructureIcon structureId={structure} size={56} />
          <select
            name="structure"
            value={structure}
            onChange={(e) => setStructure(e.target.value)}
            required
            disabled={!hasStructures}
          >
            {!hasStructures ? (
              <option value="">No structures loaded</option>
            ) : (
              <>
                {structureGroups.overworld.length > 0 && (
                  <optgroup label="Overworld">
                    {structureGroups.overworld.map((id) => (
                      <option key={id} value={id}>
                        {formatStructureLabel(id)}
                      </option>
                    ))}
                  </optgroup>
                )}
                {structureGroups.nether.length > 0 && (
                  <optgroup label="Nether">
                    {structureGroups.nether.map((id) => (
                      <option key={id} value={id}>
                        {formatStructureLabel(id)}
                      </option>
                    ))}
                  </optgroup>
                )}
                {structureGroups.end.length > 0 && (
                  <optgroup label="End">
                    {structureGroups.end.map((id) => (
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

      <SearchFields version={version} onVersionChange={setVersion} />

      <button
        type="submit"
        className="mc-button mc-button--primary mc-button--submit"
        disabled={submitting || !hasStructures}
      >
        {submitting ? 'Searching…' : 'Start search'}
      </button>
    </form>
  )
}
