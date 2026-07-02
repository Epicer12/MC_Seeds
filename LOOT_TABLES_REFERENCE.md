# Minecraft Loot Tables Reference (1.17.1)
Human-readable reference for **loot-constrained seed search** in MC Seeds. Generated from vanilla JSON in `mc-seed-platform/libs/loot/`.

Cross-check: [MC Assets 1.17.1](https://mcasset.cloud/1.17.1/data/minecraft/loot_tables/chests/)

---

## How Minecraft applies these tables

| Step | Behavior |
|------|----------|
| 1 | One chest opening runs **all pools** in the loot table **in order**. |
| 2 | Each pool performs **N rolls** (fixed or uniform random min–max). |
| 3 | **Each roll picks exactly one entry** (weighted). Empty entries count. |
| 4 | The pick adds **one stack** with count in **[min stack, max stack]** per roll. |
| 5 | **Rolls in a pool share one budget** — other items in that pool cannot use spent rolls. |
| 6 | **Different pools are independent** (desert pyramid: treasure vs common). |
| 7 | Items are placed into up to **27 chest slots** after all pools finish. |

### Formulas

- **Per-roll %** = `weight / pool_total_weight × 100`
- **Per-chest % (one pool, ≥1 of item)** = `1 − (1 − p_roll)^k` averaged when `k` is uniform
- **Max of one item in one pool** = `max_rolls × max_stack_per_roll` (if every roll hits it at max)
- **Min rolls for multi-item request in one pool** = minimum roll count such that each roll picks one entry and totals meet requirements (validated by `LootPoolFeasibilitySolver`)

### UI rules (loot search picker)

| Rule | Behavior |
|------|----------|
| **Per-item counter** | One row per selected item; **+/−** sets `minCount` (same for stackable and non-stackable) |
| **Pool roll meters** | Shows `minRollsNeeded / maxRolls` per loot pool from JSON |
| **Catalog** | Grouped by pool; add disabled when solver says infeasible |
| **Preview** | Optional chest strip — one slot per item type with total count badge |

---

## Desert pyramid

| Field | Value |
|-------|-------|
| Structure id | `desert_pyramid` |
| Loot table | `chests/desert_pyramid` |
| Source file | `desert_pyramid.json` |
| Chests | 4 |
| Vanilla JSON | [mcasset.cloud](https://mcasset.cloud/1.17.1/data/minecraft/loot_tables/chests/desert_pyramid.json) |

#### Pool: `desert_pyramid_pool_1`

**Rolls**

| Setting | Value |
|---------|-------|
| Roll type | `uniform` |
| **Minimum rolls** | **2** |
| **Maximum rolls** | **4** |
| Pool total weight | 232 |

**Entries** (each roll selects one row)

| Entry | Weight | Per-roll % | Min stack / roll | Max stack / roll | Max in pool* | UI stacks for max |
|-------|--------|------------|------------------|------------------|-------------|-------------------|
| `(empty)` | 15 | 6.4655% | 0 | 0 | — | — |
| `bone` | 25 | 10.7759% | 4 | 6 | 24 | 1 icon/roll, count 1–6 |
| `diamond_horse_armor` | 5 | 2.1552% | 1 | 1 | 4 | up to 4 icons |
| `diamond` | 5 | 2.1552% | 1 | 3 | 12 | 1 icon/roll, count 1–3 |
| `emerald` | 15 | 6.4655% | 1 | 3 | 12 | 1 icon/roll, count 1–3 |
| `enchanted_book` | 20 | 8.6207% | 1 | 1 | 4 | up to 4 icons |
| `enchanted_golden_apple` | 2 | 0.8621% | 1 | 1 | 4 | up to 4 icons |
| `gold_ingot` | 15 | 6.4655% | 2 | 7 | 28 | 1 icon/roll, count 1–7 |
| `golden_apple` | 20 | 8.6207% | 1 | 1 | 4 | up to 4 icons |
| `golden_horse_armor` | 10 | 4.3103% | 1 | 1 | 4 | up to 4 icons |
| `iron_horse_armor` | 15 | 6.4655% | 1 | 1 | 4 | up to 4 icons |
| `iron_ingot` | 15 | 6.4655% | 1 | 5 | 20 | 1 icon/roll, count 1–5 |
| `rotten_flesh` | 25 | 10.7759% | 3 | 7 | 28 | 1 icon/roll, count 1–7 |
| `saddle` | 20 | 8.6207% | 1 | 1 | 4 | up to 4 icons |
| `spider_eye` | 25 | 10.7759% | 1 | 3 | 12 | 1 icon/roll, count 1–3 |

\* *Max in pool* = theoretical max if every roll selected this entry at max stack.

**Per-chest chance (≥1 hit, this pool only)** — items only:

| Item | Per-chest % |
|------|-------------|
| `bone` | 28.66% |
| `diamond_horse_armor` | 6.31% |
| `diamond` | 6.31% |
| `emerald` | 18.05% |
| `enchanted_book` | 23.49% |
| `enchanted_golden_apple` | 2.56% |
| `gold_ingot` | 18.05% |
| `golden_apple` | 23.49% |
| `golden_horse_armor` | 12.32% |
| `iron_horse_armor` | 18.05% |
| `iron_ingot` | 18.05% |
| `rotten_flesh` | 28.66% |
| `saddle` | 23.49% |
| `spider_eye` | 28.66% |

#### Pool: `desert_pyramid_pool_2`

**Rolls**

| Setting | Value |
|---------|-------|
| Roll type | `constant` |
| **Rolls per chest** | **4** (fixed) |
| Pool total weight | 50 |

**Entries** (each roll selects one row)

| Entry | Weight | Per-roll % | Min stack / roll | Max stack / roll | Max in pool* | UI stacks for max |
|-------|--------|------------|------------------|------------------|-------------|-------------------|
| `bone` | 10 | 20.0000% | 1 | 8 | 32 | 1 icon/roll, count 1–8 |
| `gunpowder` | 10 | 20.0000% | 1 | 8 | 32 | 1 icon/roll, count 1–8 |
| `rotten_flesh` | 10 | 20.0000% | 1 | 8 | 32 | 1 icon/roll, count 1–8 |
| `sand` | 10 | 20.0000% | 1 | 8 | 32 | 1 icon/roll, count 1–8 |
| `string` | 10 | 20.0000% | 1 | 8 | 32 | 1 icon/roll, count 1–8 |

\* *Max in pool* = theoretical max if every roll selected this entry at max stack.

**Per-chest chance (≥1 hit, this pool only)** — items only:

| Item | Per-chest % |
|------|-------------|
| `bone` | 59.04% |
| `gunpowder` | 59.04% |
| `rotten_flesh` | 59.04% |
| `sand` | 59.04% |
| `string` | 59.04% |

---

## Shipwreck — supply

| Field | Value |
|-------|-------|
| Structure id | `shipwreck` |
| Loot table | `chests/shipwreck_supply` |
| Source file | `shipwreck_supply.json` |
| Chests | 1 of 3 chest types per shipwreck |
| Vanilla JSON | [mcasset.cloud](https://mcasset.cloud/1.17.1/data/minecraft/loot_tables/chests/shipwreck_supply.json) |

#### Pool: `shipwreck_supply_pool_1`

**Rolls**

| Setting | Value |
|---------|-------|
| Roll type | `uniform` |
| **Minimum rolls** | **3** |
| **Maximum rolls** | **10** |
| Pool total weight | 84 |

**Entries** (each roll selects one row)

| Entry | Weight | Per-roll % | Min stack / roll | Max stack / roll | Max in pool* | UI stacks for max |
|-------|--------|------------|------------------|------------------|-------------|-------------------|
| `bamboo` | 2 | 2.3810% | 1 | 3 | 30 | 1 icon/roll, count 1–3 |
| `carrot` | 7 | 8.3333% | 4 | 8 | 80 | 1 icon/roll, count 1–8 |
| `coal` | 6 | 7.1429% | 2 | 8 | 80 | 1 icon/roll, count 1–8 |
| `gunpowder` | 3 | 3.5714% | 1 | 5 | 50 | 1 icon/roll, count 1–5 |
| `leather_boots` | 3 | 3.5714% | 1 | 1 | 10 | up to 10 icons |
| `leather_chestplate` | 3 | 3.5714% | 1 | 1 | 10 | up to 10 icons |
| `leather_helmet` | 3 | 3.5714% | 1 | 1 | 10 | up to 10 icons |
| `leather_leggings` | 3 | 3.5714% | 1 | 1 | 10 | up to 10 icons |
| `moss_block` | 7 | 8.3333% | 1 | 4 | 40 | 1 icon/roll, count 1–4 |
| `paper` | 8 | 9.5238% | 1 | 12 | 120 | 1 icon/roll, count 1–12 |
| `poisonous_potato` | 7 | 8.3333% | 2 | 6 | 60 | 1 icon/roll, count 1–6 |
| `potato` | 7 | 8.3333% | 2 | 6 | 60 | 1 icon/roll, count 1–6 |
| `pumpkin` | 2 | 2.3810% | 1 | 3 | 30 | 1 icon/roll, count 1–3 |
| `rotten_flesh` | 5 | 5.9524% | 5 | 24 | 240 | 1 icon/roll, count 1–24 |
| `suspicious_stew` (random stew effect) | 10 | 11.9048% | 1 | 1 | 10 | up to 10 icons |
| `tnt` | 1 | 1.1905% | 1 | 2 | 20 | 1 icon/roll, count 1–2 |
| `wheat` | 7 | 8.3333% | 8 | 21 | 210 | 1 icon/roll, count 1–21 |

\* *Max in pool* = theoretical max if every roll selected this entry at max stack.

**Per-chest chance (≥1 hit, this pool only)** — items only:

| Item | Per-chest % |
|------|-------------|
| `bamboo` | 14.37% |
| `carrot` | 42.06% |
| `coal` | 37.33% |
| `gunpowder` | 20.78% |
| `leather_boots` | 20.78% |
| `leather_chestplate` | 20.78% |
| `leather_helmet` | 20.78% |
| `leather_leggings` | 20.78% |
| `moss_block` | 42.06% |
| `paper` | 46.44% |
| `poisonous_potato` | 42.06% |
| `potato` | 42.06% |
| `pumpkin` | 14.37% |
| `rotten_flesh` | 32.23% |
| `suspicious_stew` (random stew effect) | 54.25% |
| `tnt` | 7.45% |
| `wheat` | 42.06% |

---

## Shipwreck — treasure

| Field | Value |
|-------|-------|
| Structure id | `shipwreck` |
| Loot table | `chests/shipwreck_treasure` |
| Source file | `shipwreck_treasure.json` |
| Chests | 1 of 3 chest types per shipwreck |
| Vanilla JSON | [mcasset.cloud](https://mcasset.cloud/1.17.1/data/minecraft/loot_tables/chests/shipwreck_treasure.json) |

#### Pool: `shipwreck_treasure_pool_1`

**Rolls**

| Setting | Value |
|---------|-------|
| Roll type | `uniform` |
| **Minimum rolls** | **3** |
| **Maximum rolls** | **6** |
| Pool total weight | 150 |

**Entries** (each roll selects one row)

| Entry | Weight | Per-roll % | Min stack / roll | Max stack / roll | Max in pool* | UI stacks for max |
|-------|--------|------------|------------------|------------------|-------------|-------------------|
| `diamond` | 5 | 3.3333% | 1 | 1 | 6 | up to 6 icons |
| `emerald` | 40 | 26.6667% | 1 | 5 | 30 | 1 icon/roll, count 1–5 |
| `experience_bottle` | 5 | 3.3333% | 1 | 1 | 6 | up to 6 icons |
| `gold_ingot` | 10 | 6.6667% | 1 | 5 | 30 | 1 icon/roll, count 1–5 |
| `iron_ingot` | 90 | 60.0000% | 1 | 5 | 30 | 1 icon/roll, count 1–5 |

\* *Max in pool* = theoretical max if every roll selected this entry at max stack.

**Per-chest chance (≥1 hit, this pool only)** — items only:

| Item | Per-chest % |
|------|-------------|
| `diamond` | 14.09% |
| `emerald` | 73.72% |
| `experience_bottle` | 14.09% |
| `gold_ingot` | 26.47% |
| `iron_ingot` | 97.40% |

#### Pool: `shipwreck_treasure_pool_2`

**Rolls**

| Setting | Value |
|---------|-------|
| Roll type | `uniform` |
| **Minimum rolls** | **2** |
| **Maximum rolls** | **5** |
| Pool total weight | 80 |

**Entries** (each roll selects one row)

| Entry | Weight | Per-roll % | Min stack / roll | Max stack / roll | Max in pool* | UI stacks for max |
|-------|--------|------------|------------------|------------------|-------------|-------------------|
| `gold_nugget` | 10 | 12.5000% | 1 | 10 | 50 | 1 icon/roll, count 1–10 |
| `iron_nugget` | 50 | 62.5000% | 1 | 10 | 50 | 1 icon/roll, count 1–10 |
| `lapis_lazuli` | 20 | 25.0000% | 1 | 10 | 50 | 1 icon/roll, count 1–10 |

\* *Max in pool* = theoretical max if every roll selected this entry at max stack.

**Per-chest chance (≥1 hit, this pool only)** — items only:

| Item | Per-chest % |
|------|-------------|
| `gold_nugget` | 36.63% |
| `iron_nugget` | 94.49% |
| `lapis_lazuli` | 61.55% |

---

## Shipwreck — map

| Field | Value |
|-------|-------|
| Structure id | `shipwreck` |
| Loot table | `chests/shipwreck_map` |
| Source file | `shipwreck_map.json` |
| Chests | 1 of 3 chest types per shipwreck |
| Vanilla JSON | [mcasset.cloud](https://mcasset.cloud/1.17.1/data/minecraft/loot_tables/chests/shipwreck_map.json) |

#### Pool: `shipwreck_map_pool_1`

**Rolls**

| Setting | Value |
|---------|-------|
| Roll type | `constant` |
| **Rolls per chest** | **1** (fixed) |
| Pool total weight | 1 |

**Entries** (each roll selects one row)

| Entry | Weight | Per-roll % | Min stack / roll | Max stack / roll | Max in pool* | UI stacks for max |
|-------|--------|------------|------------------|------------------|-------------|-------------------|
| `buried_treasure_map` | 1 | 100.0000% | 1 | 1 | 1 | up to 1 icons |

\* *Max in pool* = theoretical max if every roll selected this entry at max stack.

**Per-chest chance (≥1 hit, this pool only)** — items only:

| Item | Per-chest % |
|------|-------------|
| `buried_treasure_map` | 100.00% |

#### Pool: `shipwreck_map_pool_2`

**Rolls**

| Setting | Value |
|---------|-------|
| Roll type | `constant` |
| **Rolls per chest** | **3** (fixed) |
| Pool total weight | 38 |

**Entries** (each roll selects one row)

| Entry | Weight | Per-roll % | Min stack / roll | Max stack / roll | Max in pool* | UI stacks for max |
|-------|--------|------------|------------------|------------------|-------------|-------------------|
| `book` | 5 | 13.1579% | 1 | 5 | 15 | 1 icon/roll, count 1–5 |
| `clock` | 1 | 2.6316% | 1 | 1 | 3 | up to 3 icons |
| `compass` | 1 | 2.6316% | 1 | 1 | 3 | up to 3 icons |
| `feather` | 10 | 26.3158% | 1 | 5 | 15 | 1 icon/roll, count 1–5 |
| `map` | 1 | 2.6316% | 1 | 1 | 3 | up to 3 icons |
| `paper` | 20 | 52.6316% | 1 | 10 | 30 | 1 icon/roll, count 1–10 |

\* *Max in pool* = theoretical max if every roll selected this entry at max stack.

**Per-chest chance (≥1 hit, this pool only)** — items only:

| Item | Per-chest % |
|------|-------------|
| `book` | 34.51% |
| `clock` | 7.69% |
| `compass` | 7.69% |
| `feather` | 59.99% |
| `map` | 7.69% |
| `paper` | 89.37% |

---

## Buried treasure

| Field | Value |
|-------|-------|
| Structure id | `buried_treasure` |
| Loot table | `chests/buried_treasure` |
| Source file | `buried_treasure.json` |
| Chests | 1 |
| Vanilla JSON | [mcasset.cloud](https://mcasset.cloud/1.17.1/data/minecraft/loot_tables/chests/buried_treasure.json) |

#### Pool: `buried_treasure_pool_1`

**Rolls**

| Setting | Value |
|---------|-------|
| Roll type | `constant` |
| **Rolls per chest** | **1** (fixed) |
| Pool total weight | 1 |

**Entries** (each roll selects one row)

| Entry | Weight | Per-roll % | Min stack / roll | Max stack / roll | Max in pool* | UI stacks for max |
|-------|--------|------------|------------------|------------------|-------------|-------------------|
| `heart_of_the_sea` | 1 | 100.0000% | 1 | 1 | 1 | up to 1 icons |

\* *Max in pool* = theoretical max if every roll selected this entry at max stack.

**Per-chest chance (≥1 hit, this pool only)** — items only:

| Item | Per-chest % |
|------|-------------|
| `heart_of_the_sea` | 100.00% |

#### Pool: `buried_treasure_pool_2`

**Rolls**

| Setting | Value |
|---------|-------|
| Roll type | `uniform` |
| **Minimum rolls** | **5** |
| **Maximum rolls** | **8** |
| Pool total weight | 35 |

**Entries** (each roll selects one row)

| Entry | Weight | Per-roll % | Min stack / roll | Max stack / roll | Max in pool* | UI stacks for max |
|-------|--------|------------|------------------|------------------|-------------|-------------------|
| `gold_ingot` | 10 | 28.5714% | 1 | 4 | 32 | 1 icon/roll, count 1–4 |
| `iron_ingot` | 20 | 57.1429% | 1 | 4 | 32 | 1 icon/roll, count 1–4 |
| `tnt` | 5 | 14.2857% | 1 | 2 | 16 | 1 icon/roll, count 1–2 |

\* *Max in pool* = theoretical max if every roll selected this entry at max stack.

**Per-chest chance (≥1 hit, this pool only)** — items only:

| Item | Per-chest % |
|------|-------------|
| `gold_ingot` | 87.97% |
| `iron_ingot` | 99.39% |
| `tnt` | 62.74% |

#### Pool: `buried_treasure_pool_3`

**Rolls**

| Setting | Value |
|---------|-------|
| Roll type | `uniform` |
| **Minimum rolls** | **1** |
| **Maximum rolls** | **3** |
| Pool total weight | 15 |

**Entries** (each roll selects one row)

| Entry | Weight | Per-roll % | Min stack / roll | Max stack / roll | Max in pool* | UI stacks for max |
|-------|--------|------------|------------------|------------------|-------------|-------------------|
| `diamond` | 5 | 33.3333% | 1 | 2 | 6 | 1 icon/roll, count 1–2 |
| `emerald` | 5 | 33.3333% | 4 | 8 | 24 | 1 icon/roll, count 1–8 |
| `prismarine_crystals` | 5 | 33.3333% | 1 | 5 | 15 | 1 icon/roll, count 1–5 |

\* *Max in pool* = theoretical max if every roll selected this entry at max stack.

**Per-chest chance (≥1 hit, this pool only)** — items only:

| Item | Per-chest % |
|------|-------------|
| `diamond` | 53.09% |
| `emerald` | 53.09% |
| `prismarine_crystals` | 53.09% |

#### Pool: `buried_treasure_pool_4`

**Rolls**

| Setting | Value |
|---------|-------|
| Roll type | `uniform` |
| **Minimum rolls** | **0** |
| **Maximum rolls** | **1** |
| Pool total weight | 2 |

**Entries** (each roll selects one row)

| Entry | Weight | Per-roll % | Min stack / roll | Max stack / roll | Max in pool* | UI stacks for max |
|-------|--------|------------|------------------|------------------|-------------|-------------------|
| `iron_sword` | 1 | 50.0000% | 1 | 1 | 1 | up to 1 icons |
| `leather_chestplate` | 1 | 50.0000% | 1 | 1 | 1 | up to 1 icons |

\* *Max in pool* = theoretical max if every roll selected this entry at max stack.

**Per-chest chance (≥1 hit, this pool only)** — items only:

| Item | Per-chest % |
|------|-------------|
| `iron_sword` | 25.00% |
| `leather_chestplate` | 25.00% |

#### Pool: `buried_treasure_pool_5`

**Rolls**

| Setting | Value |
|---------|-------|
| Roll type | `constant` |
| **Rolls per chest** | **2** (fixed) |
| Pool total weight | 2 |

**Entries** (each roll selects one row)

| Entry | Weight | Per-roll % | Min stack / roll | Max stack / roll | Max in pool* | UI stacks for max |
|-------|--------|------------|------------------|------------------|-------------|-------------------|
| `cooked_cod` | 1 | 50.0000% | 2 | 4 | 8 | 1 icon/roll, count 1–4 |
| `cooked_salmon` | 1 | 50.0000% | 2 | 4 | 8 | 1 icon/roll, count 1–4 |

\* *Max in pool* = theoretical max if every roll selected this entry at max stack.

**Per-chest chance (≥1 hit, this pool only)** — items only:

| Item | Per-chest % |
|------|-------------|
| `cooked_cod` | 75.00% |
| `cooked_salmon` | 75.00% |

---

## End city

| Field | Value |
|-------|-------|
| Structure id | `end_city` |
| Loot table | `chests/end_city_treasure` |
| Source file | `end_city_treasure.json` |
| Chests | 8 |
| Vanilla JSON | [mcasset.cloud](https://mcasset.cloud/1.17.1/data/minecraft/loot_tables/chests/end_city_treasure.json) |

#### Pool: `end_city_treasure_pool_1`

**Rolls**

| Setting | Value |
|---------|-------|
| Roll type | `uniform` |
| **Minimum rolls** | **2** |
| **Maximum rolls** | **6** |
| Pool total weight | 85 |

**Entries** (each roll selects one row)

| Entry | Weight | Per-roll % | Min stack / roll | Max stack / roll | Max in pool* | UI stacks for max |
|-------|--------|------------|------------------|------------------|-------------|-------------------|
| `beetroot_seeds` | 5 | 5.8824% | 1 | 10 | 60 | 1 icon/roll, count 1–10 |
| `diamond_boots` | 3 | 3.5294% | 1 | 1 | 6 | up to 6 icons |
| `diamond_chestplate` | 3 | 3.5294% | 1 | 1 | 6 | up to 6 icons |
| `diamond_helmet` | 3 | 3.5294% | 1 | 1 | 6 | up to 6 icons |
| `diamond_horse_armor` | 1 | 1.1765% | 1 | 1 | 6 | up to 6 icons |
| `diamond_leggings` | 3 | 3.5294% | 1 | 1 | 6 | up to 6 icons |
| `diamond_pickaxe` | 3 | 3.5294% | 1 | 1 | 6 | up to 6 icons |
| `diamond_shovel` | 3 | 3.5294% | 1 | 1 | 6 | up to 6 icons |
| `diamond_sword` | 3 | 3.5294% | 1 | 1 | 6 | up to 6 icons |
| `diamond` | 5 | 5.8824% | 2 | 7 | 42 | 1 icon/roll, count 1–7 |
| `emerald` | 2 | 2.3529% | 2 | 6 | 36 | 1 icon/roll, count 1–6 |
| `gold_ingot` | 15 | 17.6471% | 2 | 7 | 42 | 1 icon/roll, count 1–7 |
| `golden_horse_armor` | 1 | 1.1765% | 1 | 1 | 6 | up to 6 icons |
| `iron_boots` | 3 | 3.5294% | 1 | 1 | 6 | up to 6 icons |
| `iron_chestplate` | 3 | 3.5294% | 1 | 1 | 6 | up to 6 icons |
| `iron_helmet` | 3 | 3.5294% | 1 | 1 | 6 | up to 6 icons |
| `iron_horse_armor` | 1 | 1.1765% | 1 | 1 | 6 | up to 6 icons |
| `iron_ingot` | 10 | 11.7647% | 4 | 8 | 48 | 1 icon/roll, count 1–8 |
| `iron_leggings` | 3 | 3.5294% | 1 | 1 | 6 | up to 6 icons |
| `iron_pickaxe` | 3 | 3.5294% | 1 | 1 | 6 | up to 6 icons |
| `iron_shovel` | 3 | 3.5294% | 1 | 1 | 6 | up to 6 icons |
| `iron_sword` | 3 | 3.5294% | 1 | 1 | 6 | up to 6 icons |
| `saddle` | 3 | 3.5294% | 1 | 1 | 6 | up to 6 icons |

\* *Max in pool* = theoretical max if every roll selected this entry at max stack.

**Per-chest chance (≥1 hit, this pool only)** — items only:

| Item | Per-chest % |
|------|-------------|
| `beetroot_seeds` | 21.24% |
| `diamond_boots` | 13.28% |
| `diamond_chestplate` | 13.28% |
| `diamond_helmet` | 13.28% |
| `diamond_horse_armor` | 4.61% |
| `diamond_leggings` | 13.28% |
| `diamond_pickaxe` | 13.28% |
| `diamond_shovel` | 13.28% |
| `diamond_sword` | 13.28% |
| `diamond` | 21.24% |
| `emerald` | 9.03% |
| `gold_ingot` | 52.25% |
| `golden_horse_armor` | 4.61% |
| `iron_boots` | 13.28% |
| `iron_chestplate` | 13.28% |
| `iron_helmet` | 13.28% |
| `iron_horse_armor` | 4.61% |
| `iron_ingot` | 38.43% |
| `iron_leggings` | 13.28% |
| `iron_pickaxe` | 13.28% |
| `iron_shovel` | 13.28% |
| `iron_sword` | 13.28% |
| `saddle` | 13.28% |

---

## Ruined portal

| Field | Value |
|-------|-------|
| Structure id | `ruined_portal` |
| Loot table | `chests/ruined_portal` |
| Source file | `ruined_portal.json` |
| Chests | 1 |
| Vanilla JSON | [mcasset.cloud](https://mcasset.cloud/1.17.1/data/minecraft/loot_tables/chests/ruined_portal.json) |
| Note | Same table for ruined_portal and ruined_portal_nether |

#### Pool: `ruined_portal_pool_1`

**Rolls**

| Setting | Value |
|---------|-------|
| Roll type | `uniform` |
| **Minimum rolls** | **4** |
| **Maximum rolls** | **8** |
| Pool total weight | 398 |

**Entries** (each roll selects one row)

| Entry | Weight | Per-roll % | Min stack / roll | Max stack / roll | Max in pool* | UI stacks for max |
|-------|--------|------------|------------------|------------------|-------------|-------------------|
| `bell` | 1 | 0.2513% | 1 | 1 | 8 | up to 8 icons |
| `clock` | 5 | 1.2563% | 1 | 1 | 8 | up to 8 icons |
| `enchanted_golden_apple` | 1 | 0.2513% | 1 | 1 | 8 | up to 8 icons |
| `fire_charge` | 40 | 10.0503% | 1 | 1 | 8 | up to 8 icons |
| `flint_and_steel` | 40 | 10.0503% | 1 | 1 | 8 | up to 8 icons |
| `flint` | 40 | 10.0503% | 1 | 4 | 32 | 1 icon/roll, count 1–4 |
| `glistering_melon_slice` | 5 | 1.2563% | 4 | 12 | 96 | 1 icon/roll, count 1–12 |
| `gold_block` | 1 | 0.2513% | 1 | 2 | 16 | 1 icon/roll, count 1–2 |
| `gold_ingot` | 5 | 1.2563% | 2 | 8 | 64 | 1 icon/roll, count 1–8 |
| `gold_nugget` | 15 | 3.7688% | 4 | 24 | 192 | 1 icon/roll, count 1–24 |
| `golden_apple` | 15 | 3.7688% | 1 | 1 | 8 | up to 8 icons |
| `golden_axe` | 15 | 3.7688% | 1 | 1 | 8 | up to 8 icons |
| `golden_boots` | 15 | 3.7688% | 1 | 1 | 8 | up to 8 icons |
| `golden_carrot` | 5 | 1.2563% | 4 | 12 | 96 | 1 icon/roll, count 1–12 |
| `golden_chestplate` | 15 | 3.7688% | 1 | 1 | 8 | up to 8 icons |
| `golden_helmet` | 15 | 3.7688% | 1 | 1 | 8 | up to 8 icons |
| `golden_hoe` | 15 | 3.7688% | 1 | 1 | 8 | up to 8 icons |
| `golden_horse_armor` | 5 | 1.2563% | 1 | 1 | 8 | up to 8 icons |
| `golden_leggings` | 15 | 3.7688% | 1 | 1 | 8 | up to 8 icons |
| `golden_pickaxe` | 15 | 3.7688% | 1 | 1 | 8 | up to 8 icons |
| `golden_shovel` | 15 | 3.7688% | 1 | 1 | 8 | up to 8 icons |
| `golden_sword` | 15 | 3.7688% | 1 | 1 | 8 | up to 8 icons |
| `iron_nugget` | 40 | 10.0503% | 9 | 18 | 144 | 1 icon/roll, count 1–18 |
| `light_weighted_pressure_plate` | 5 | 1.2563% | 1 | 1 | 8 | up to 8 icons |
| `obsidian` | 40 | 10.0503% | 1 | 2 | 16 | 1 icon/roll, count 1–2 |

\* *Max in pool* = theoretical max if every roll selected this entry at max stack.

**Per-chest chance (≥1 hit, this pool only)** — items only:

| Item | Per-chest % |
|------|-------------|
| `bell` | 1.50% |
| `clock` | 7.29% |
| `enchanted_golden_apple` | 1.50% |
| `fire_charge` | 46.44% |
| `flint_and_steel` | 46.44% |
| `flint` | 46.44% |
| `glistering_melon_slice` | 7.29% |
| `gold_block` | 1.50% |
| `gold_ingot` | 7.29% |
| `gold_nugget` | 20.47% |
| `golden_apple` | 20.47% |
| `golden_axe` | 20.47% |
| `golden_boots` | 20.47% |
| `golden_carrot` | 7.29% |
| `golden_chestplate` | 20.47% |
| `golden_helmet` | 20.47% |
| `golden_hoe` | 20.47% |
| `golden_horse_armor` | 7.29% |
| `golden_leggings` | 20.47% |
| `golden_pickaxe` | 20.47% |
| `golden_shovel` | 20.47% |
| `golden_sword` | 20.47% |
| `iron_nugget` | 46.44% |
| `light_weighted_pressure_plate` | 7.29% |
| `obsidian` | 46.44% |

---

## Worked examples (desert pyramid)

### Treasure pool (`desert_pyramid_pool_1`)

- Rolls: **2–4** (uniform)
- Total weight: **232** (includes empty weight 15)
- `enchanted_golden_apple`: weight **2** → per-roll **0.8621%**; stack **1–1**; max in pool **4**
- `diamond`: weight **5** → per-roll **2.1552%**; stack **1–3**; max in pool **12** (4 rolls × 3)
- Per-chest % notch apple ≈ **2.55%** (averaged over 2–4 rolls)

### Multi-item roll budget

| Request | Min rolls needed | Fits in 4 treasure rolls? |
|---------|------------------|-------------------------|
| 2 notch apples + 3 diamonds | ceil(2/1)+ceil(3/3)=**3** | Yes |
| 4 notch apples + 1 diamond | 4+1=**5** | **No** |
| 4 notch apples only | **4** | Yes (uses all rolls) |

If 4 rolls all pick notch apple, **no other treasure items** can appear in that chest from pool 1.

### Common pool (`desert_pyramid_pool_2`)

- Rolls: **4** (fixed)
- Independent from treasure pool — always runs after pool 1
- `bone` in pool 2: weight 10/50, stack 1–8, max in pool **32**

---

## Shipwreck reminder

Three separate loot tables. Each shipwreck chest uses **one** table only. All search items must come from the **same** table.

## Regenerate this file

```bash
node scripts/generate-loot-reference.mjs
```
