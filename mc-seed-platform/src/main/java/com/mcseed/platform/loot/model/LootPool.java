package com.mcseed.platform.loot.model;

import java.util.List;

/**
 * A loot pool with its own roll budget. Each roll picks exactly one {@link LootEntry}.
 */
public record LootPool(
        String name,
        int index,
        Integer rollMin,
        Integer rollMax,
        Integer rollFixed,
        int totalWeight,
        List<LootEntry> entries
) {
    public int maxRolls() {
        if (rollFixed != null) {
            return rollFixed;
        }
        return rollMax != null ? rollMax : 0;
    }

    public int minRolls() {
        if (rollFixed != null) {
            return rollFixed;
        }
        return rollMin != null ? rollMin : 0;
    }

    public String rollLabel() {
        if (rollFixed != null) {
            return String.valueOf(rollFixed);
        }
        if (rollMin != null && rollMax != null) {
            return rollMin + "–" + rollMax;
        }
        return "?";
    }

    public String displayLabel() {
        return "Pool " + (index + 1);
    }

    public int maxPerRoll(String itemId) {
        int best = 0;
        for (LootEntry entry : entries) {
            if (entry.item().equals(itemId)) {
                best = Math.max(best, entry.maxCount());
            }
        }
        return best;
    }

    public int minPerRoll(String itemId) {
        int best = 0;
        for (LootEntry entry : entries) {
            if (entry.item().equals(itemId)) {
                if (best == 0) {
                    best = entry.minCount();
                } else {
                    best = Math.min(best, entry.minCount());
                }
            }
        }
        return best;
    }

    public int maxAchievable(String itemId) {
        int maxPerRoll = maxPerRoll(itemId);
        return maxPerRoll <= 0 ? 0 : maxRolls() * maxPerRoll;
    }
}
