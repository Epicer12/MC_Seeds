package com.mcseed.platform.loot;

import com.mcseed.platform.loot.model.ChestPreview;
import com.mcseed.platform.loot.model.ConstraintResult;
import com.mcseed.platform.loot.model.LootTable;
import com.mcseed.platform.loot.model.PoolRollUsage;
import com.mcseed.platform.loot.model.PreviewStack;
import com.mcseed.platform.model.LootItemRequirement;
import com.mcseed.platform.model.StructureType;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class LootConstraintService {

    public record Evaluation(
            LootTable table,
            ConstraintResult constraint,
            ChestPreview preview
    ) {}

    public LootTable loadTable(StructureType structure) {
        return LootTableService.load(structure);
    }

    public Evaluation evaluate(StructureType structure, List<LootItemRequirement> requirements) {
        LootTable table = loadTable(structure);
        ConstraintResult constraint = usesPoolPins(requirements)
                ? ConstraintEngine.validatePoolPinned(table, toPoolNeeds(table, requirements))
                : ConstraintEngine.validate(table, toTotals(requirements));
        ChestPreview preview = constraint.feasible()
                ? ChestPreviewGenerator.generate(table, constraint)
                : emptyPreview();
        return new Evaluation(table, constraint, preview);
    }

    public Map<String, Integer> toTotals(List<LootItemRequirement> requirements) {
        Map<String, Integer> totals = new LinkedHashMap<>();
        if (requirements == null) {
            return totals;
        }
        for (LootItemRequirement requirement : requirements) {
            String normalized = normalize(requirement.item());
            totals.merge(normalized, requirement.minCount(), Integer::sum);
        }
        return totals;
    }

    public Map<String, Map<String, Integer>> toPoolNeeds(
            LootTable table,
            List<LootItemRequirement> requirements
    ) {
        Map<String, Map<String, Integer>> poolNeeds = new LinkedHashMap<>();
        for (var pool : table.pools()) {
            poolNeeds.put(pool.name(), new LinkedHashMap<>());
        }
        if (requirements == null) {
            return poolNeeds;
        }
        for (LootItemRequirement requirement : requirements) {
            if (requirement.pool() == null || requirement.pool().isBlank()) {
                continue;
            }
            poolNeeds
                    .computeIfAbsent(requirement.pool(), ignored -> new LinkedHashMap<>())
                    .merge(normalize(requirement.item()), requirement.minCount(), Integer::sum);
        }
        return poolNeeds;
    }

    public boolean usesPoolPins(List<LootItemRequirement> requirements) {
        if (requirements == null) {
            return false;
        }
        return requirements.stream().anyMatch(r -> r.pool() != null && !r.pool().isBlank());
    }

    public int maxObtainable(StructureType structure, String itemId) {
        return loadTable(structure).maxObtainable(normalize(itemId));
    }

    public int maxObtainableInPool(StructureType structure, String poolName, String itemId) {
        LootTable table = loadTable(structure);
        return table.poolByName(poolName)
                .map(pool -> pool.maxAchievable(normalize(itemId)))
                .orElse(0);
    }

    public List<PoolRollUsage> poolUsage(ConstraintResult result) {
        return result.poolUsage();
    }

    private static ChestPreview emptyPreview() {
        return new ChestPreview(
                java.util.Collections.nCopies(ChestPreview.CHEST_SIZE, null),
                ChestPreview.DEFAULT_DISCLAIMER
        );
    }

    private static String normalize(String item) {
        return item.contains(":") ? item.substring(item.indexOf(':') + 1) : item;
    }
}
