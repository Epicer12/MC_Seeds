package com.mcseed.platform.model;

public record SearchOptions(
        int maxResults,
        long maxSeedsToCheck,
        long seedStart,
        long seedEnd,
        boolean requireBiomeAndTerrain
) {
    public static final int DEFAULT_MAX_RESULTS = 10;
    public static final long DEFAULT_MAX_SEEDS = 200_000L;

    public static SearchOptions defaults() {
        return new SearchOptions(DEFAULT_MAX_RESULTS, DEFAULT_MAX_SEEDS, 0L, DEFAULT_MAX_SEEDS, true);
    }

    public long effectiveEnd() {
        return seedEnd > seedStart ? seedEnd : seedStart + maxSeedsToCheck;
    }
}
