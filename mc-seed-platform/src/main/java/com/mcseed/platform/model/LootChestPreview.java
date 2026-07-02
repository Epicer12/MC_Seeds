package com.mcseed.platform.model;

import java.util.List;

public record LootChestPreview(
        String lootType,
        String chestType,
        int x,
        int y,
        int z,
        List<LootItemStack> items
) {}
