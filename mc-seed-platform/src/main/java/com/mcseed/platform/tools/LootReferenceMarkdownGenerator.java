package com.mcseed.platform.tools;

import com.mcseed.platform.model.StructureType;
import com.mcseed.platform.worldgen.LootItemResolver;
import com.mcseed.platform.worldgen.LootProbabilityCalculator;
import com.mcseed.platform.worldgen.StructureLootRegistry;
import com.seedfinding.mcfeature.loot.LootPool;
import com.seedfinding.mcfeature.loot.LootTable;
import com.seedfinding.mcfeature.loot.entry.EmptyEntry;
import com.seedfinding.mcfeature.loot.entry.ItemEntry;
import com.seedfinding.mcfeature.loot.entry.LootEntry;
import com.seedfinding.mcfeature.loot.function.LootFunction;
import com.seedfinding.mcfeature.loot.function.SetCountFunction;
import com.seedfinding.mcfeature.loot.roll.ConstantRoll;
import com.seedfinding.mcfeature.loot.roll.LootRoll;
import com.seedfinding.mcfeature.loot.roll.UniformRoll;
import com.seedfinding.mccore.version.MCVersion;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Generates LOOT_TABLES_REFERENCE.md from embedded MCLootTables (mc_feature 1.17.1).
 */
public final class LootReferenceMarkdownGenerator {

    private record CountRange(int min, int max) {}

    private record DisplayEntry(
            String label,
            int weight,
            double rollPercent,
            int minStack,
            int maxStack,
            String maxInPoolNote
    ) {}

    private LootReferenceMarkdownGenerator() {}

    public static void main(String[] args) throws IOException {
        MCVersion version = MCVersion.fromString("1.17.1");
        Path output = Path.of(args.length > 0 ? args[0] : "LOOT_TABLES_REFERENCE.md");

        StringBuilder md = new StringBuilder();
        appendHeader(md);

        List<StructureType> structures = StructureLootRegistry.lootSearchStructures().stream()
                .sorted(Comparator.comparing(StructureType::id))
                .toList();

        for (StructureType structure : structures) {
            appendStructure(md, structure, version);
        }

        appendFooter(md);
        java.nio.file.Files.writeString(output, md);
        System.out.println("Wrote " + output.toAbsolutePath());
    }

    private static void appendHeader(StringBuilder md) {
        md.append("# Minecraft Loot Tables Reference (1.17.1)\n\n");
        md.append("Reference document for **loot-constrained seed search** in MC Seeds. ");
        md.append("Data is extracted from **SeedFinding `mc_feature` / `MCLootTables`** (same source as the running app).\n\n");
        md.append("Cross-check vanilla JSON: [MC Assets 1.17.1 loot tables](https://mcasset.cloud/1.17.1/data/minecraft/loot_tables/)\n\n");
        md.append("---\n\n");
        md.append("## How Minecraft applies these tables\n\n");
        md.append("| Step | Behavior |\n|------|----------|\n");
        md.append("| 1 | One chest opening runs **all pools** in the loot table **in list order**. |\n");
        md.append("| 2 | Each pool rolls **N times** (N = fixed constant, or uniform random between min and max). |\n");
        md.append("| 3 | **Each roll selects exactly one entry** from that pool (weighted). Empty entries count. |\n");
        md.append("| 4 | The selected entry adds **one stack** with count in **[min stack, max stack]** (from `set_count`). |\n");
        md.append("| 5 | **All rolls in a pool share the same roll budget.** Other treasure items cannot use rolls already consumed. |\n");
        md.append("| 6 | **Separate pools do not share rolls** (desert pyramid: treasure pool vs common pool). |\n");
        md.append("| 7 | After all pools finish, items are placed into chest slots (27 slots); slot shuffle is separate from roll logic. |\n\n");
        md.append("### Formulas used in this document\n\n");
        md.append("- **Per-roll probability** = `entry_weight / pool_total_weight` (includes empty entry weights).\n");
        md.append("- **Per-chest probability (one pool, ≥1 of item)** = `1 − (1 − p_roll)^k` averaged over roll count `k` when uniform.\n");
        md.append("- **Theoretical max of one item in one pool** = `max_rolls × max_stack_per_roll` (only if every roll hits that item).\n");
        md.append("- **Minimum rolls for a multi-item request in one pool** = Σ `ceil(needed / max_stack_per_roll)` per exclusive item.\n\n");
        md.append("### UI / stacking rules (for chest picker)\n\n");
        md.append("| max_stack_per_roll | How to show `minCount` in UI |\n|--------------------|------------------------------|\n");
        md.append("| **1** (notch apple, saddle, horse armor, …) | **One icon per unit** — 4 apples = **4 separate stacks**, not one icon with \"×4\". |\n");
        md.append("| **> 1** (diamond 1–3, bone 1–8, …) | One stack icon with count 1…max per roll; multiple rolls may add more stacks or merge if stackable. |\n\n");
        md.append("---\n\n");
    }

