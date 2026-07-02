package com.mcseed.platform.worldgen;

import com.mcseed.platform.model.StructureMatch;
import com.mcseed.platform.model.StructureType;
import com.seedfinding.mcbiome.source.BiomeSource;
import com.seedfinding.mccore.rand.ChunkRand;
import com.seedfinding.mccore.util.pos.CPos;
import com.seedfinding.mccore.version.MCVersion;
import com.seedfinding.mcfeature.structure.RegionStructure;
import com.seedfinding.mcfeature.structure.Stronghold;
import com.seedfinding.mcseed.rand.JRand;
import com.seedfinding.mcterrain.TerrainGenerator;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;

@ApplicationScoped
public class StructureEngine {

    private final ChunkRand rand = new ChunkRand();

    public Optional<StructureMatch> findNearSpawn(
            long seed,
            StructureType type,
            int maxDistanceBlocks,
            MCVersion version,
            boolean requireBiomeAndTerrain
    ) {
        StructureBinding binding = SeedFindingRegistry.create(type, version);
        BiomeSource biomeSource = BiomeSource.of(binding.dimension(), version, seed);
        TerrainGenerator terrain = TerrainGenerator.of(biomeSource);

        Optional<CPos> structureChunk = locate(binding, seed, biomeSource, maxDistanceBlocks);
        if (structureChunk.isEmpty()) {
            return Optional.empty();
        }

        CPos chunk = structureChunk.get();
        if (!passesValidation(binding, seed, chunk, biomeSource, terrain, requireBiomeAndTerrain)) {
            return Optional.empty();
        }

        int blockX = chunk.getX() * 16 + 8;
        int blockZ = chunk.getZ() * 16 + 8;
        double distance = StructureSearchHelper.blockDistanceFromSpawn(blockX, blockZ);

        return Optional.of(new StructureMatch(
                type,
                chunk.getX(),
                chunk.getZ(),
                blockX,
                blockZ,
                distance
        ));
    }

    private Optional<CPos> locate(
            StructureBinding binding,
            long seed,
            BiomeSource biomeSource,
            int maxDistanceBlocks
    ) {
        int maxChunkDistance = (maxDistanceBlocks + 15) / 16;

        return switch (binding) {
            case StructureBinding.Region region -> {
                RegionStructure<?, ?> structure = region.structure();
                CPos chunk = structure.getInRegion(seed, 0, 0, rand);
                if (chunk == null) {
                    yield Optional.empty();
                }
                if (StructureSearchHelper.chunkChebyshevFromSpawn(chunk.getX(), chunk.getZ()) > maxChunkDistance) {
                    yield Optional.empty();
                }
                yield Optional.of(chunk);
            }
            case StructureBinding.Mineshaft mineshaft -> {
                CPos spawnChunk = new CPos(0, 0);
                if (!StructureSearchHelper.withinBlockDistance(spawnChunk, maxDistanceBlocks)) {
                    yield Optional.empty();
                }
                yield Optional.of(spawnChunk);
            }
            case StructureBinding.Stronghold stronghold -> locateNearestStronghold(
                    stronghold.structure(), biomeSource, maxDistanceBlocks);
        };
    }

    private boolean passesValidation(
            StructureBinding binding,
            long seed,
            CPos chunk,
            BiomeSource biomeSource,
            TerrainGenerator terrain,
            boolean requireBiomeAndTerrain
    ) {
        return switch (binding) {
            case StructureBinding.Region region -> {
                RegionStructure<?, ?> structure = region.structure();
                if (!StructureSearchHelper.canStartAt(structure, chunk.getX(), chunk.getZ(), seed, rand)) {
                    yield false;
                }
                if (!requireBiomeAndTerrain) {
                    yield true;
                }
                yield structure.canSpawn(chunk, biomeSource)
                        && structure.canGenerate(chunk, terrain);
            }
            case StructureBinding.Mineshaft mineshaft -> {
                if (!StructureSearchHelper.canStartAt(
                        mineshaft.structure(), chunk.getX(), chunk.getZ(), seed, rand)) {
                    yield false;
                }
                if (!requireBiomeAndTerrain) {
                    yield true;
                }
                yield mineshaft.structure().canSpawn(chunk.getX(), chunk.getZ(), biomeSource)
                        && mineshaft.structure().canGenerate(chunk.getX(), chunk.getZ(), terrain);
            }
            case StructureBinding.Stronghold stronghold -> {
                if (!requireBiomeAndTerrain) {
                    yield true;
                }
                yield stronghold.structure().canSpawn(chunk.getX(), chunk.getZ(), biomeSource);
            }
        };
    }

    private static Optional<CPos> locateNearestStronghold(
            Stronghold stronghold,
            BiomeSource biomeSource,
            int maxDistanceBlocks
    ) {
        CPos nearest = null;
        double nearestDistance = Double.MAX_VALUE;

        for (CPos start : stronghold.getAllStarts(biomeSource, new JRand(0L))) {
            int blockX = start.getX() * 16 + 8;
            int blockZ = start.getZ() * 16 + 8;
            double distance = StructureSearchHelper.blockDistanceFromSpawn(blockX, blockZ);
            if (distance <= maxDistanceBlocks && distance < nearestDistance) {
                nearest = start;
                nearestDistance = distance;
            }
        }

        return Optional.ofNullable(nearest);
    }
}
