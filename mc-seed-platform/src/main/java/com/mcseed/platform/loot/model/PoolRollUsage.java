package com.mcseed.platform.loot.model;

import java.util.List;

public record PoolRollUsage(
        String poolName,
        String poolLabel,
        String rollLabel,
        int rollsRequired,
        int maxRolls,
        Integer rollMin,
        List<ItemRollUsage> itemRolls
) {
    public boolean overBudget() {
        return rollsRequired > maxRolls;
    }
}
