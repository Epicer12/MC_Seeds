package com.mcseed.platform.worldgen;

import com.mcseed.platform.model.StructureType;
import com.seedfinding.mccore.state.Dimension;
import com.seedfinding.mccore.version.MCVersion;
import com.seedfinding.mcfeature.structure.BastionRemnant;
import com.seedfinding.mcfeature.structure.BuriedTreasure;
import com.seedfinding.mcfeature.structure.DesertPyramid;
import com.seedfinding.mcfeature.structure.EndCity;
import com.seedfinding.mcfeature.structure.Fortress;
import com.seedfinding.mcfeature.structure.Igloo;
import com.seedfinding.mcfeature.structure.JunglePyramid;
import com.seedfinding.mcfeature.structure.Mansion;
import com.seedfinding.mcfeature.structure.Mineshaft;
import com.seedfinding.mcfeature.structure.Monument;
import com.seedfinding.mcfeature.structure.NetherFossil;
import com.seedfinding.mcfeature.structure.OceanRuin;
import com.seedfinding.mcfeature.structure.PillagerOutpost;
import com.seedfinding.mcfeature.structure.RegionStructure;
import com.seedfinding.mcfeature.structure.RuinedPortal;
import com.seedfinding.mcfeature.structure.Shipwreck;
import com.seedfinding.mcfeature.structure.Stronghold;
import com.seedfinding.mcfeature.structure.SwampHut;
import com.seedfinding.mcfeature.structure.Village;

public final class SeedFindingRegistry {

    private SeedFindingRegistry() {}

    public static StructureBinding create(StructureType type, MCVersion version) {
        return switch (type) {
            case DESERT_PYRAMID -> region(type, new DesertPyramid(version));
            case JUNGLE_PYRAMID -> region(type, new JunglePyramid(version));
            case SWAMP_HUT -> region(type, new SwampHut(version));
            case OCEAN_MONUMENT -> region(type, new Monument(version));
            case WOODLAND_MANSION -> region(type, new Mansion(version));
            case BURIED_TREASURE -> region(type, new BuriedTreasure(version));
            case PILLAGER_OUTPOST -> region(type, new PillagerOutpost(version));
            case IGLOO -> region(type, new Igloo(version));
            case SHIPWRECK, SHIPWRECK_SUPPLY, SHIPWRECK_TREASURE, SHIPWRECK_MAP ->
                    region(type, new Shipwreck(version));
            case OCEAN_RUIN -> region(type, new OceanRuin(version));
            case VILLAGE -> region(type, new Village(version));
            case RUINED_PORTAL -> region(type, new RuinedPortal(Dimension.OVERWORLD, version));
            case RUINED_PORTAL_NETHER -> region(type, new RuinedPortal(Dimension.NETHER, version));
            case BASTION_REMNANT -> region(type, new BastionRemnant(version));
            case FORTRESS -> region(type, new Fortress(version));
            case NETHER_FOSSIL -> region(type, new NetherFossil(version));
            case END_CITY -> region(type, new EndCity(version));
            case MINESHAFT -> new StructureBinding.Mineshaft(type, new Mineshaft(version));
            case STRONGHOLD -> new StructureBinding.Stronghold(type, new Stronghold(version));
        };
    }

    private static StructureBinding.Region region(StructureType type, RegionStructure<?, ?> structure) {
        return new StructureBinding.Region(type, type.dimension(), structure);
    }
}
