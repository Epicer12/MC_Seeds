import type {
  HealthResponse,
  LootPreviewParams,
  LootPreviewResult,
  LootValidateRequest,
  LootValidationResult,
  PlatformInfo,
  SearchJobResponse,
  SeedQueryRequest,
  StructureLootCatalog,
  SubmitJobResponse,
} from './types'

const rawApiRoot = import.meta.env.VITE_API_ROOT as string | undefined
/** API root: `/api/v1` (WAR Lite) or full WSO2 gateway URL from build env. */
const API_ROOT = (rawApiRoot?.trim() ? rawApiRoot : '/api/v1').replace(/\/$/, '')

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const normalizedPath = path.startsWith('/') ? path : `/${path}`
  const url = `${API_ROOT}${normalizedPath}`
  const response = await fetch(url, {
    headers: {
      Accept: 'application/json',
      ...(init?.body ? { 'Content-Type': 'application/json' } : {}),
      ...init?.headers,
    },
    ...init,
  })

  const text = await response.text()
  const data = text ? JSON.parse(text) : null

  if (!response.ok) {
    const message =
      typeof data?.error === 'string' ? data.error : `Request failed (${response.status})`
    throw new Error(message)
  }

  return data as T
}

export function fetchHealth(): Promise<HealthResponse> {
  return request<HealthResponse>('/health')
}

export function fetchPlatform(): Promise<PlatformInfo> {
  return request<PlatformInfo>('/platform')
}

export function submitSeedQuery(body: SeedQueryRequest): Promise<SubmitJobResponse> {
  return request<SubmitJobResponse>('/seeds/query', {
    method: 'POST',
    body: JSON.stringify(body),
  })
}

export function fetchJob(jobId: string): Promise<SearchJobResponse> {
  return request<SearchJobResponse>(`/seeds/query/${jobId}`)
}

export function fetchLootCatalog(
  structure: string,
  version = '1.17.1',
): Promise<StructureLootCatalog> {
  const query = new URLSearchParams({ structure, version })
  return request<StructureLootCatalog>(`/loot/catalog?${query}`)
}

export function validateLoot(body: LootValidateRequest): Promise<LootValidationResult> {
  return request<LootValidationResult>('/loot/validate', {
    method: 'POST',
    body: JSON.stringify(body),
  })
}

export function fetchLootPreview(params: LootPreviewParams): Promise<LootPreviewResult> {
  const query = new URLSearchParams({
    seed: params.seed,
    structure: params.structure,
    chunkX: String(params.chunkX),
    chunkZ: String(params.chunkZ),
    version: params.version ?? '1.17.1',
  })
  return request<LootPreviewResult>(`/loot/preview?${query}`)
}
