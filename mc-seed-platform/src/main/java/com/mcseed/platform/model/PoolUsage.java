package com.mcseed.platform.model;

import java.util.List;

public record PoolUsage(
        String name,
        String poolLabel,
        String rollLabel,
        int minRollsNeeded,
        int maxRolls,
        Integer rollMin,
        List<ItemRollUsage> itemRolls
) {}
