import type { SearchJobResponse } from '../api/types'

interface JobProgressProps {
  job: SearchJobResponse | null
  polling: boolean
  error: string | null
}

function statusLabel(status: SearchJobResponse['status']): string {
  switch (status) {
    case 'pending':
      return 'Queued'
    case 'running':
      return 'Running'
    case 'completed':
      return 'Completed'
    case 'failed':
      return 'Failed'
    default:
      return status
  }
}

export function JobProgress({ job, polling, error }: JobProgressProps) {
  if (error) {
    return (
      <div className="mc-panel job-progress error" role="alert">
        <h2>Job error</h2>
        <p>{error}</p>
      </div>
    )
  }

  if (!job) {
    return null
  }

  return (
    <div className="mc-panel job-progress">
      <div className="job-header">
        <h2>Search job</h2>
        <span className={`status-pill status-${job.status}`}>{statusLabel(job.status)}</span>
      </div>

      <dl className="job-meta">
        <div>
          <dt>Job ID</dt>
          <dd>{job.jobId}</dd>
        </div>
        <div>
          <dt>Seeds examined</dt>
          <dd>{job.progress.seedsExamined.toLocaleString()}</dd>
        </div>
        <div>
          <dt>Version</dt>
          <dd>
            {job.requestedVersion} → {job.simulatedVersion}
          </dd>
        </div>
      </dl>

      {job.versionWarning && <p className="warning">{job.versionWarning}</p>}
      {job.error && <p className="error">{job.error}</p>}
      {polling && job.status !== 'completed' && job.status !== 'failed' && (
        <p className="muted">Polling for results…</p>
      )}
    </div>
  )
}
