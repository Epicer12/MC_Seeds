import { useCallback, useEffect, useRef, useState } from 'react'
import { fetchJob } from '../api/client'
import type { SearchJobResponse } from '../api/types'

const POLL_INTERVAL_MS = 1500

export function useJobPolling(jobId: string | null) {
  const [job, setJob] = useState<SearchJobResponse | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [polling, setPolling] = useState(false)
  const timerRef = useRef<number | null>(null)

  const stopPolling = useCallback(() => {
    if (timerRef.current !== null) {
      window.clearInterval(timerRef.current)
      timerRef.current = null
    }
    setPolling(false)
  }, [])

  const pollOnce = useCallback(async (id: string) => {
    try {
      const next = await fetchJob(id)
      setJob(next)
      setError(null)

      if (next.status === 'completed' || next.status === 'failed') {
        stopPolling()
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to poll job')
      stopPolling()
    }
  }, [stopPolling])

  useEffect(() => {
    stopPolling()
    setJob(null)
    setError(null)

    if (!jobId) {
      return
    }

    setPolling(true)
    void pollOnce(jobId)

    timerRef.current = window.setInterval(() => {
      void pollOnce(jobId)
    }, POLL_INTERVAL_MS)

    return stopPolling
  }, [jobId, pollOnce, stopPolling])

  return { job, error, polling }
}
