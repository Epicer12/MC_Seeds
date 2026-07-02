package com.mcseed.platform;

/**
 * Defines what this platform simulates with the SeedFinding Java stack.
 *
 * <p>Minecraft 1.18 overhauled world height, terrain, and structure viability rules.
 * This project intentionally targets <strong>1.17 and below</strong> only, where the
 * current libraries produce reliable results for:
 * <ul>
 *   <li>Structure placement and viability</li>
 *   <li>Biome generation</li>
 *   <li>Chest loot (via {@code mc_feature} loot tables)</li>
 *   <li>Block-level structure data (via bundled generators / {@code libs/blocks} assets)</li>
 * </ul>
 *
 * <p>Support for 1.18+ (Cubiomes, updated terrain, etc.) is deferred until separately learned
 * and integrated.
 */
public final class PlatformScope {

    /** Default Minecraft version used for development and tests. */
    public static final String DEFAULT_VERSION = "1.17.1";

    /** Highest minor release supported on the {@code 1.x} version line (inclusive). */
    public static final int MAX_SUPPORTED_1_X_MINOR = 17;

    public static final String SCOPE_DESCRIPTION =
            "Minecraft 1.17 and below — structures, biomes, chest loot, block data";

    private PlatformScope() {}
}
