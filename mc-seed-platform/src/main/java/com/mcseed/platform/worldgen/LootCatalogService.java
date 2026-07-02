package com.mcseed.platform.worldgen;

import com.mcseed.platform.loot.ConstraintEngine;
import com.mcseed.platform.loot.LootTableCatalogAdapter;
import com.mcseed.platform.loot.LootTableService;
import com.mcseed.platform.loot.LootTableSource;
import com.mcseed.platform.loot.model.ConstraintResult;
import com.mcseed.platform.loot.model.LootTable;
import com.mcseed.platform.model.LootCatalogEntry;
import com.mcseed.platform.model.LootFeasibilityResult;
import com.mcseed.platform.model.LootItemRequirement;
import com.mcseed.platform.model.LootPoolCatalog;
import com.mcseed.platform.model.PoolUsage;
import com.mcseed.platform.model.StructureLootCatalog;
import com.mcseed.platform.model.StructureType;
import com.seedfinding.mccore.version.MCVersion;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@ApplicationScoped
public class LootCatalogService {

    @Inject
    private com.mcseed.platform.loot.LootConstraintService constraintService;

    public StructureLootCatalog catalog(StructureType structure, MCVersion version) {
        LootTable table = LootTableService.load(structure);
        List<LootTableSource.Source> sources = LootTableSource.sourcesFor(structure);
        List<String> lootTableIds = sources.stream().map(LootTableSource.Source::lootTableId).toList();
        String referenceUrl = LootTableSource.referenceUrl(lootTableIds.getFirst(), version);
        return LootTableCatalogAdapter.toCatalog(
                structure.id(),
                version.toString(),
                lootTableIds,
                referenceUrl,
                LootTableService.chestCount(structure),
                table
        );
    }

    public LootTable lootTable(StructureType structure) {
        return LootTableService.load(structure);
    }

    public Set<String> catalogItemIds(StructureLootCatalog catalog) {
        Set<String> items = new LinkedHashSet<>();
        for (LootPoolCatalog pool : catalog.pools()) {
            for (LootCatalogEntry entry : pool.entries()) {
                items.add(entry.item());
            }
        }
        return items;
    }

    public int maxCountInSingleChest(StructureLootCatalog catalog, String itemId) {
        String normalized = LootItemResolver.normalize(itemId);
        int best = 0;
        for (String tableId : catalog.lootTableIds()) {
            best = Math.max(best, maxCountForTable(catalog, tableId, normalized));
        }
        return best;
    }

    public boolean allItemsShareLootTable(StructureLootCatalog catalog, List<String> itemIds) {
        return lootTableContainingAllItems(catalog, itemIds).isPresent();
    }

    public Optional<String> lootTableContainingAllItems(StructureLootCatalog catalog, List<String> itemIds) {
        for (String tableId : catalog.lootTableIds()) {
            boolean allPresent = true;
            for (String itemId : itemIds) {
                if (!tableContainsItem(catalog, tableId, LootItemResolver.normalize(itemId))) {
                    allPresent = false;
                    break;
                }
            }
            if (allPresent) {
                return Optional.of(tableId);
            }
        }
        return Optional.empty();
    }

    public LootFeasibilityResult feasibility(
            StructureLootCatalog catalog,
            List<LootItemRequirement> requirements
    ) {
        if (requirements == null || requirements.isEmpty()) {
            return new LootFeasibilityResult(true, List.of(), List.of());
        }
        LootTable table = tableFromCatalog(catalog);
        ConstraintResult result = ConstraintEngine.validate(table, constraintService.toTotals(requirements));
        return new LootFeasibilityResult(result.feasible(), result.errors(), toPoolUsage(result));
    }

    public List<String> poolRollBudgetErrors(
            StructureLootCatalog catalog,
            List<LootItemRequirement> requirements
    ) {
        return feasibility(catalog, requirements).errors();
    }

    private LootTable tableFromCatalog(StructureLootCatalog catalog) {
        List<com.mcseed.platform.loot.model.LootPool> pools = new ArrayList<>();
        int index = 0;
        for (LootPoolCatalog pool : catalog.pools()) {
            pools.add(LootTableCatalogBridge.fromPoolCatalog(pool, index++));
        }
        String tableId = catalog.lootTableIds().isEmpty() ? catalog.structure() : catalog.lootTableIds().getFirst();
        return new LootTable(tableId, pools);
    }

    private static List<PoolUsage> toPoolUsage(ConstraintResult result) {
        return result.poolUsage().stream()
                .map(p -> new PoolUsage(
                        p.poolName(),
                        p.poolLabel(),
                        p.rollLabel(),
                        p.rollsRequired(),
                        p.maxRolls(),
                        p.rollMin(),
                        p.itemRolls().stream()
                                .map(i -> new com.mcseed.platform.model.ItemRollUsage(
                                        i.item(), i.amount(), i.rollsRequired(), i.maxPerRoll()))
                                .toList()
                ))
                .toList();
    }

    private static boolean tableContainsItem(StructureLootCatalog catalog, String tableId, String itemId) {
        for (LootPoolCatalog pool : catalog.pools()) {
            if (!pool.lootTableId().equals(tableId)) {
                continue;
            }
            for (LootCatalogEntry entry : pool.entries()) {
                if (entry.item().equals(itemId)) {
                    return true;
                }
            }
        }
        return false;
    }

    private int maxCountForTable(StructureLootCatalog catalog, String tableId, String itemId) {
        int totalMax = 0;
        for (LootPoolCatalog pool : catalog.pools()) {
            if (!pool.lootTableId().equals(tableId)) {
                continue;
            }
            int poolRolls = LootProbabilityCalculator.maxRolls(pool.rolls());
            int entryMax = 0;
            for (LootCatalogEntry entry : pool.entries()) {
                if (entry.item().equals(itemId)) {
                    entryMax = Math.max(entryMax, entry.maxCount());
                }
            }
            if (entryMax > 0) {
                totalMax += poolRolls * entryMax;
            }
        }
        return totalMax;
    }
}
