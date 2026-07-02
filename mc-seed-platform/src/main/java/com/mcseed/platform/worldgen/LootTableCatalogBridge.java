package com.mcseed.platform.worldgen;

import com.mcseed.platform.loot.model.LootEntry;
import com.mcseed.platform.loot.model.LootPool;
import com.mcseed.platform.model.LootCatalogEntry;
import com.mcseed.platform.model.LootPoolCatalog;

/** Converts API pool DTOs back to engine models when only catalog is available. */
final class LootTableCatalogBridge {

    private LootTableCatalogBridge() {}

    static LootPool fromPoolCatalog(LootPoolCatalog pool, int index) {
        Integer rollMin = null;
        Integer rollMax = null;
        Integer rollFixed = null;
        if ("constant".equals(pool.rolls().type())) {
            rollFixed = pool.rolls().value();
        } else if ("uniform".equals(pool.rolls().type())) {
            rollMin = pool.rolls().min();
            rollMax = pool.rolls().max();
        }

        java.util.List<LootEntry> entries = pool.entries().stream()
                .map(LootTableCatalogBridge::fromEntry)
                .toList();

        return new LootPool(
                pool.name(),
                index,
                rollMin,
                rollMax,
                rollFixed,
                pool.poolTotalWeight(),
                entries
        );
    }

    private static LootEntry fromEntry(LootCatalogEntry entry) {
        return new LootEntry(entry.item(), entry.weight(), entry.minCount(), entry.maxCount());
    }
}
