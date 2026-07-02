import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __dirname = path.dirname(fileURLToPath(import.meta.url))
const LOOT_DIR = path.join(__dirname, '../mc-seed-platform/libs/loot')
const OUTPUT = path.join(__dirname, '../LOOT_TABLES_REFERENCE.md')

const STRUCTURES = [
  {
    title: 'Desert pyramid',
    id: 'desert_pyramid',
    file: 'desert_pyramid.json',
    lootTableId: 'chests/desert_pyramid',
    chests: 4,
  },
  {
    title: 'Shipwreck — supply',
    id: 'shipwreck',
    file: 'shipwreck_supply.json',
    lootTableId: 'chests/shipwreck_supply',
    chests: '1 of 3 chest types per shipwreck',
  },
  {
    title: 'Shipwreck — treasure',
    id: 'shipwreck',
    file: 'shipwreck_treasure.json',
    lootTableId: 'chests/shipwreck_treasure',
    chests: '1 of 3 chest types per shipwreck',
  },
  {
    title: 'Shipwreck — map',
    id: 'shipwreck',
    file: 'shipwreck_map.json',
    lootTableId: 'chests/shipwreck_map',
    chests: '1 of 3 chest types per shipwreck',
  },
  {
    title: 'Buried treasure',
    id: 'buried_treasure',
    file: 'buried_treasure.json',
    lootTableId: 'chests/buried_treasure',
    chests: 1,
  },
  {
    title: 'End city',
    id: 'end_city',
    file: 'end_city_treasure.json',
    lootTableId: 'chests/end_city_treasure',
    chests: 8,
  },
  {
    title: 'Ruined portal',
    id: 'ruined_portal',
    file: 'ruined_portal.json',
    lootTableId: 'chests/ruined_portal',
    chests: 1,
    note: 'Same table for ruined_portal and ruined_portal_nether',
  },
]

function parseRolls(rolls) {
  if (rolls == null) return { type: 'unknown', min: 0, max: 0, constant: 0, maxRolls: 0 }
  if (typeof rolls === 'number') {
    return { type: 'constant', min: rolls, max: rolls, constant: rolls, maxRolls: rolls }
  }
  if (rolls.type === 'minecraft:uniform') {
    const min = Math.floor(rolls.min)
    const max = Math.floor(rolls.max)
    return { type: 'uniform', min, max, constant: 0, maxRolls: max }
  }
  return { type: 'unknown', min: 0, max: 0, constant: 0, maxRolls: 0 }
}

function parseSetCount(functions) {
  if (!functions) return { min: 1, max: 1 }
  for (const fn of functions) {
    if (fn.function === 'minecraft:set_count' && fn.count) {
      if (typeof fn.count === 'number') return { min: fn.count, max: fn.count }
      if (fn.count.type === 'minecraft:uniform') {
        return { min: Math.floor(fn.count.min), max: Math.floor(fn.count.max) }
      }
    }
  }
  return { min: 1, max: 1 }
}

function entryWeight(entry) {
  return entry.weight ?? 1
}

function poolTotalWeight(entries) {
  return entries.reduce((sum, e) => sum + entryWeight(e), 0)
}

function rollChancePercent(weight, total) {
  return total <= 0 ? 0 : (100 * weight) / total
}

function chanceAtLeastOneInPool(pRoll, rollInfo) {
  if (pRoll <= 0) return 0
  if (rollInfo.type === 'uniform') {
    const options = rollInfo.max - rollInfo.min + 1
    if (options <= 0) return 0
    let pNone = 0
    for (let k = rollInfo.min; k <= rollInfo.max; k++) {
      pNone += (1 / options) * (1 - pRoll) ** k
    }
    return 1 - pNone
  }
  if (rollInfo.type === 'constant') {
    return 1 - (1 - pRoll) ** rollInfo.constant
  }
  return 0
}

function itemId(name) {
  return name?.replace('minecraft:', '') ?? '(unknown)'
}

function resolveCatalogItemId(baseItem, functions) {
  if (!functions?.length) {
    return baseItem
  }
  let explorationMap = false
  let enchantedBook = false
  for (const fn of functions) {
    if (fn.function === 'minecraft:exploration_map') {
      explorationMap = true
    }
    if (
      baseItem === 'book' &&
      (fn.function === 'minecraft:enchant_randomly' ||
        fn.function === 'minecraft:enchant_with_levels')
    ) {
      enchantedBook = true
    }
  }
  if (explorationMap && baseItem === 'map') {
    return 'buried_treasure_map'
  }
  if (enchantedBook) {
    return 'enchanted_book'
  }
  return baseItem
}

