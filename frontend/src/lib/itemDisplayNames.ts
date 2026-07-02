import { itemBaseName } from './itemIds'

/**
 * Minecraft in-game display names (1.17 loot catalog).
 * Keys are catalog item ids from loot JSON + function-derived variants.
 */
const DISPLAY_NAMES: Record<string, string> = {
  bamboo: 'Bamboo',
  beetroot_seeds: 'Beetroot Seeds',
  bell: 'Bell',
  bone: 'Bone',
  book: 'Book',
  buried_treasure_map: 'Buried Treasure Map',
  carrot: 'Carrot',
  clock: 'Clock',
  coal: 'Coal',
  compass: 'Compass',
  cooked_cod: 'Cooked Cod',
  cooked_salmon: 'Cooked Salmon',
  diamond: 'Diamond',
  diamond_axe: 'Diamond Axe',
  diamond_boots: 'Diamond Boots',
  diamond_chestplate: 'Diamond Chestplate',
  diamond_helmet: 'Diamond Helmet',
  diamond_hoe: 'Diamond Hoe',
  diamond_horse_armor: 'Diamond Horse Armor',
  diamond_leggings: 'Diamond Leggings',
  diamond_pickaxe: 'Diamond Pickaxe',
  diamond_shovel: 'Diamond Shovel',
  diamond_sword: 'Diamond Sword',
  emerald: 'Emerald',
  enchanted_book: 'Enchanted Book',
  enchanted_golden_apple: 'Enchanted Golden Apple',
  experience_bottle: 'Bottle o\' Enchanting',
  feather: 'Feather',
  fire_charge: 'Fire Charge',
  flint: 'Flint',
  flint_and_steel: 'Flint and Steel',
  glistering_melon_slice: 'Glistering Melon Slice',
  gold_block: 'Block of Gold',
  gold_ingot: 'Gold Ingot',
  gold_nugget: 'Gold Nugget',
  golden_apple: 'Golden Apple',
  golden_axe: 'Golden Axe',
  golden_boots: 'Golden Boots',
  golden_carrot: 'Golden Carrot',
  golden_chestplate: 'Golden Chestplate',
  golden_helmet: 'Golden Helmet',
  golden_hoe: 'Golden Hoe',
  golden_horse_armor: 'Golden Horse Armor',
  golden_leggings: 'Golden Leggings',
  golden_pickaxe: 'Golden Pickaxe',
  golden_shovel: 'Golden Shovel',
  golden_sword: 'Golden Sword',
  gunpowder: 'Gunpowder',
  heart_of_the_sea: 'Heart of the Sea',
  iron_axe: 'Iron Axe',
  iron_boots: 'Iron Boots',
  iron_chestplate: 'Iron Chestplate',
  iron_helmet: 'Iron Helmet',
  iron_hoe: 'Iron Hoe',
  iron_horse_armor: 'Iron Horse Armor',
  iron_ingot: 'Iron Ingot',
  iron_leggings: 'Iron Leggings',
  iron_nugget: 'Iron Nugget',
  iron_pickaxe: 'Iron Pickaxe',
  iron_shovel: 'Iron Shovel',
  iron_sword: 'Iron Sword',
  lapis_lazuli: 'Lapis Lazuli',
  leather_boots: 'Leather Boots',
  leather_chestplate: 'Leather Tunic',
  leather_helmet: 'Leather Cap',
  leather_leggings: 'Leather Pants',
  light_weighted_pressure_plate: 'Weighted Pressure Plate (Light)',
  map: 'Map',
  moss_block: 'Moss Block',
  obsidian: 'Obsidian',
  paper: 'Paper',
  poisonous_potato: 'Poisonous Potato',
  potato: 'Potato',
  prismarine_crystals: 'Prismarine Crystals',
  pumpkin: 'Pumpkin',
  rotten_flesh: 'Rotten Flesh',
  saddle: 'Saddle',
  sand: 'Sand',
  spider_eye: 'Spider Eye',
  string: 'String',
  suspicious_stew: 'Suspicious Stew',
  tnt: 'TNT',
  wheat: 'Wheat',
}

const ACRONYMS = new Set(['tnt'])

function titleCaseWords(value: string): string {
  return value
    .split('_')
    .map((word) => {
      if (ACRONYMS.has(word)) {
        return word.toUpperCase()
      }
      return word.charAt(0).toUpperCase() + word.slice(1)
    })
    .join(' ')
}

export function formatItemLabel(itemId: string): string {
  const id = itemBaseName(itemId)
  return DISPLAY_NAMES[id] ?? titleCaseWords(id)
}

export function itemDisplayName(itemId: string): string {
  return formatItemLabel(itemId)
}
