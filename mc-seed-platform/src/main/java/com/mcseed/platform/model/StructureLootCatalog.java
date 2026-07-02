package com.mcseed.platform.model;

import java.util.List;

public record StructureLootCatalog(
        String structure,
        String version,
        List<String> lootTableIds,
        String referenceUrl,
        int chestCount,
        List<LootPoolCatalog> pools,
        List<LootItemSummary> items
) {}
