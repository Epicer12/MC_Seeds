package com.mcseed.platform.worldgen;

import com.seedfinding.mcbiome.biome.Biome;
import com.seedfinding.mcbiome.source.BiomeSource;
import com.seedfinding.mccore.state.Dimension;
import com.seedfinding.mccore.version.MCVersion;

public final class BiomeEngine {

    public Biome getBiomeAt(long seed, int blockX, int blockZ, MCVersion version) {
        BiomeSource source = BiomeSource.of(Dimension.OVERWORLD, version, seed);
        return source.getBiome(blockX >> 2, 64 >> 2, blockZ >> 2);
    }
}
