package com.mcseed.platform.model;

import java.util.List;

public record LootValidationResult(
        boolean feasible,
        List<String> warnings,
        List<String> errors,
        StructureLootCatalog catalog,
        List<PoolUsage> poolUsage,
        ChestPreviewDto chestPreview
) {}
