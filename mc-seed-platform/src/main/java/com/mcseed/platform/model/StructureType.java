package com.mcseed.platform.model;

import com.seedfinding.mccore.state.Dimension;
import java.util.Locale;

/**
 * Structures supported for 1.17-and-below search via SeedFinding {@code mc_feature}.
 */
public enum StructureType {
    DESERT_PYRAMID("desert_pyramid", Dimension.OVERWORLD),
    JUNGLE_PYRAMID("jungle_pyramid", Dimension.OVERWORLD),
    SWAMP_HUT("swamp_hut", Dimension.OVERWORLD),
    OCEAN_MONUMENT("ocean_monument", Dimension.OVERWORLD),
    WOODLAND_MANSION("woodland_mansion", Dimension.OVERWORLD),
    BURIED_TREASURE("buried_treasure", Dimension.OVERWORLD),
    PILLAGER_OUTPOST("pillager_outpost", Dimension.OVERWORLD),
    IGLOO("igloo", Dimension.OVERWORLD),
    SHIPWRECK("shipwreck", Dimension.OVERWORLD),
    /** Shipwreck chest variants — placement is {@link #SHIPWRECK}; loot table is filtered per variant. */
    SHIPWRECK_SUPPLY("shipwreck_supply", Dimension.OVERWORLD),
    SHIPWRECK_TREASURE("shipwreck_treasure", Dimension.OVERWORLD),
    SHIPWRECK_MAP("shipwreck_map", Dimension.OVERWORLD),
    OCEAN_RUIN("ocean_ruin", Dimension.OVERWORLD),
    VILLAGE("village", Dimension.OVERWORLD),
    MINESHAFT("mineshaft", Dimension.OVERWORLD),
    STRONGHOLD("stronghold", Dimension.OVERWORLD),
    RUINED_PORTAL("ruined_portal", Dimension.OVERWORLD),
    RUINED_PORTAL_NETHER("ruined_portal_nether", Dimension.NETHER),
    BASTION_REMNANT("bastion_remnant", Dimension.NETHER),
    FORTRESS("fortress", Dimension.NETHER),
    NETHER_FOSSIL("nether_fossil", Dimension.NETHER),
    END_CITY("end_city", Dimension.END);

    private final String id;
    private final Dimension dimension;

    StructureType(String id, Dimension dimension) {
        this.id = id;
        this.dimension = dimension;
    }

    public String id() {
        return id;
    }

    public Dimension dimension() {
        return dimension;
    }

    /** Worldgen placement type (shipwreck loot variants use {@link #SHIPWRECK}). */
    public StructureType placementType() {
        return switch (this) {
            case SHIPWRECK_SUPPLY, SHIPWRECK_TREASURE, SHIPWRECK_MAP -> SHIPWRECK;
            default -> this;
        };
    }

    /**
     * When matching loot chests, only accept shipwreck chests of this loot type
     * ({@code ChestContent#getLootType()} contains the keyword, case-insensitive).
     */
    public java.util.Optional<String> shipwreckLootTypeKeyword() {
        return switch (this) {
            case SHIPWRECK_SUPPLY -> java.util.Optional.of("SUPPLY");
            case SHIPWRECK_TREASURE -> java.util.Optional.of("TREASURE");
            case SHIPWRECK_MAP -> java.util.Optional.of("MAP");
            default -> java.util.Optional.empty();
        };
    }

    public static StructureType fromId(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("structure id is required");
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT).replace('-', '_');
        for (StructureType type : values()) {
            if (type.id.equals(normalized)) {
                return type;
            }
        }
        return switch (normalized) {
            case "monument" -> OCEAN_MONUMENT;
            case "mansion" -> WOODLAND_MANSION;
            case "nether_fortress" -> FORTRESS;
            case "ruined_portal_overworld" -> RUINED_PORTAL;
            default -> throw new IllegalArgumentException("Unknown structure: " + raw);
        };
    }
}
