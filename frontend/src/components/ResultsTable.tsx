import { useState } from 'react'
import { fetchLootPreview } from '../api/client'
import type { LootPreviewResult, SeedMatchResult, StructureMatch } from '../api/types'
import { formatItemLabel } from '../lib/itemIcons'
import { formatStructureLabel } from '../lib/structureIcons'
import { ItemIcon } from './ItemIcon'
import { StructureIcon } from './StructureIcon'

interface ResultsTableProps {
  results: SeedMatchResult[]
  lootPreviewStructures: string[]
  version: string
  showLootPreview: boolean
}

export function ResultsTable({
  results,
  lootPreviewStructures,
  version,
  showLootPreview,
}: ResultsTableProps) {
  const [lootPreview, setLootPreview] = useState<LootPreviewResult | null>(null)
  const [lootLoading, setLootLoading] = useState(false)
  const [lootError, setLootError] = useState<string | null>(null)

  const lootPreviewSupported = new Set(lootPreviewStructures)

  async function loadLoot(seed: string, structure: StructureMatch) {
    setLootLoading(true)
    setLootError(null)
    setLootPreview(null)

    try {
      const preview = await fetchLootPreview({
        seed,
        structure: structure.type,
        chunkX: structure.chunkX,
        chunkZ: structure.chunkZ,
        version,
      })
      setLootPreview(preview)
    } catch (err) {
      setLootError(err instanceof Error ? err.message : 'Failed to load loot preview')
    } finally {
      setLootLoading(false)
    }
  }

  if (results.length === 0) {
    return (
      <div className="mc-panel results">
        <h2>Results</h2>
        <p className="muted">No matching seeds yet.</p>
      </div>
    )
  }

  return (
    <>
      <div className="mc-panel results">
        <h2>Results ({results.length})</h2>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Seed</th>
                <th>Structure</th>
                <th>Block X/Z</th>
                <th>Chunk X/Z</th>
                <th>Distance</th>
                {showLootPreview && <th>Loot</th>}
              </tr>
            </thead>
            <tbody>
              {results.flatMap((result) =>
                result.structures.map((structure, index) => (
                  <tr key={`${result.seed}-${structure.type}-${index}`}>
                    {index === 0 ? (
                      <td rowSpan={result.structures.length}>
                        <code>{result.seed}</code>
                      </td>
                    ) : null}
                    <td>
                      <div className="matched-loot-row">
                        <StructureIcon structureId={structure.type} size={40} />
                        <span>{formatStructureLabel(structure.type)}</span>
                      </div>
                      {structure.matchedChest && (
                        <div className="matched-chest muted">
                          Chest #{structure.matchedChest.chestIndex + 1} (
                          {structure.matchedChest.lootType})
                          <ul className="matched-loot-list">
                            {structure.matchedChest.items.map((item, itemIndex) => (
                              <li key={`${item.item}-${itemIndex}`}>
                                <ItemIcon item={item.item} size={18} />
                                <span>
                                  {item.count}× {formatItemLabel(item.item)}
                                </span>
                              </li>
                            ))}
                          </ul>
                        </div>
                      )}
                    </td>
                    <td>
                      {structure.x}, {structure.z}
                    </td>
                    <td>
                      {structure.chunkX}, {structure.chunkZ}
                    </td>
                    <td>{structure.distanceFromSpawn} blocks</td>
                    {showLootPreview && (
                      <td>
                        {lootPreviewSupported.has(structure.type) ? (
                          <button
                            type="button"
                            className="mc-button mc-button--small"
                            onClick={() => void loadLoot(result.seed, structure)}
                          >
                            View chest loot
                          </button>
                        ) : (
                          <span className="muted">N/A</span>
                        )}
                      </td>
                    )}
                  </tr>
                )),
              )}
            </tbody>
          </table>
        </div>
      </div>

      {showLootPreview && (lootLoading || lootError || lootPreview) && (
        <div className="mc-panel loot-preview">
          <h2>Chest loot preview</h2>
          {lootLoading && <p className="muted">Loading loot…</p>}
          {lootError && (
            <p className="error" role="alert">
              {lootError}
            </p>
          )}
          {lootPreview && (
            <>
              <p className="muted">
                Seed <code>{lootPreview.seed}</code> · {formatStructureLabel(lootPreview.structure)}{' '}
                · chunk ({lootPreview.chunkX}, {lootPreview.chunkZ})
              </p>
              {lootPreview.chests.map((chest, index) => (
                <div key={`${chest.lootType}-${index}`} className="loot-chest">
                  <h3>
                    {chest.lootType}
                    <span className="muted">
                      {' '}
                      @ ({chest.position.x}, {chest.position.y}, {chest.position.z})
                    </span>
                  </h3>
                  {chest.items.length === 0 ? (
                    <p className="muted">Empty chest</p>
                  ) : (
                    <ul className="matched-loot-list">
                      {chest.items.map((item, itemIndex) => (
                        <li key={`${item.item}-${itemIndex}`}>
                          <ItemIcon item={item.item} size={18} />
                          <span>
                            {item.count}× {formatItemLabel(item.item)}
                          </span>
                        </li>
                      ))}
                    </ul>
                  )}
                </div>
              ))}
            </>
          )}
        </div>
      )}
    </>
  )
}
