package com.mcseed.platform.loot;

import com.mcseed.platform.loot.model.ConstraintResult;
import com.mcseed.platform.loot.model.ItemRollUsage;
import com.mcseed.platform.loot.model.LootEntry;
import com.mcseed.platform.loot.model.LootPool;
import com.mcseed.platform.loot.model.LootTable;
import com.mcseed.platform.loot.model.PoolAllocation;
import com.mcseed.platform.loot.model.PoolRollUsage;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Generic loot constraint engine — validates total item requests against parsed loot tables.
 * All limits are derived from {@link LootTable}; no structure-specific rules.
 */
public final class ConstraintEngine {

    private record SplitCandidate(List<PoolAllocation> allocations, List<PoolRollUsage> usage) {}

    private ConstraintEngine() {}

    /**
     * @param requests map of item id → total amount requested (not stacks)
     */
    public static ConstraintResult validate(LootTable table, Map<String, Integer> requests) {
        if (requests == null || requests.isEmpty()) {
            return ConstraintResult.empty();
        }

        Map<String, Integer> totals = normalizeTotals(requests);
        List<String> errors = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : totals.entrySet()) {
            if (!table.containsItem(entry.getKey())) {
                errors.add("Item not in loot table: " + entry.getKey());
                continue;
            }
            int max = table.maxObtainable(entry.getKey());
            if (entry.getValue() > max) {
                errors.add(formatMaxObtainable(entry.getKey(), max));
            }
        }

        if (!errors.isEmpty()) {
            return new ConstraintResult(false, errors, List.of(), List.of());
        }

        Map<String, Set<String>> poolsByItem = table.poolsByItem();
        List<String> sharedItems = new ArrayList<>();
        for (String item : totals.keySet()) {
            Set<String> pools = poolsByItem.getOrDefault(item, Set.of());
            if (pools.size() > 1) {
                sharedItems.add(item);
            }
        }

        Map<String, Map<String, Integer>> baseNeeds = new LinkedHashMap<>();
        for (LootPool pool : table.pools()) {
            baseNeeds.put(pool.name(), new LinkedHashMap<>());
        }
        for (Map.Entry<String, Integer> entry : totals.entrySet()) {
            Set<String> pools = poolsByItem.getOrDefault(entry.getKey(), Set.of());
            if (pools.size() == 1) {
                baseNeeds.get(pools.iterator().next()).put(entry.getKey(), entry.getValue());
            }
        }

        List<SplitCandidate> candidates = new ArrayList<>();
        splitSharedItems(sharedItems, 0, totals, poolsByItem, table.pools(), baseNeeds, candidates);

        SplitCandidate best = null;
        for (SplitCandidate candidate : candidates) {
            if (candidate.usage().stream().noneMatch(PoolRollUsage::overBudget)) {
                if (best == null || totalRolls(candidate.usage()) < totalRolls(best.usage())) {
                    best = candidate;
                }
            }
        }

        if (best != null) {
            return new ConstraintResult(true, List.of(), best.usage(), best.allocations());
        }

