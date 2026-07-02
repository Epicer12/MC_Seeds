import { itemsBase } from './assets'
import { itemBaseName } from './itemIds'

const MC_VERSION = '1.17.1'
const MCAASSET_CDN = `https://assets.mcasset.cloud/${MC_VERSION}/assets/minecraft/textures`
const GITHUB_RAW = `https://raw.githubusercontent.com/InventivetalentDev/minecraft-assets/${MC_VERSION}/assets/minecraft/textures`

/** Items that only exist as block textures in vanilla assets. */
const BLOCK_TEXTURE_ITEMS = new Set([
  'tnt',
  'enchanting_table',
  'ender_chest',
])

/**
 * Local / CDN texture file overrides per catalog item id.
 * Keys differ from vanilla item ids when loot functions imply a distinct sprite.
 */
const ITEM_TEXTURE_FILES: Record<string, string> = {
  buried_treasure_map: 'filled_map',
  enchanted_golden_apple: 'golden_apple',
}

export { formatItemLabel, itemDisplayName } from './itemDisplayNames'
export { itemBaseName, normalizeItemId } from './itemIds'

function textureUrls(folder: 'item' | 'block', name: string): string[] {
  return [
    `${MCAASSET_CDN}/${folder}/${name}.png`,
    `${GITHUB_RAW}/${folder}/${name}.png`,
  ]
}

function textureFileName(catalogItemId: string): string {
  return ITEM_TEXTURE_FILES[catalogItemId] ?? catalogItemId
}

/** Ordered fallbacks: local override → CDN item → CDN block → GitHub. */
export function itemIconCandidates(itemId: string): string[] {
  const name = itemBaseName(itemId)
  const textureName = textureFileName(name)
  const candidates: string[] = [`${itemsBase}/${name}.png`]

  if (BLOCK_TEXTURE_ITEMS.has(textureName)) {
    candidates.push(...textureUrls('block', textureName))
  } else {
    candidates.push(...textureUrls('item', textureName))
    if (textureName !== name) {
      candidates.push(...textureUrls('item', name))
    }
    candidates.push(...textureUrls('block', textureName))
  }

  return [...new Set(candidates)]
}

/** @deprecated Use itemIconCandidates. */
export function localItemIconPath(itemId: string): string {
  return itemIconCandidates(itemId)[0]
}

/** @deprecated Use itemIconCandidates. */
export function cdnItemIconPath(itemId: string): string {
  return itemIconCandidates(itemId)[1] ?? itemIconCandidates(itemId)[0]
}