function entryLabel(entry) {
  if (entry.type === 'minecraft:empty') return '`(empty)`'
  const id = resolveCatalogItemId(itemId(entry.name), entry.functions)
  const extra = []
  if (entry.functions?.some((f) => f.function === 'minecraft:set_stew_effect')) {
    extra.push('random stew effect')
  }
  return extra.length ? `\`${id}\` (${extra.join(', ')})` : `\`${id}\``
}

function formatPct(n, digits = 4) {
  return `${n.toFixed(digits)}%`
}

function appendHeader(md) {
  md.push('# Minecraft Loot Tables Reference (1.17.1)\n')
  md.push(
    'Human-readable reference for **loot-constrained seed search** in MC Seeds. ',
  )
  md.push('Generated from vanilla JSON in `mc-seed-platform/libs/loot/`.\n\n')
  md.push(
    'Cross-check: [MC Assets 1.17.1](https://mcasset.cloud/1.17.1/data/minecraft/loot_tables/chests/)\n\n',
  )
  md.push('---\n\n')
  md.push('## How Minecraft applies these tables\n\n')
  md.push('| Step | Behavior |\n|------|----------|\n')
  md.push('| 1 | One chest opening runs **all pools** in the loot table **in order**. |\n')
  md.push('| 2 | Each pool performs **N rolls** (fixed or uniform random min–max). |\n')
  md.push('| 3 | **Each roll picks exactly one entry** (weighted). Empty entries count. |\n')
  md.push('| 4 | The pick adds **one stack** with count in **[min stack, max stack]** per roll. |\n')
  md.push('| 5 | **Rolls in a pool share one budget** — other items in that pool cannot use spent rolls. |\n')
  md.push('| 6 | **Different pools are independent** (desert pyramid: treasure vs common). |\n')
  md.push('| 7 | Items are placed into up to **27 chest slots** after all pools finish. |\n\n')
  md.push('### Formulas\n\n')
  md.push('- **Per-roll %** = `weight / pool_total_weight × 100`\n')
  md.push('- **Per-chest % (one pool, ≥1 of item)** = `1 − (1 − p_roll)^k` averaged when `k` is uniform\n')
  md.push('- **Max of one item in one pool** = `max_rolls × max_stack_per_roll` (if every roll hits it at max)\n')
  md.push('- **Min rolls for multi-item request in one pool** = minimum roll count such that each roll picks one entry and totals meet requirements (validated by `LootPoolFeasibilitySolver`)\n\n')
  md.push('### UI rules (loot search picker)\n\n')
  md.push('| Rule | Behavior |\n|------|----------|\n')
  md.push('| **Per-item counter** | One row per selected item; **+/−** sets `minCount` (same for stackable and non-stackable) |\n')
  md.push('| **Pool roll meters** | Shows `minRollsNeeded / maxRolls` per loot pool from JSON |\n')
  md.push('| **Catalog** | Grouped by pool; add disabled when solver says infeasible |\n')
  md.push('| **Preview** | Optional chest strip — one slot per item type with total count badge |\n\n')
  md.push('---\n\n')
}

function appendPool(md, pool, poolIndex, tableBase) {
  const rollInfo = parseRolls(pool.rolls)
  const poolName = `${tableBase}_pool_${poolIndex + 1}`
  const total = poolTotalWeight(pool.entries)

  md.push(`#### Pool: \`${poolName}\`\n\n`)
  md.push('**Rolls**\n\n')
  md.push('| Setting | Value |\n|---------|-------|\n')
  if (rollInfo.type === 'uniform') {
    md.push('| Roll type | `uniform` |\n')
    md.push(`| **Minimum rolls** | **${rollInfo.min}** |\n`)
    md.push(`| **Maximum rolls** | **${rollInfo.max}** |\n`)
  } else if (rollInfo.type === 'constant') {
    md.push('| Roll type | `constant` |\n')
    md.push(`| **Rolls per chest** | **${rollInfo.constant}** (fixed) |\n`)
  }
  md.push(`| Pool total weight | ${total} |\n\n`)

  const rows = pool.entries.map((entry) => {
    const weight = entryWeight(entry)
    const rollPct = rollChancePercent(weight, total)
    const stack =
      entry.type === 'minecraft:empty'
        ? { min: 0, max: 0 }
        : parseSetCount(entry.functions)
    const maxInPool =
      stack.max > 0 ? rollInfo.maxRolls * stack.max : '—'
    return {
      label: entryLabel(entry),
      weight,
      rollPct,
      stack,
      maxInPool,
      isItem: entry.type === 'minecraft:item',
    }
  })

  rows.sort((a, b) => a.label.localeCompare(b.label))

  md.push('**Entries** (each roll selects one row)\n\n')
  md.push(
    '| Entry | Weight | Per-roll % | Min stack / roll | Max stack / roll | Max in pool* | UI stacks for max |\n',
  )
  md.push(
    '|-------|--------|------------|------------------|------------------|-------------|-------------------|\n',
  )

  for (const row of rows) {
    const uiStacks =
      row.stack.max === 1 && row.isItem
        ? `up to ${rollInfo.maxRolls} icons`
        : row.stack.max > 1 && row.isItem
          ? `1 icon/roll, count 1–${row.stack.max}`
          : '—'
    md.push(
      `| ${row.label} | ${row.weight} | ${formatPct(row.rollPct)} | ${row.stack.min} | ${row.stack.max} | ${row.maxInPool} | ${uiStacks} |\n`,
    )
  }

  md.push('\n\\* *Max in pool* = theoretical max if every roll selected this entry at max stack.\n\n')

  md.push('**Per-chest chance (≥1 hit, this pool only)** — items only:\n\n')
  md.push('| Item | Per-chest % |\n|------|-------------|\n')
  for (const row of rows) {
    if (!row.isItem) continue
    const chestPct = chanceAtLeastOneInPool(row.rollPct / 100, rollInfo) * 100
    md.push(`| ${row.label} | ${formatPct(chestPct, 2)} |\n`)
  }
  md.push('\n')
}

