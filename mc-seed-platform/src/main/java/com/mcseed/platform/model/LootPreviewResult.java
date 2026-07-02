package com.mcseed.platform.model;

import java.util.List;

public record LootPreviewResult(
        String seed,
        String structure,
        int chunkX,
        int chunkZ,
        List<LootChestPreview> chests
) {}
