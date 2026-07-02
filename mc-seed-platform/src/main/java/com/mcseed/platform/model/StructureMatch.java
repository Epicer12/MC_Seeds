package com.mcseed.platform.model;

/**
 * A structure that satisfied constraints for a given seed.
 */
public record StructureMatch(
        StructureType structure,
        int chunkX,
        int chunkZ,
        int blockX,
        int blockZ,
        double distanceFromSpawnBlocks,
        MatchedLootChest matchedLootChest
) {
    public StructureMatch(
            StructureType structure,
            int chunkX,
            int chunkZ,
            int blockX,
            int blockZ,
            double distanceFromSpawnBlocks
    ) {
        this(structure, chunkX, chunkZ, blockX, blockZ, distanceFromSpawnBlocks, null);
    }
}
