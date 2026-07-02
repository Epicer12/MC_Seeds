package com.mcseed.platform.loot;

import com.mcseed.platform.loot.model.ChestPreview;
import com.mcseed.platform.loot.model.ConstraintResult;
import com.mcseed.platform.loot.model.LootPool;
import com.mcseed.platform.loot.model.LootTable;
import com.mcseed.platform.loot.model.PoolAllocation;
import com.mcseed.platform.loot.model.PreviewStack;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Generates one valid Minecraft chest visualization from a successful constraint result.
 */
public final class ChestPreviewGenerator {

    private ChestPreviewGenerator() {}

    public static ChestPreview generate(LootTable table, ConstraintResult result) {
        return generate(table, result, new Random(0L));
    }

    public static ChestPreview generate(LootTable table, ConstraintResult result, Random random) {
        if (!result.feasible() || result.allocations().isEmpty()) {
            return new ChestPreview(Collections.nCopies(ChestPreview.CHEST_SIZE, null), ChestPreview.DEFAULT_DISCLAIMER);
        }

        List<PreviewStack> stacks = new ArrayList<>();
        for (PoolAllocation allocation : result.allocations()) {
            LootPool pool = table.poolByName(allocation.poolName()).orElse(null);
            if (pool == null) {
                continue;
            }
            for (Map.Entry<String, Integer> entry : allocation.amounts().entrySet()) {
                if (entry.getValue() > 0) {
                    stacks.addAll(splitIntoStacks(entry.getKey(), entry.getValue(), pool.maxPerRoll(entry.getKey())));
                }
            }
        }

        List<PreviewStack> slots = placeInChest(stacks, random);
        return new ChestPreview(slots, ChestPreview.DEFAULT_DISCLAIMER);
    }

    /**
     * Split a total item count into valid Minecraft stacks (largest stacks first).
     */
    public static List<PreviewStack> splitIntoStacks(String item, int total, int maxPerStack) {
        List<PreviewStack> stacks = new ArrayList<>();
        if (total <= 0 || maxPerStack <= 0) {
            return stacks;
        }
        int remaining = total;
        while (remaining > 0) {
            int size = Math.min(remaining, maxPerStack);
            stacks.add(new PreviewStack(item, size));
            remaining -= size;
        }
        return stacks;
    }

    static List<PreviewStack> placeInChest(List<PreviewStack> stacks, Random random) {
        List<PreviewStack> slots = new ArrayList<>(Collections.nCopies(ChestPreview.CHEST_SIZE, null));
        if (stacks.isEmpty()) {
            return slots;
        }

        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < ChestPreview.CHEST_SIZE; i++) {
            indices.add(i);
        }
        Collections.shuffle(indices, random);

        int placeCount = Math.min(stacks.size(), ChestPreview.CHEST_SIZE);
        for (int i = 0; i < placeCount; i++) {
            slots.set(indices.get(i), stacks.get(i));
        }
        return slots;
    }

    /** Build totals map from requirement list for convenience. */
    public static Map<String, Integer> toTotals(Map<String, Integer> requests) {
        Map<String, Integer> totals = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : requests.entrySet()) {
            String key = entry.getKey().contains(":")
                    ? entry.getKey().substring(entry.getKey().indexOf(':') + 1)
                    : entry.getKey();
            totals.merge(key, entry.getValue(), Integer::sum);
        }
        return totals;
    }
}
