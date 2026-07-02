import { useState } from 'react'
import { submitSeedQuery, validateLoot } from '../api/client'
import type { PlatformInfo } from '../api/types'
import { LootQueryForm, type LootSearchValues } from '../components/LootQueryForm'
import { SearchResultsPanel } from '../components/SearchResultsPanel'
import { useJobPolling } from '../hooks/useJobPolling'

interface LootSearchPageProps {
  platform: PlatformInfo | null
}

export function LootSearchPage({ platform }: LootSearchPageProps) {
  const [submitError, setSubmitError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)
  const [activeJobId, setActiveJobId] = useState<string | null>(null)
  const [queryVersion, setQueryVersion] = useState(platform?.defaultVersion ?? '1.17.1')

  const { job, error: pollError, polling } = useJobPolling(activeJobId)
  const structureGroups = platform?.structures ?? { overworld: [], nether: [], end: [] }
  const lootSearchStructures = platform?.lootSearchStructures ?? []

  async function handleSubmit(values: LootSearchValues) {
    setSubmitError(null)
    setSubmitting(true)
    setActiveJobId(null)
    setQueryVersion(values.version)

    try {
      const validation = await validateLoot({
        version: values.version,
        structure: values.structure,
        items: values.lootItems,
      })
      if (!validation.feasible) {
        throw new Error(validation.errors.join(' '))
      }

      const response = await submitSeedQuery({
        version: values.version,
        constraints: {
          operator: 'AND',
          clauses: [
            {
              type: 'structure_loot_near_spawn',
              structure: values.structure,
              maxDistanceBlocks: values.maxDistanceBlocks,
              items: values.lootItems,
            },
          ],
        },
        search: {
          maxResults: values.maxResults,
          maxSeedsToCheck: values.maxSeedsToCheck,
          requireBiomeAndTerrain: values.requireBiomeAndTerrain,
        },
      })
      setActiveJobId(response.jobId)
    } catch (err) {
      setSubmitError(err instanceof Error ? err.message : 'Failed to submit query')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="page-content">
      <LootQueryForm
        structureGroups={structureGroups}
        lootSearchStructures={lootSearchStructures}
        defaultVersion={platform?.defaultVersion ?? '1.17.1'}
        submitting={submitting}
        onSubmit={(values) => void handleSubmit(values)}
      />
      <SearchResultsPanel
        submitError={submitError}
        job={job}
        polling={polling}
        pollError={pollError}
        lootPreviewStructures={platform?.lootPreviewStructures ?? []}
        version={job?.requestedVersion ?? queryVersion}
        showLootPreview={false}
      />
    </div>
  )
}
