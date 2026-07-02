package com.mcseed.platform.loot.model;

import java.util.Map;

/** How much of each item must come from one pool in a valid cross-pool split. */
public record PoolAllocation(
        String poolName,
        Map<String, Integer> amounts
) {}
