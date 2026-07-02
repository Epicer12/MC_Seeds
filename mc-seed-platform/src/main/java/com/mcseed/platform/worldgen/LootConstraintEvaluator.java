package com.mcseed.platform.worldgen;

import com.mcseed.platform.model.LootItemRequirement;
import com.mcseed.platform.model.LootItemStack;
import com.mcseed.platform.model.MatchedLootChest;
import com.mcseed.platform.model.StructureType;
import com.seedfinding.mccore.rand.ChunkRand;
import com.seedfinding.mccore.util.pos.CPos;
import com.seedfinding.mccore.version.MCVersion;
import com.seedfinding.mcfeature.loot.ChestContent;
import com.seedfinding.mcfeature.loot.ILoot;
import com.seedfinding.mcfeature.loot.item.Item;
import com.seedfinding.mcfeature.loot.item.ItemStack;
import com.seedfinding.mcfeature.structure.RegionStructure;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class LootConstraintEvaluator {

    private final ChunkRand rand = new ChunkRand();

    public boolean supports(StructureType type) {
        return StructureLootRegistry.supportsLootSearch(type);
    }

    public Optional<MatchedLootChest> findMatchingChest(
            long seed,
            StructureType type,
            int chunkX,
            int chunkZ,
            MCVersion version,
            List<LootItemRequirement> requirements
    ) {
        if (requirements == null || requirements.isEmpty()) {
            return Optional.empty();
        }
        if (!supports(type)) {
            throw new IllegalArgumentException("Loot constraints not supported for structure: " + type.id());
        }

        StructureBinding binding = SeedFindingRegistry.create(type, version);
        if (!(binding instanceof StructureBinding.Region region)) {
            return Optional.empty();
        }
        RegionStructure<?, ?> structure = region.structure();
        if (!(structure instanceof ILoot loot)) {
            return Optional.empty();
        }

        List<ChestContent> contents = loot.getLootAtPos(seed, new CPos(chunkX, chunkZ), rand, false);
        if (contents == null || contents.isEmpty()) {
            return Optional.empty();
        }

        var lootTypeFilter = type.shipwreckLootTypeKeyword();

        int chestIndex = 0;
        for (ChestContent chest : contents) {
            if (lootTypeFilter.isPresent()) {
                String lootType = chest.getLootType().toString().toUpperCase(java.util.Locale.ROOT);
                if (!lootType.contains(lootTypeFilter.get())) {
                    chestIndex++;
                    continue;
                }
            }
            if (chestMatches(chest, requirements)) {
                return Optional.of(toMatchedChest(chest, chestIndex));
            }
            chestIndex++;
        }
        return Optional.empty();
    }

    private static boolean chestMatches(ChestContent chest, List<LootItemRequirement> requirements) {
        java.util.Map<String, Integer> totals = new java.util.LinkedHashMap<>();
        for (LootItemRequirement requirement : requirements) {
            String normalized = LootItemResolver.normalize(requirement.item());
            totals.merge(normalized, requirement.minCount(), Integer::sum);
        }
        for (java.util.Map.Entry<String, Integer> entry : totals.entrySet()) {
            Item item = LootItemResolver.resolve(entry.getKey());
            if (!chest.containsAtLeast(item, entry.getValue())) {
                return false;
            }
        }
        return true;
    }

    private static MatchedLootChest toMatchedChest(ChestContent chest, int chestIndex) {
        List<LootItemStack> items = new ArrayList<>();
        for (ItemStack stack : chest.getItems()) {
            if (stack == null || stack.isEmpty()) {
                continue;
            }
            items.add(new LootItemStack(stack.getItem().getName(), stack.getCount()));
        }
        var pos = chest.getPos();
        return new MatchedLootChest(
                chest.getLootType().toString(),
                chestIndex,
                pos.getX(),
                pos.getY(),
                pos.getZ(),
                items
        );
    }
}
