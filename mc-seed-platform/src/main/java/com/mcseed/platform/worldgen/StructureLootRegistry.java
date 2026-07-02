package com.mcseed.platform.worldgen;

import com.mcseed.platform.model.StructureType;
import com.seedfinding.mcfeature.loot.MCLootTables;
import com.seedfinding.mcfeature.loot.LootTable;
import com.seedfinding.mcfeature.structure.generator.Generator;
import com.seedfinding.mcfeature.structure.generator.structure.DesertPyramidGenerator;
import com.seedfinding.mcfeature.structure.generator.structure.ShipwreckGenerator;
import com.seedfinding.mcfeature.structure.generator.structure.BuriedTreasureGenerator;
import com.seedfinding.mcfeature.structure.generator.structure.EndCityGenerator;
import com.seedfinding.mcfeature.structure.generator.structure.RuinedPortalGenerator;
import com.seedfinding.mccore.version.MCVersion;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Maps platform structure types to SeedFinding loot tables and chest metadata.
 */
public final class StructureLootRegistry {

    public record LootTableDef(String lootTableId, Supplier<LootTable> supplier, int chestCount) {}

    private static final Map<StructureType, List<LootTableDef>> TABLES = Map.of(
            StructureType.DESERT_PYRAMID, List.of(
                    def("chests/desert_pyramid", MCLootTables.DESERT_PYRAMID_CHEST, 4)),
            StructureType.SHIPWRECK_SUPPLY, List.of(
                    def("chests/shipwreck_supply", MCLootTables.SHIPWRECK_SUPPLY_CHEST, 3)),
            StructureType.SHIPWRECK_TREASURE, List.of(
                    def("chests/shipwreck_treasure", MCLootTables.SHIPWRECK_TREASURE_CHEST, 3)),
            StructureType.SHIPWRECK_MAP, List.of(
                    def("chests/shipwreck_map", MCLootTables.SHIPWRECK_MAP_CHEST, 3)),
            StructureType.BURIED_TREASURE, List.of(
                    def("chests/buried_treasure", MCLootTables.BURIED_TREASURE_CHEST, 1)),
            StructureType.END_CITY, List.of(
                    def("chests/end_city_treasure", MCLootTables.END_CITY_TREASURE_CHEST, 8)),
            StructureType.RUINED_PORTAL, List.of(
                    def("chests/ruined_portal", MCLootTables.RUINED_PORTAL_CHEST, 1)),
            StructureType.RUINED_PORTAL_NETHER, List.of(
                    def("chests/ruined_portal", MCLootTables.RUINED_PORTAL_CHEST, 1))
    );

    private static final Set<StructureType> LOOT_SEARCH = EnumSet.copyOf(TABLES.keySet());

    private StructureLootRegistry() {}

    public static boolean supportsLootSearch(StructureType type) {
        return LOOT_SEARCH.contains(type);
    }

    public static Set<StructureType> lootSearchStructures() {
        return Set.copyOf(LOOT_SEARCH);
    }

    public static List<LootTableDef> tablesFor(StructureType type) {
        List<LootTableDef> defs = TABLES.get(type);
        if (defs == null) {
            throw new IllegalArgumentException("Loot search not supported for structure: " + type.id());
        }
        return defs;
    }

    public static String mcAssetReferenceUrl(String lootTableId, MCVersion version) {
        String versionLabel = version.toString();
        return "https://mcasset.cloud/"
                + versionLabel
                + "/data/minecraft/loot_tables/"
                + lootTableId
                + ".json";
    }

    public static Class<? extends Generator> generatorClass(StructureType type) {
        return switch (type) {
            case DESERT_PYRAMID -> DesertPyramidGenerator.class;
            case SHIPWRECK, SHIPWRECK_SUPPLY, SHIPWRECK_TREASURE, SHIPWRECK_MAP -> ShipwreckGenerator.class;
            case BURIED_TREASURE -> BuriedTreasureGenerator.class;
            case END_CITY -> EndCityGenerator.class;
            case RUINED_PORTAL, RUINED_PORTAL_NETHER -> RuinedPortalGenerator.class;
            default -> throw new IllegalArgumentException("No generator for structure: " + type.id());
        };
    }

    public static int chestCount(StructureType type) {
        return tablesFor(type).stream().mapToInt(LootTableDef::chestCount).max().orElse(1);
    }

    private static LootTableDef def(String id, Supplier<LootTable> supplier, int chestCount) {
        return new LootTableDef(id, supplier, chestCount);
    }
}