    private static void appendStructure(StringBuilder md, StructureType structure, MCVersion version) {
        List<StructureLootRegistry.LootTableDef> tables = StructureLootRegistry.tablesFor(structure);
        int chestCount = StructureLootRegistry.chestCount(structure);

        md.append("## ").append(titleCase(structure.id().replace('_', ' ')));
        md.append(" (`").append(structure.id()).append("`)\n\n");
        md.append("| Field | Value |\n|-------|-------|\n");
        md.append("| Chests per structure | ").append(chestCount).append(" |\n");
        md.append("| Loot tables | ").append(tables.size()).append(" |\n\n");

        for (StructureLootRegistry.LootTableDef def : tables) {
            LootTable table = def.supplier().get().apply(version);
            appendLootTable(md, def.lootTableId(), def.chestCount(), table, version);
        }
        md.append("---\n\n");
    }

    private static void appendLootTable(
            StringBuilder md,
            String lootTableId,
            int chestCountForTable,
            LootTable table,
            MCVersion version
    ) {
        String refUrl = StructureLootRegistry.mcAssetReferenceUrl(lootTableId, version);
        md.append("### Loot table: `").append(lootTableId).append("`\n\n");
        md.append("| Field | Value |\n|-------|-------|\n");
        md.append("| Chests using this table | ").append(chestCountForTable).append(" (shipwreck: each chest uses one table type) |\n");
        md.append("| Vanilla JSON | [mcasset.cloud](").append(refUrl).append(") |\n\n");

        if (table.lootPools == null || table.lootPools.length == 0) {
            md.append("*No pools in table.*\n\n");
            return;
        }

        int poolIndex = 0;
        for (LootPool pool : table.lootPools) {
            pool.apply(version);
            String poolName = poolNameFor(lootTableId, poolIndex++);
            appendPool(md, poolName, pool, version);
        }
    }

    private static void appendPool(StringBuilder md, String poolName, LootPool pool, MCVersion version) {
        RollInfo rolls = rollInfo(pool.rolls);
        int poolTotalWeight = totalPoolWeight(pool, version);
        int maxRolls = rolls.maxRolls();

        md.append("#### Pool: `").append(poolName).append("`\n\n");
        md.append("**Rolls**\n\n");
        md.append("| Setting | Value |\n|---------|-------|\n");
        md.append("| Type | `").append(rolls.typeLabel()).append("` |\n");
        if (rolls.uniform()) {
            md.append("| Minimum rolls | **").append(rolls.min()).append("** |\n");
            md.append("| Maximum rolls | **").append(rolls.max()).append("** |\n");
        } else {
            md.append("| Rolls per chest | **").append(rolls.constant()).append("** (fixed) |\n");
        }
        md.append("| Pool total weight | ").append(poolTotalWeight).append(" |\n\n");

        List<DisplayEntry> entries = buildDisplayEntries(pool, version, poolTotalWeight, maxRolls, rolls);
        entries.sort(Comparator.comparing(DisplayEntry::label));

        md.append("**Entries** (each roll picks one row)\n\n");
        md.append("| Entry | Weight | Per-roll % | Min stack / roll | Max stack / roll | Max in pool* |\n");
        md.append("|-------|--------|------------|------------------|------------------|-------------|\n");
        for (DisplayEntry entry : entries) {
            md.append("| ").append(entry.label()).append(" | ");
            md.append(entry.weight()).append(" | ");
            md.append(String.format(Locale.US, "%.4f%%", entry.rollPercent())).append(" | ");
            md.append(entry.minStack()).append(" | ");
            md.append(entry.maxStack()).append(" | ");
            md.append(entry.maxInPoolNote()).append(" |\n");
        }
        md.append("\n\\* *Max in pool* = theoretical max if **every** roll in this pool selected this entry at max stack.\n\n");

        md.append("**Per-chest chance (≥1 hit, this pool only)** — item entries only:\n\n");
        md.append("| Item | Per-chest % |\n|------|-------------|\n");
        for (DisplayEntry entry : entries) {
            if (entry.label().startsWith("`") && !entry.label().contains("empty")) {
                double pRoll = entry.rollPercent() / 100.0;
                double chestPct = LootProbabilityCalculator.chanceAtLeastOneInPool(pRoll, rolls.rollCatalog()) * 100.0;
                md.append("| ").append(entry.label()).append(" | ");
                md.append(String.format(Locale.US, "%.2f%%", chestPct)).append(" |\n");
            }
        }
        md.append("\n");
    }

