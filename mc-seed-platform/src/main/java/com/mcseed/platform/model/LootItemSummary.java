package com.mcseed.platform.model;

import java.util.List;

public record LootItemSummary(
        String item,
        int maxPerChest,
        int maxCountPerStack,
        double chancePerChestPercent,
        double rollChancePercent,
        List<String> pools
) {}
