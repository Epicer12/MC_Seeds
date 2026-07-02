package com.mcseed.platform.worldgen;

import com.mcseed.platform.model.StructureType;
import com.seedfinding.mcfeature.loot.ILoot;
import com.seedfinding.mcfeature.structure.RegionStructure;
import com.seedfinding.mccore.version.MCVersion;
import java.util.EnumSet;
import java.util.Set;

/**
 * Shared loot-capable structure detection (ILoot via SeedFinding).
 */
public final class LootSupport {

    private static final Set<StructureType> ILOOT_STRUCTURES = EnumSet.noneOf(StructureType.class);

    static {
        MCVersion version = MCVersion.fromString("1.17.1");
        for (StructureType type : StructureType.values()) {
            StructureBinding binding = SeedFindingRegistry.create(type, version);
            if (binding instanceof StructureBinding.Region region
                    && region.structure() instanceof ILoot) {
                ILOOT_STRUCTURES.add(type);
            }
        }
    }

    private LootSupport() {}

    public static boolean supportsPreview(StructureType type) {
        return ILOOT_STRUCTURES.contains(type);
    }

    public static Set<StructureType> previewStructures() {
        return Set.copyOf(ILOOT_STRUCTURES);
    }

    public static Set<StructureType> searchStructures() {
        return StructureLootRegistry.lootSearchStructures();
    }
}