    private static List<DisplayEntry> buildDisplayEntries(
            LootPool pool,
            MCVersion version,
            int poolTotalWeight,
            int maxRolls,
            RollInfo rolls
    ) {
        List<DisplayEntry> rows = new ArrayList<>();
        if (pool.lootEntries == null) {
            return rows;
        }
        for (LootEntry entry : pool.lootEntries) {
            if (!entry.existsIn(version)) {
                continue;
            }
            entry.apply(version);
            double rollPct = LootProbabilityCalculator.rollChancePercent(entry.weight, poolTotalWeight);

            if (entry instanceof EmptyEntry) {
                rows.add(new DisplayEntry(
                        "`(empty)` — no item this roll",
                        entry.weight,
                        rollPct,
                        0,
                        0,
                        "—"
                ));
                continue;
            }
            if (!(entry instanceof ItemEntry itemEntry)) {
                rows.add(new DisplayEntry(
                        "`(unknown entry type)`",
                        entry.weight,
                        rollPct,
                        0,
                        0,
                        "—"
                ));
                continue;
            }

            CountRange range = countRange(entry);
            String itemId = LootItemResolver.itemId(itemEntry.item);
            String maxNote = range.max() > 0 ? String.valueOf(maxRolls * range.max()) : "—";
            rows.add(new DisplayEntry(
                    "`" + itemId + "`",
                    entry.weight,
                    rollPct,
                    range.min(),
                    range.max(),
                    maxNote
            ));
        }
        return rows;
    }

    private static void appendFooter(StringBuilder md) {
        md.append("## Structures without loot search (1.17.1 stack)\n\n");
        md.append("These structures are searchable for **placement** but have no `ILoot` chest simulation in this project:\n\n");
        md.append("jungle pyramid, swamp hut, ocean monument, woodland mansion, pillager outpost, igloo, ");
        md.append("ocean ruin, village, mineshaft, stronghold, bastion remnant, fortress, nether fossil.\n\n");
        md.append("## Shipwreck reminder\n\n");
        md.append("Three loot tables — **supply**, **treasure**, **map** — each chest uses **one** table. ");
        md.append("All requested items must come from the **same** table.\n\n");
        md.append("## Generator\n\n");
        md.append("```bash\n");
        md.append("cd mc-seed-platform\n");
        md.append("mvn -q compile exec:java ");
        md.append("-Dexec.mainClass=com.mcseed.platform.tools.LootReferenceMarkdownGenerator ");
        md.append("-Dexec.args=\"../LOOT_TABLES_REFERENCE.md\"\n");
        md.append("```\n");
    }

    private static String poolNameFor(String lootTableId, int index) {
        String base = lootTableId.contains("/")
                ? lootTableId.substring(lootTableId.lastIndexOf('/') + 1)
                : lootTableId;
        return base + "_pool_" + (index + 1);
    }

    private static int totalPoolWeight(LootPool pool, MCVersion version) {
        if (pool.lootEntries == null) {
            return 0;
        }
        int total = 0;
        for (LootEntry entry : pool.lootEntries) {
            if (!entry.existsIn(version)) {
                continue;
            }
            entry.apply(version);
            total += entry.weight;
        }
        return total;
    }

    private static CountRange countRange(LootEntry entry) {
        int min = 1;
        int max = 1;
        if (entry.combinedLootFunction instanceof SetCountFunction setCount) {
            CountRange fromRoll = fromRoll(rollsOf(setCount));
            min = fromRoll.min();
            max = fromRoll.max();
        } else if (entry.lootFunctions != null) {
            for (LootFunction function : entry.lootFunctions) {
                if (function instanceof SetCountFunction setCount) {
                    CountRange fromRoll = fromRoll(rollsOf(setCount));
                    min = fromRoll.min();
                    max = fromRoll.max();
                }
            }
        }
        return new CountRange(min, max);
    }

    private static CountRange fromRoll(LootRoll roll) {
        if (roll instanceof UniformRoll uniform) {
            return new CountRange(uniform.min, uniform.max);
        }
        if (roll instanceof ConstantRoll constant) {
            return new CountRange(constant.value, constant.value);
        }
        return new CountRange(1, 1);
    }

    private static LootRoll rollsOf(SetCountFunction function) {
        try {
            Field field = SetCountFunction.class.getDeclaredField("rolls");
            field.setAccessible(true);
            return (LootRoll) field.get(function);
        } catch (ReflectiveOperationException ex) {
            return new ConstantRoll(1);
        }
    }

    private static RollInfo rollInfo(LootRoll roll) {
        if (roll instanceof UniformRoll uniform) {
            return new RollInfo(
                    "uniform",
                    true,
                    uniform.min,
                    uniform.max,
                    0,
                    LootProbabilityCalculator.maxRolls(new com.mcseed.platform.model.RollCatalog(
                            "uniform", uniform.min, uniform.max, null))
            );
        }
        if (roll instanceof ConstantRoll constant) {
            return new RollInfo(
                    "constant",
                    false,
                    0,
                    0,
                    constant.value,
                    constant.value
            );
        }
        return new RollInfo("unknown", false, 0, 0, 0, 0);
    }

    private record RollInfo(
            String typeLabel,
            boolean uniform,
            int min,
            int max,
            int constant,
            int maxRolls
    ) {
        com.mcseed.platform.model.RollCatalog rollCatalog() {
            if (uniform) {
                return new com.mcseed.platform.model.RollCatalog("uniform", min, max, null);
            }
            return new com.mcseed.platform.model.RollCatalog("constant", null, null, constant);
        }
    }

    private static String titleCase(String text) {
        if (text.isEmpty()) {
            return text;
        }
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }
}
