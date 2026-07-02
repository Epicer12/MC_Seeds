import { structuresBase } from './assets'

/** Filename candidates (without .png) — first match wins. */
const FILE_CANDIDATES: Record<string, string[]> = {
  bastion_remnant: ['bastion_remnant', 'bastion_remenant'],
  ruined_portal: ['ruined_portal', 'Overworld_Portal_1', 'ruined_portal_overworld'],
  monument: ['ocean_monument', 'monument'],
  mansion: ['woodland_mansion', 'mansion'],
  nether_fortress: ['fortress', 'nether_fortress'],
  shipwreck_supply: ['shipwreck', 'shipwreck_supply'],
  shipwreck_treasure: ['shipwreck', 'shipwreck_treasure'],
  shipwreck_map: ['shipwreck', 'shipwreck_map'],
}

const STRUCTURE_LABELS: Record<string, string> = {
  shipwreck_supply: 'Shipwreck — supply chest',
  shipwreck_treasure: 'Shipwreck — treasure chest',
  shipwreck_map: 'Shipwreck — map chest',
  desert_pyramid: 'Desert pyramid',
  buried_treasure: 'Buried treasure',
  end_city: 'End city',
  ruined_portal: 'Ruined portal',
  ruined_portal_nether: 'Ruined portal (nether)',
}

export function structureIconCandidates(structureId: string): string[] {
  const names = FILE_CANDIDATES[structureId] ?? [structureId]
  return names.map((name) => `${structuresBase}/${name}.png`)
}

/** @deprecated Use structureIconCandidates */
export function structureIconPath(structureId: string): string {
  return structureIconCandidates(structureId)[0]
}

export function formatStructureLabel(id: string): string {
  if (STRUCTURE_LABELS[id]) {
    return STRUCTURE_LABELS[id]
  }
  return id.replace(/_/g, ' ')
}

export interface StructureGroups {
  overworld: string[]
  nether: string[]
  end: string[]
}

export function filterStructureGroups(groups: StructureGroups, allowed: string[]): StructureGroups {
  const set = new Set(allowed)
  return {
    overworld: groups.overworld.filter((id) => set.has(id)),
    nether: groups.nether.filter((id) => set.has(id)),
    end: groups.end.filter((id) => set.has(id)),
  }
}

export function firstStructureId(groups: StructureGroups, fallback = ''): string {
  return groups.overworld[0] ?? groups.nether[0] ?? groups.end[0] ?? fallback
}

export function totalStructures(groups: StructureGroups): number {
  return groups.overworld.length + groups.nether.length + groups.end.length
}
