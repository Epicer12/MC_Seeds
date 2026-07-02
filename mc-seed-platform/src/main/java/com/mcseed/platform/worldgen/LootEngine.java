package com.mcseed.platform.worldgen;

import com.mcseed.platform.model.LootChestPreview;
import com.mcseed.platform.model.LootItemStack;
import com.mcseed.platform.model.LootPreviewResult;
import com.mcseed.platform.model.StructureType;
import com.seedfinding.mccore.rand.ChunkRand;
import com.seedfinding.mccore.util.pos.CPos;
import com.seedfinding.mccore.version.MCVersion;
import com.seedfinding.mcfeature.loot.ChestContent;
import com.seedfinding.mcfeature.loot.ILoot;
import com.seedfinding.mcfeature.loot.item.ItemStack;
import com.seedfinding.mcfeature.structure.RegionStructure;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class LootEngine {

    private final ChunkRand rand = new ChunkRand();

    public static boolean supportsLoot(StructureType type) {
        return LootSupport.supportsPreview(type);
    }

    public LootPreviewResult preview(
            long seed,
            StructureType type,
            int chunkX,
            int chunkZ,
            MCVersion version
    ) {
        if (!supportsLoot(type)) {
            throw new IllegalArgumentException(
                    "Loot preview is not supported for structure: " + type.id());
        }

        StructureBinding binding = SeedFindingRegistry.create(type, version);
        if (!(binding instanceof StructureBinding.Region region)) {
            throw new IllegalArgumentException(
                    "Loot preview is not supported for structure: " + type.id());
        }

        RegionStructure<?, ?> structure = region.structure();
        if (!(structure instanceof ILoot loot)) {
            throw new IllegalArgumentException(
                    "Loot preview is not supported for structure: " + type.id());
        }

        List<ChestContent> contents = loot.getLootAtPos(seed, new CPos(chunkX, chunkZ), rand, false);
        if (contents == null || contents.isEmpty()) {
            throw new IllegalArgumentException(
                    "No loot chests at chunk (" + chunkX + ", " + chunkZ
                            + ") for seed " + seed + ". Structure may not generate there.");
        }

        List<LootChestPreview> chests = new ArrayList<>();
        for (ChestContent chest : contents) {
            List<LootItemStack> items = new ArrayList<>();
            for (ItemStack stack : chest.getItems()) {
                if (stack == null || stack.isEmpty()) {
                    continue;
                }
                items.add(new LootItemStack(stack.getItem().getName(), stack.getCount()));
            }

            var pos = chest.getPos();
            chests.add(new LootChestPreview(
                    chest.getLootType().toString(),
                    chest.getChestType() != null ? chest.getChestType().name() : null,
                    pos.getX(),
                    pos.getY(),
                    pos.getZ(),
                    items
            ));
        }

        return new LootPreviewResult(
                Long.toString(seed),
                type.id(),
                chunkX,
                chunkZ,
                chests
        );
    }
}
