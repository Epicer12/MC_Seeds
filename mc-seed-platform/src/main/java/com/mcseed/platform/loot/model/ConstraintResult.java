package com.mcseed.platform.loot.model;

import java.util.List;
import java.util.Map;

public record ConstraintResult(
        boolean feasible,
        List<String> errors,
        List<PoolRollUsage> poolUsage,
        List<PoolAllocation> allocations
) {
    public static ConstraintResult empty() {
        return new ConstraintResult(true, List.of(), List.of(), List.of());
    }

    public Map<String, Map<String, Integer>> allocationByPool() {
        java.util.LinkedHashMap<String, Map<String, Integer>> map = new java.util.LinkedHashMap<>();
        for (PoolAllocation allocation : allocations) {
            map.put(allocation.poolName(), allocation.amounts());
        }
        return map;
    }
}
