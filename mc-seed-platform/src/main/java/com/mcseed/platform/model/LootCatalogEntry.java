package com.mcseed.platform.model;

public record LootCatalogEntry(
        String item,
        int weight,
        int minCount,
        int maxCount,
        double rollChancePercent,
        double chancePerChestInPool,
        int maxPerChestInPool
) {}
