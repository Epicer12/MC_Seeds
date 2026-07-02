package com.mcseed.platform.loot;

import com.mcseed.platform.model.StructureType;
import com.mcseed.platform.worldgen.StructureLootRegistry;
import com.seedfinding.mccore.version.MCVersion;
import java.util.List;
import java.util.Map;

/**
 * Maps platform structure types to loot table JSON files.
 * Adding a structure only requires a new JSON file and one registry entry.
 */
public final class LootTableSource {

    public record Source(String jsonFile, String lootTableId, int chestCount) {}

    private static final Map<StructureType, List<Source>> SOURCES = Map.ofEntries(
            Map.entry(StructureType.DESERT_PYRAMID, List.of(
                    src("desert_pyramid.json", "chests/desert_pyramid", 4))),
            Map.entry(StructureType.SHIPWRECK_SUPPLY, List.of(
                    src("shipwreck_supply.json", "chests/shipwreck_supply", 3))),
            Map.entry(StructureType.SHIPWRECK_TREASURE, List.of(
                    src("shipwreck_treasure.json", "chests/shipwreck_treasure", 3))),
            Map.entry(StructureType.SHIPWRECK_MAP, List.of(
                    src("shipwreck_map.json", "chests/shipwreck_map", 3))),
            Map.entry(StructureType.BURIED_TREASURE, List.of(
                    src("buried_treasure.json", "chests/buried_treasure", 1))),
            Map.entry(StructureType.END_CITY, List.of(
                    src("end_city_treasure.json", "chests/end_city_treasure", 8))),
            Map.entry(StructureType.RUINED_PORTAL, List.of(
                    src("ruined_portal.json", "chests/ruined_portal", 1))),
            Map.entry(StructureType.RUINED_PORTAL_NETHER, List.of(
                    src("ruined_portal.json", "chests/ruined_portal", 1)))
    );

    private LootTableSource() {}

    public static List<Source> sourcesFor(StructureType structure) {
        List<Source> sources = SOURCES.get(structure);
        if (sources == null) {
            throw new IllegalArgumentException("No loot JSON registered for structure: " + structure.id());
        }
        return sources;
    }

    public static String referenceUrl(String lootTableId, MCVersion version) {
        return StructureLootRegistry.mcAssetReferenceUrl(lootTableId, version);
    }

    private static Source src(String json, String tableId, int chests) {
        return new Source(json, tableId, chests);
    }
}
