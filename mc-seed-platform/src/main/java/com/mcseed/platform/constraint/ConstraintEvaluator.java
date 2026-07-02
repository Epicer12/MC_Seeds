package com.mcseed.platform.constraint;

import com.mcseed.platform.model.MatchedLootChest;
import com.mcseed.platform.model.StructureMatch;
import com.mcseed.platform.worldgen.LootConstraintEvaluator;
import com.mcseed.platform.worldgen.StructureEngine;
import com.seedfinding.mccore.version.MCVersion;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ConstraintEvaluator {

    private final StructureEngine structureEngine;
    private final LootConstraintEvaluator lootConstraintEvaluator;

    public ConstraintEvaluator(
            StructureEngine structureEngine,
            LootConstraintEvaluator lootConstraintEvaluator
    ) {
        this.structureEngine = structureEngine;
        this.lootConstraintEvaluator = lootConstraintEvaluator;
    }

    public Optional<List<StructureMatch>> evaluate(
            ConstraintNode node,
            long seed,
            MCVersion version,
            boolean requireBiomeAndTerrain
    ) {
        return evaluateNode(node, seed, version, requireBiomeAndTerrain);
    }

    private Optional<List<StructureMatch>> evaluateNode(
            ConstraintNode node,
            long seed,
            MCVersion version,
            boolean requireBiomeAndTerrain
    ) {
        if (node instanceof AndConstraint and) {
            List<StructureMatch> all = new ArrayList<>();
            for (ConstraintNode child : and.clauses()) {
                Optional<List<StructureMatch>> childResult =
                        evaluateNode(child, seed, version, requireBiomeAndTerrain);
                if (childResult.isEmpty()) {
                    return Optional.empty();
                }
                all.addAll(childResult.get());
            }
            return Optional.of(all);
        }
        if (node instanceof StructureNearSpawnConstraint nearSpawn) {
            return structureEngine.findNearSpawn(
                    seed,
                    nearSpawn.structure(),
                    nearSpawn.maxDistanceBlocks(),
                    version,
                    requireBiomeAndTerrain
            ).map(List::of);
        }
        if (node instanceof StructureLootNearSpawnConstraint lootNearSpawn) {
            return structureEngine.findNearSpawn(
                    seed,
                    lootNearSpawn.structure(),
                    lootNearSpawn.maxDistanceBlocks(),
                    version,
                    requireBiomeAndTerrain
            ).flatMap(placement -> {
                Optional<MatchedLootChest> matched = lootConstraintEvaluator.findMatchingChest(
                        seed,
                        lootNearSpawn.structure(),
                        placement.chunkX(),
                        placement.chunkZ(),
                        version,
                        lootNearSpawn.items()
                );
                if (matched.isEmpty()) {
                    return Optional.empty();
                }
                return Optional.of(List.of(new StructureMatch(
                        placement.structure(),
                        placement.chunkX(),
                        placement.chunkZ(),
                        placement.blockX(),
                        placement.blockZ(),
                        placement.distanceFromSpawnBlocks(),
                        matched.get()
                )));
            });
        }
        return Optional.empty();
    }

    /** Cheapest clauses first for short-circuit ordering. */
    public static List<ConstraintNode> flattenLeaves(ConstraintNode root) {
        List<ConstraintNode> leaves = new ArrayList<>();
        collectLeaves(root, leaves);
        leaves.sort((a, b) -> Integer.compare(cost(a), cost(b)));
        return leaves;
    }

    private static void collectLeaves(ConstraintNode node, List<ConstraintNode> out) {
        if (node instanceof AndConstraint and) {
            for (ConstraintNode child : and.clauses()) {
                collectLeaves(child, out);
            }
        } else {
            out.add(node);
        }
    }

    private static int cost(ConstraintNode node) {
        if (node instanceof StructureNearSpawnConstraint near) {
            return near.maxDistanceBlocks();
        }
        if (node instanceof StructureLootNearSpawnConstraint loot) {
            return loot.maxDistanceBlocks() + 10_000;
        }
        return Integer.MAX_VALUE;
    }
}
