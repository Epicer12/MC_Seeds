package com.mcseed.platform.loot.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Parsed Minecraft chest loot table — generic, not tied to any one structure.
 */
public record LootTable(
        String id,
        List<LootPool> pools
) {
    public Optional<LootPool> poolByName(String name) {
        return pools.stream().filter(p -> p.name().equals(name)).findFirst();
    }

    public Map<String, Set<String>> poolsByItem() {
        Map<String, Set<String>> map = new LinkedHashMap<>();
        for (LootPool pool : pools) {
            for (LootEntry entry : pool.entries()) {
                map.computeIfAbsent(entry.item(), ignored -> new LinkedHashSet<>()).add(pool.name());
            }
        }
        return map;
    }

    public boolean containsItem(String itemId) {
        return poolsByItem().containsKey(itemId);
    }

    public int maxObtainable(String itemId) {
        int total = 0;
        for (LootPool pool : pools) {
            total += pool.maxAchievable(itemId);
        }
        return total;
    }

    public int maxPerRoll(String itemId) {
        int best = 0;
        for (LootPool pool : pools) {
            best = Math.max(best, pool.maxPerRoll(itemId));
        }
        return best;
    }

    public int minPerRoll(String itemId) {
        int best = 0;
        for (LootPool pool : pools) {
            int poolMin = pool.minPerRoll(itemId);
            if (poolMin > 0 && (best == 0 || poolMin < best)) {
                best = poolMin;
            }
        }
        return best;
    }

    public List<String> allItems() {
        return new ArrayList<>(poolsByItem().keySet());
    }
}
