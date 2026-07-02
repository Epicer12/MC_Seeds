import { useState } from 'react'
import { submitSeedQuery } from '../api/client'
import type { PlatformInfo } from '../api/types'
import { SearchResultsPanel } from '../components/SearchResultsPanel'
import {
  StructureQueryForm,
  type StructureSearchValues,
} from '../components/StructureQueryForm'
import { useJobPolling } from '../hooks/useJobPolling'

interface StructureSearchPageProps {
  platform: PlatformInfo | null
}

export function StructureSearchPage({ platform }: StructureSearchPageProps) {
  const [submitError, setSubmitError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)
  const [activeJobId, setActiveJobId] = useState<string | null>(null)
  const [queryVersion, setQueryVersion] = useState(platform?.defaultVersion ?? '1.17.1')

  const { job, error: pollError, polling } = useJobPolling(activeJobId)
  const structureGroups = platform?.structures ?? { overworld: [], nether: [], end: [] }

  async function handleSubmit(values: StructureSearchValues) {
    setSubmitError(null)
    setSubmitting(true)
    setActiveJobId(null)
    setQueryVersion(values.version)

    try {
      const response = await submitSeedQuery({
        version: values.version,
        constraints: {
          operator: 'AND',
          clauses: [
            {
              type: 'structure_near_spawn',
              structure: values.structure,
              maxDistanceBlocks: values.maxDistanceBlocks,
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
      <StructureQueryForm
        structureGroups={structureGroups}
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
        showLootPreview
      />
    </div>
  )
}
