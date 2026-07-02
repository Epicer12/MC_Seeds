package com.mcseed.platform.worldgen;

import com.mcseed.platform.PlatformScope;
import com.seedfinding.mccore.version.MCVersion;

/**
 * Resolves Minecraft version strings to {@link MCVersion} for SeedFinding libraries.
 *
 * <p>Only versions in {@link PlatformScope} (1.17 and below) are accepted. Requests for
 * 1.18+ or year-based versions (26.x) are rejected and replaced with the default 1.17.1
 * simulation with a warning.
 */
public final class MinecraftVersions {

    public static final String TARGET_VERSION = PlatformScope.DEFAULT_VERSION;

    private MinecraftVersions() {}

    /**
     * Resolves a version string for use with SeedFinding. Out-of-scope versions fall back
     * to {@link PlatformScope#DEFAULT_VERSION}.
     */
    public static ResolvedVersion resolve(String versionString) {
        if (isOutOfScope(versionString)) {
            MCVersion fallback = requireVersion(PlatformScope.DEFAULT_VERSION);
            return new ResolvedVersion(
                    fallback,
                    versionString,
                    true,
                    versionString + " is outside platform scope (" + PlatformScope.SCOPE_DESCRIPTION
                            + "). Simulating as " + PlatformScope.DEFAULT_VERSION + " instead."
                            + " Use a separate 1.18+ toolchain for newer versions."
            );
        }

        MCVersion exact = MCVersion.fromString(versionString);
        if (exact != null) {
            if (isMcVersionOutOfScope(exact)) {
                MCVersion fallback = requireVersion(PlatformScope.DEFAULT_VERSION);
                return new ResolvedVersion(
                        fallback,
                        versionString,
                        true,
                        "Library entry " + exact + " is newer than supported 1.17.x."
                                + " Simulating as " + PlatformScope.DEFAULT_VERSION + "."
                );
            }
            return new ResolvedVersion(exact, versionString, false, null);
        }

        // Patch releases on the 1.17 line (e.g. 1.17.1) — try dropping patch if needed
        if (versionString.matches("1\\.17\\.\\d+")) {
            MCVersion drop = MCVersion.fromString("1.17");
            if (drop != null) {
                return new ResolvedVersion(drop, versionString, true,
                        "No exact library entry for " + versionString + "; using 1.17.");
            }
        }

        MCVersion fallback = requireVersion(PlatformScope.DEFAULT_VERSION);
        return new ResolvedVersion(fallback, versionString, true,
                "Unknown version " + versionString + ". Using " + PlatformScope.DEFAULT_VERSION + ".");
    }

    public static ResolvedVersion resolveTarget() {
        return resolve(TARGET_VERSION);
    }

    /** True if the string denotes Minecraft newer than 1.17 (1.18+, 26.x, etc.). */
    public static boolean isOutOfScope(String versionString) {
        if (versionString == null || versionString.isBlank()) {
            return false;
        }
        String v = versionString.trim();

        // Year-based scheme: 26.1, 26.1.2, …
        if (v.matches("\\d{2}\\..*")) {
            return true;
        }

        if (v.startsWith("1.")) {
            String[] parts = v.split("\\.");
            if (parts.length >= 2) {
                try {
                    int minor = Integer.parseInt(parts[1]);
                    return minor > PlatformScope.MAX_SUPPORTED_1_X_MINOR;
                } catch (NumberFormatException ignored) {
                    return false;
                }
            }
        }

        return false;
    }

    private static boolean isMcVersionOutOfScope(MCVersion version) {
        String name = version.name();
        // Enum names like v1_18, v1_21, v1_17_1
        if (name.startsWith("v1_")) {
            String rest = name.substring(3);
            String[] parts = rest.split("_");
            try {
                int minor = Integer.parseInt(parts[0]);
                return minor > PlatformScope.MAX_SUPPORTED_1_X_MINOR;
            } catch (NumberFormatException ignored) {
                return false;
            }
        }
        return false;
    }

    private static MCVersion requireVersion(String versionString) {
        MCVersion version = MCVersion.fromString(versionString);
        if (version == null) {
            throw new IllegalStateException(
                    "Platform default MC version not found in mc_core: " + versionString);
        }
        return version;
    }

    public record ResolvedVersion(
            MCVersion version,
            String requested,
            boolean fallback,
            String warning
    ) {
        public void printWarningIfNeeded() {
            if (fallback && warning != null) {
                System.out.println("WARNING: " + warning);
            }
        }
    }
}
