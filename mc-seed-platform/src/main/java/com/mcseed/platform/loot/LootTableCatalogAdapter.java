package com.mcseed.platform.loot;

import com.mcseed.platform.loot.model.LootEntry;
import com.mcseed.platform.loot.model.LootPool;
import com.mcseed.platform.loot.model.LootTable;
import com.mcseed.platform.model.LootCatalogEntry;
import com.mcseed.platform.model.LootItemSummary;
import com.mcseed.platform.model.LootPoolCatalog;
import com.mcseed.platform.model.RollCatalog;
import com.mcseed.platform.model.StructureLootCatalog;
import com.mcseed.platform.worldgen.LootProbabilityCalculator;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/** Converts generic {@link LootTable} to REST API DTOs. */
public final class LootTableCatalogAdapter {

    private LootTableCatalogAdapter() {}

    public static StructureLootCatalog toCatalog(
            String structureId,
            String version,
            List<String> lootTableIds,
            String referenceUrl,
            int chestCount,
            LootTable table
    ) {
        List<LootPoolCatalog> pools = new ArrayList<>();
        for (LootPool pool : table.pools()) {
            pools.add(toPoolCatalog(table.id(), pool));
        }

        StructureLootCatalog base = new StructureLootCatalog(
                structureId,
                version,
                lootTableIds,
                referenceUrl,
                chestCount,
                pools,
                List.of()
        );
        return new StructureLootCatalog(
                base.structure(),
                base.version(),
                base.lootTableIds(),
                base.referenceUrl(),
                base.chestCount(),
                base.pools(),
                buildItemSummaries(base)
        );
    }

    private static LootPoolCatalog toPoolCatalog(String lootTableId, LootPool pool) {
        RollCatalog rolls;
        if (pool.rollFixed() != null) {
            rolls = new RollCatalog("constant", null, null, pool.rollFixed());
        } else {
            rolls = new RollCatalog("uniform", pool.rollMin(), pool.rollMax(), null);
        }

        int poolMaxRolls = pool.maxRolls();
        List<LootCatalogEntry> entries = new ArrayList<>();
        for (LootEntry entry : pool.entries()) {
            double rollPercent = LootProbabilityCalculator.rollChancePercent(entry.weight(), pool.totalWeight());
            double chestInPool = LootProbabilityCalculator.chanceAtLeastOneInPool(rollPercent / 100.0, rolls);
            entries.add(new LootCatalogEntry(
                    entry.item(),
                    entry.weight(),
                    entry.minCount(),
                    entry.maxCount(),
                    rollPercent,
                    chestInPool * 100.0,
                    poolMaxRolls * entry.maxCount()
            ));
        }

        return new LootPoolCatalog(
                pool.name(),
                lootTableId,
                rolls,
                pool.totalWeight(),
                entries
        );
    }

    private static List<LootItemSummary> buildItemSummaries(StructureLootCatalog catalog) {
        Map<String, List<Double>> poolChancesByItem = new LinkedHashMap<>();
        Map<String, List<String>> poolNamesByItem = new LinkedHashMap<>();
        Map<String, Double> bestRollPercent = new LinkedHashMap<>();
        Map<String, Integer> maxStack = new LinkedHashMap<>();

        for (LootPoolCatalog pool : catalog.pools()) {
            for (LootCatalogEntry entry : pool.entries()) {
                String item = entry.item();
                poolChancesByItem
                        .computeIfAbsent(item, ignored -> new ArrayList<>())
                        .add(entry.chancePerChestInPool() / 100.0);
                poolNamesByItem
                        .computeIfAbsent(item, ignored -> new ArrayList<>())
                        .add(pool.name());
                bestRollPercent.merge(item, entry.rollChancePercent(), Math::max);
                maxStack.merge(item, entry.maxCount(), Math::max);
            }
        }

        List<LootItemSummary> summaries = new ArrayList<>();
        for (Map.Entry<String, List<Double>> e : poolChancesByItem.entrySet()) {
            String item = e.getKey();
            double chestPercent = LootProbabilityCalculator.combinePools(e.getValue()) * 100.0;
            summaries.add(new LootItemSummary(
                    item,
                    maxCountInTable(catalog, item),
                    maxStack.getOrDefault(item, 1),
                    chestPercent,
                    bestRollPercent.getOrDefault(item, 0.0),
                    List.copyOf(new LinkedHashSet<>(poolNamesByItem.getOrDefault(item, List.of())))
            ));
        }
        summaries.sort((a, b) -> a.item().compareTo(b.item()));
        return summaries;
    }

    private static int maxCountInTable(StructureLootCatalog catalog, String itemId) {
        int total = 0;
        for (LootPoolCatalog pool : catalog.pools()) {
            int poolRolls = LootProbabilityCalculator.maxRolls(pool.rolls());
            int entryMax = 0;
            for (LootCatalogEntry entry : pool.entries()) {
                if (entry.item().equals(itemId)) {
                    entryMax = Math.max(entryMax, entry.maxCount());
                }
            }
            if (entryMax > 0) {
                total += poolRolls * entryMax;
            }
        }
        return total;
    }
}
