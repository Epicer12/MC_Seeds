import type { SearchJobResponse } from '../api/types'
import { JobProgress } from './JobProgress'
import { ResultsTable } from './ResultsTable'

interface SearchResultsPanelProps {
  submitError: string | null
  job: SearchJobResponse | null
  polling: boolean
  pollError: string | null
  lootPreviewStructures: string[]
  version: string
  showLootPreview: boolean
}

export function SearchResultsPanel({
  submitError,
  job,
  polling,
  pollError,
  lootPreviewStructures,
  version,
  showLootPreview,
}: SearchResultsPanelProps) {
  return (
    <section className="results-section">
      {submitError && (
        <p className="mc-panel error" role="alert">
          {submitError}
        </p>
      )}
      <JobProgress job={job} polling={polling} error={pollError} />
      <ResultsTable
        results={job?.results ?? []}
        lootPreviewStructures={lootPreviewStructures}
        version={version}
        showLootPreview={showLootPreview}
      />
    </section>
  )
}
