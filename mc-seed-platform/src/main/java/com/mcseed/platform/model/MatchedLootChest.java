package com.mcseed.platform.model;

import java.util.List;

public record MatchedLootChest(
        String lootType,
        int chestIndex,
        int x,
        int y,
        int z,
        List<LootItemStack> items
) {}
