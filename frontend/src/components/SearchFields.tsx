export interface StructureSearchValues {
  structure: string
  maxDistanceBlocks: number
  maxResults: number
  maxSeedsToCheck: number
  version: string
  requireBiomeAndTerrain: boolean
}

interface SearchFieldsProps {
  version: string
  onVersionChange: (version: string) => void
}

export function SearchFields({ version, onVersionChange }: SearchFieldsProps) {
  return (
    <>
      <div className="field-row">
        <label className="mc-field">
          Max distance from spawn (blocks)
          <input
            name="maxDistanceBlocks"
            type="number"
            min={16}
            max={512}
            step={16}
            defaultValue={64}
            required
          />
        </label>

        <label className="mc-field">
          Minecraft version
          <input
            name="version"
            type="text"
            value={version}
            onChange={(e) => onVersionChange(e.target.value)}
            required
          />
        </label>
      </div>

      <div className="field-row">
        <label className="mc-field">
          Max results
          <input name="maxResults" type="number" min={1} max={50} defaultValue={5} required />
        </label>

        <label className="mc-field">
          Max seeds to check
          <input
            name="maxSeedsToCheck"
            type="number"
            min={1000}
            max={5000000}
            step={1000}
            defaultValue={100000}
            required
          />
        </label>
      </div>

      <label className="checkbox-label mc-field">
        <input name="requireBiomeAndTerrain" type="checkbox" defaultChecked />
        Require valid biome and terrain (slower, matches in-game spawns)
      </label>
    </>
  )
}
