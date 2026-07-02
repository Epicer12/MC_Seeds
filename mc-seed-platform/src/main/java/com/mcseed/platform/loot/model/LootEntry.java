package com.mcseed.platform.loot.model;

/**
 * One weighted row in a loot pool. Each roll that selects this entry adds one stack
 * with count in [{@link #minCount()}, {@link #maxCount()}].
 */
public record LootEntry(
        String item,
        int weight,
        int minCount,
        int maxCount
) {
    public boolean stackable() {
        return maxCount > 1;
    }
}
