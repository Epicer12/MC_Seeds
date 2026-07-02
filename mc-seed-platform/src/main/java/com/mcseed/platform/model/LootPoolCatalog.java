package com.mcseed.platform.model;

import java.util.List;

public record LootPoolCatalog(
        String name,
        String lootTableId,
        RollCatalog rolls,
        int poolTotalWeight,
        List<LootCatalogEntry> entries
) {}