        errors.addAll(buildPoolErrors(table.pools(), totals, poolsByItem, baseNeeds, sharedItems));
        List<PoolRollUsage> overUsage = buildOverBudgetUsage(table.pools(), baseNeeds);
        return new ConstraintResult(false, errors, overUsage, List.of());
    }

    /**
     * Validate when each requirement is pinned to a specific pool.
     * Items appearing in multiple pools are independent — no cross-pool splitting.
     */
    public static ConstraintResult validatePoolPinned(
            LootTable table,
            Map<String, Map<String, Integer>> poolNeeds
    ) {
        List<String> errors = new ArrayList<>();
        List<PoolAllocation> allocations = new ArrayList<>();
        List<PoolRollUsage> usage = new ArrayList<>();

        for (LootPool pool : table.pools()) {
            Map<String, Integer> needs = poolNeeds.getOrDefault(pool.name(), Map.of());
            for (Map.Entry<String, Integer> entry : needs.entrySet()) {
                if (entry.getValue() <= 0) {
                    continue;
                }
                if (!table.containsItem(entry.getKey())) {
                    errors.add("Item not in loot table: " + entry.getKey());
                    continue;
                }
                int maxInPool = pool.maxAchievable(entry.getKey());
                if (entry.getValue() > maxInPool) {
                    errors.add(formatMaxObtainableInPool(entry.getKey(), maxInPool, pool.displayLabel()));
                }
            }
        }

        if (!errors.isEmpty()) {
            return new ConstraintResult(false, errors, List.of(), List.of());
        }

        for (LootPool pool : table.pools()) {
            Map<String, Integer> needs = new LinkedHashMap<>(
                    poolNeeds.getOrDefault(pool.name(), Map.of()));
            PoolRollUsage poolUsage = buildPoolUsage(pool, needs);
            if (poolUsage.overBudget()) {
                errors.add(formatPoolOverBudget(poolUsage));
            }
            allocations.add(new PoolAllocation(pool.name(), Map.copyOf(needs)));
            usage.add(poolUsage);
        }

        if (!errors.isEmpty()) {
            return new ConstraintResult(false, errors, usage, List.of());
        }

        return new ConstraintResult(true, List.of(), usage, allocations);
    }

    public static String formatMaxObtainableInPool(String item, int max, String poolLabel) {
        return "Maximum obtainable " + item.replace('_', ' ') + " in " + poolLabel + " is " + max + ".";
    }

    public static int minRollsForItemAmount(int amount, int maxPerRoll) {
        if (amount <= 0 || maxPerRoll <= 0) {
            return 0;
        }
        return (int) Math.ceil((double) amount / maxPerRoll);
    }

    public static int minRollsForPool(LootPool pool, Map<String, Integer> needs) {
        if (needs.isEmpty() || needs.values().stream().allMatch(c -> c <= 0)) {
            return 0;
        }

        int lowerBound = 0;
        for (Map.Entry<String, Integer> entry : needs.entrySet()) {
            if (entry.getValue() <= 0) {
                continue;
            }
            int maxPerRoll = pool.maxPerRoll(entry.getKey());
            if (maxPerRoll <= 0) {
                return Integer.MAX_VALUE;
            }
            lowerBound += minRollsForItemAmount(entry.getValue(), maxPerRoll);
        }

        int cap = pool.maxRolls();
        for (int rolls = lowerBound; rolls <= cap; rolls++) {
            if (canMeetWithRolls(pool, needs, rolls)) {
                return rolls;
            }
        }
        return Integer.MAX_VALUE;
    }

    public static boolean canMeetWithRolls(LootPool pool, Map<String, Integer> needs, int rolls) {
        Map<String, Integer> remaining = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : needs.entrySet()) {
            if (entry.getValue() > 0) {
                remaining.put(entry.getKey(), entry.getValue());
            }
        }
        if (remaining.isEmpty()) {
            return true;
        }
        return tryAssignRolls(pool, remaining, 0, rolls);
    }

    public static PoolRollUsage buildPoolUsage(LootPool pool, Map<String, Integer> needs) {
        int rollsRequired = minRollsForPool(pool, needs);
        if (rollsRequired == Integer.MAX_VALUE) {
            rollsRequired = pool.maxRolls() + 1;
        }
        List<ItemRollUsage> itemRolls = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : needs.entrySet()) {
            if (entry.getValue() <= 0) {
                continue;
            }
            int maxPerRoll = pool.maxPerRoll(entry.getKey());
            itemRolls.add(new ItemRollUsage(
                    entry.getKey(),
                    entry.getValue(),
                    minRollsForItemAmount(entry.getValue(), maxPerRoll),
                    maxPerRoll
            ));
        }
        return new PoolRollUsage(
                pool.name(),
                pool.displayLabel(),
                pool.rollLabel(),
                rollsRequired,
                pool.maxRolls(),
                pool.rollMin(),
                itemRolls
        );
    }

    public static String formatMaxObtainable(String item, int max) {
        return "Maximum obtainable " + item.replace('_', ' ') + " is " + max + ".";
    }

    private static Map<String, Integer> normalizeTotals(Map<String, Integer> requests) {
        Map<String, Integer> totals = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : requests.entrySet()) {
            String key = normalizeItem(entry.getKey());
            totals.merge(key, entry.getValue(), Integer::sum);
        }
        return totals;
    }

    private static String normalizeItem(String item) {
        return item.contains(":") ? item.substring(item.indexOf(':') + 1) : item;
    }

    private static boolean tryAssignRolls(
            LootPool pool,
            Map<String, Integer> remaining,
            int used,
            int maxRolls
    ) {
        if (remaining.values().stream().allMatch(count -> count <= 0)) {
            return true;
        }
        if (used >= maxRolls) {
            return false;
        }
        for (LootEntry entry : pool.entries()) {
            Map<String, Integer> next = new LinkedHashMap<>(remaining);
            if (next.containsKey(entry.item())) {
                next.put(entry.item(), next.get(entry.item()) - entry.maxCount());
            }
            if (tryAssignRolls(pool, next, used + 1, maxRolls)) {
                return true;
            }
        }
        return false;
    }

    private static void splitSharedItems(
            List<String> sharedItems,
            int index,
            Map<String, Integer> totals,
            Map<String, Set<String>> poolsByItem,
            List<LootPool> pools,
            Map<String, Map<String, Integer>> baseNeeds,
            List<SplitCandidate> out
    ) {
        if (index >= sharedItems.size()) {
            List<PoolAllocation> allocations = new ArrayList<>();
            List<PoolRollUsage> usage = new ArrayList<>();
            for (LootPool pool : pools) {
                Map<String, Integer> needs = baseNeeds.getOrDefault(pool.name(), Map.of());
                allocations.add(new PoolAllocation(pool.name(), Map.copyOf(needs)));
                usage.add(buildPoolUsage(pool, needs));
            }
            out.add(new SplitCandidate(allocations, usage));
            return;
        }

        String item = sharedItems.get(index);
        int total = totals.getOrDefault(item, 0);
        List<LootPool> containingPools = pools.stream()
                .filter(pool -> poolsByItem.getOrDefault(item, Set.of()).contains(pool.name()))
                .toList();

        distributeItem(item, total, 0, containingPools, new int[containingPools.size()], splits -> {
            Map<String, Map<String, Integer>> needs = copyNeeds(baseNeeds);
            for (int i = 0; i < containingPools.size(); i++) {
                if (splits[i] > 0) {
                    needs.get(containingPools.get(i).name()).put(item, splits[i]);
                }
            }
            splitSharedItems(sharedItems, index + 1, totals, poolsByItem, pools, needs, out);
        });
    }

    @FunctionalInterface
    private interface SplitConsumer {
        void accept(int[] splits);
    }

    private static void distributeItem(
            String item,
            int remaining,
            int poolIndex,
            List<LootPool> pools,
            int[] splits,
            SplitConsumer consumer
    ) {
        if (poolIndex >= pools.size()) {
            if (remaining == 0) {
                consumer.accept(splits);
            }
            return;
        }
        LootPool pool = pools.get(poolIndex);
        int maxInPool = pool.maxAchievable(item);
        int maxHere = Math.min(remaining, maxInPool);
        for (int amount = 0; amount <= maxHere; amount++) {
            splits[poolIndex] = amount;
            distributeItem(item, remaining - amount, poolIndex + 1, pools, splits, consumer);
        }
    }

    private static Map<String, Map<String, Integer>> copyNeeds(Map<String, Map<String, Integer>> base) {
        Map<String, Map<String, Integer>> copy = new LinkedHashMap<>();
        for (Map.Entry<String, Map<String, Integer>> entry : base.entrySet()) {
            copy.put(entry.getKey(), new LinkedHashMap<>(entry.getValue()));
        }
        return copy;
    }

    private static int totalRolls(List<PoolRollUsage> usage) {
        return usage.stream().mapToInt(PoolRollUsage::rollsRequired).sum();
    }

    private static List<String> buildPoolErrors(
            List<LootPool> pools,
            Map<String, Integer> totals,
            Map<String, Set<String>> poolsByItem,
            Map<String, Map<String, Integer>> baseNeeds,
            List<String> sharedItems
    ) {
        List<String> errors = new ArrayList<>();
        for (LootPool pool : pools) {
            Map<String, Integer> needs = new LinkedHashMap<>(baseNeeds.getOrDefault(pool.name(), Map.of()));
            PoolRollUsage usage = buildPoolUsage(pool, needs);
            if (usage.overBudget()) {
                errors.add(formatPoolOverBudget(usage));
            }
        }
        if (errors.isEmpty() && !sharedItems.isEmpty()) {
            errors.add(
                    "Requirements cannot be satisfied across "
                            + pools.size()
                            + " loot pools for shared items: "
                            + sharedItems);
        }
        if (errors.isEmpty()) {
            errors.add("Loot requirements exceed per-pool roll limits for this chest table.");
        }
        return errors;
    }

    public static String formatPoolOverBudget(PoolRollUsage usage) {
        return usage.poolLabel()
                + " requires "
                + usage.rollsRequired()
                + " rolls but only "
                + usage.maxRolls()
                + " are possible.";
    }

    private static List<PoolRollUsage> buildOverBudgetUsage(
            List<LootPool> pools,
            Map<String, Map<String, Integer>> baseNeeds
    ) {
        List<PoolRollUsage> usage = new ArrayList<>();
        for (LootPool pool : pools) {
            Map<String, Integer> needs = baseNeeds.getOrDefault(pool.name(), Map.of());
            usage.add(buildPoolUsage(pool, needs));
        }
        return usage;
    }
}