function appendStructure(md, spec) {
  const filePath = path.join(LOOT_DIR, spec.file)
  const table = JSON.parse(fs.readFileSync(filePath, 'utf8'))
  const tableBase = spec.lootTableId.includes('/')
    ? spec.lootTableId.split('/').pop()
    : spec.lootTableId

  md.push(`## ${spec.title}\n\n`)
  md.push(`| Field | Value |\n|-------|-------|\n`)
  md.push(`| Structure id | \`${spec.id}\` |\n`)
  md.push(`| Loot table | \`${spec.lootTableId}\` |\n`)
  md.push(`| Source file | \`${spec.file}\` |\n`)
  md.push(`| Chests | ${spec.chests} |\n`)
  md.push(
    `| Vanilla JSON | [mcasset.cloud](https://mcasset.cloud/1.17.1/data/minecraft/loot_tables/${spec.lootTableId}.json) |\n`,
  )
  if (spec.note) md.push(`| Note | ${spec.note} |\n`)
  md.push('\n')

  table.pools.forEach((pool, i) => appendPool(md, pool, i, tableBase))
  md.push('---\n\n')
}

function appendWorkedExamples(md) {
  md.push('## Worked examples (desert pyramid)\n\n')
  md.push('### Treasure pool (`desert_pyramid_pool_1`)\n\n')
  md.push('- Rolls: **2–4** (uniform)\n')
  md.push('- Total weight: **232** (includes empty weight 15)\n')
  md.push('- `enchanted_golden_apple`: weight **2** → per-roll **0.8621%**; stack **1–1**; max in pool **4**\n')
  md.push('- `diamond`: weight **5** → per-roll **2.1552%**; stack **1–3**; max in pool **12** (4 rolls × 3)\n')
  md.push('- Per-chest % notch apple ≈ **2.55%** (averaged over 2–4 rolls)\n\n')
  md.push('### Multi-item roll budget\n\n')
  md.push('| Request | Min rolls needed | Fits in 4 treasure rolls? |\n')
  md.push('|---------|------------------|-------------------------|\n')
  md.push('| 2 notch apples + 3 diamonds | ceil(2/1)+ceil(3/3)=**3** | Yes |\n')
  md.push('| 4 notch apples + 1 diamond | 4+1=**5** | **No** |\n')
  md.push('| 4 notch apples only | **4** | Yes (uses all rolls) |\n\n')
  md.push(
    'If 4 rolls all pick notch apple, **no other treasure items** can appear in that chest from pool 1.\n\n',
  )
  md.push('### Common pool (`desert_pyramid_pool_2`)\n\n')
  md.push('- Rolls: **4** (fixed)\n')
  md.push('- Independent from treasure pool — always runs after pool 1\n')
  md.push('- `bone` in pool 2: weight 10/50, stack 1–8, max in pool **32**\n\n')
  md.push('---\n\n')
}

function appendFooter(md) {
  md.push('## Shipwreck reminder\n\n')
  md.push(
    'Three separate loot tables. Each shipwreck chest uses **one** table only. All search items must come from the **same** table.\n\n',
  )
  md.push('## Regenerate this file\n\n')
  md.push('```bash\nnode scripts/generate-loot-reference.mjs\n```\n')
}

const md = []
appendHeader(md)
for (const spec of STRUCTURES) appendStructure(md, spec)
appendWorkedExamples(md)
appendFooter(md)

fs.writeFileSync(OUTPUT, md.join(''))
console.log('Wrote', OUTPUT)
