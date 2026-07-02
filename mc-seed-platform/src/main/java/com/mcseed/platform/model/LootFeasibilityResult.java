package com.mcseed.platform.model;

import java.util.List;

public record LootFeasibilityResult(
        boolean feasible,
        List<String> errors,
        List<PoolUsage> poolUsage
) {}
