package com.mcseed.platform.worldgen;

import com.seedfinding.mccore.rand.ChunkRand;
import com.seedfinding.mccore.util.pos.CPos;
import com.seedfinding.mcfeature.structure.Mineshaft;
import com.seedfinding.mcfeature.structure.RegionStructure;

/**
 * Helpers for SeedFinding structure checks (1.17 and below world generation).
 */
public final class StructureSearchHelper {

    private StructureSearchHelper() {}

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static boolean canStartAt(
            RegionStructure<?, ?> structure,
            int chunkX,
            int chunkZ,
            long seed,
            ChunkRand rand
    ) {
        // Wildcard structure reference — safe at runtime; each at() returns matching Data for that structure.
        RegionStructure rawStructure = structure;
        RegionStructure.Data data = rawStructure.at(chunkX, chunkZ);
        return rawStructure.canStart(data, seed, rand);
    }

    public static boolean canStartAt(
            Mineshaft mineshaft,
            int chunkX,
            int chunkZ,
            long seed,
            ChunkRand rand
    ) {
        return mineshaft.canStart(mineshaft.at(chunkX, chunkZ), seed, rand);
    }

    /** Chebyshev (king's-move) chunk distance from spawn chunk (0, 0). */
    public static int chunkChebyshevFromSpawn(int chunkX, int chunkZ) {
        return Math.max(Math.abs(chunkX), Math.abs(chunkZ));
    }

    public static double blockDistanceFromSpawn(int blockX, int blockZ) {
        return Math.hypot(blockX, blockZ);
    }

    public static boolean withinBlockDistance(CPos chunk, int maxDistanceBlocks) {
        int blockX = chunk.getX() * 16 + 8;
        int blockZ = chunk.getZ() * 16 + 8;
        return blockDistanceFromSpawn(blockX, blockZ) <= maxDistanceBlocks;
    }
}
