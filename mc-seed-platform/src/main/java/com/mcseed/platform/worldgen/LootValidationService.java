package com.mcseed.platform.worldgen;

import com.mcseed.platform.loot.ConstraintEngine;
import com.mcseed.platform.loot.LootConstraintService;
import com.mcseed.platform.loot.model.ChestPreview;
import com.mcseed.platform.loot.model.PreviewStack;
import com.mcseed.platform.model.ChestPreviewDto;
import com.mcseed.platform.model.ChestPreviewSlotDto;
import com.mcseed.platform.model.LootItemRequirement;
import com.mcseed.platform.model.LootValidationResult;
import com.mcseed.platform.model.PoolUsage;
import com.mcseed.platform.model.StructureLootCatalog;
import com.mcseed.platform.model.StructureType;
import com.seedfinding.mccore.version.MCVersion;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class LootValidationService {

    @Inject
    private LootCatalogService catalogService;

    @Inject
    private LootConstraintService constraintService;

    public LootValidationResult validate(
            StructureType structure,
            MCVersion version,
            List<LootItemRequirement> requirements
    ) {
        StructureLootCatalog catalog = catalogService.catalog(structure, version);
        List<String> warnings = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        if (requirements == null || requirements.isEmpty()) {
            errors.add("At least one loot item requirement is required");
            return new LootValidationResult(false, warnings, errors, catalog, List.of(), emptyPreview());
        }

        List<String> itemIds = requirements.stream().map(LootItemRequirement::item).toList();
        if (!catalogService.allItemsShareLootTable(catalog, itemIds)) {
            errors.add(
                    "All requested items must be obtainable from a single chest loot table. "
                            + "Some items only appear in different shipwreck (or other) chest types.");
        }

        var knownItems = catalogService.catalogItemIds(catalog);
        for (LootItemRequirement requirement : requirements) {
            String normalized = LootItemResolver.normalize(requirement.item());
            try {
                LootItemResolver.resolve(requirement.item());
            } catch (IllegalArgumentException ex) {
                errors.add(ex.getMessage());
                continue;
            }
            if (!knownItems.contains(normalized)) {
                errors.add("Item not in " + structure.id() + " loot tables: " + requirement.item());
                continue;
            }
            if (requirement.minCount() < 1) {
                errors.add("minCount must be at least 1 for item: " + requirement.item());
            }

            int maxFeasible = requirement.pool() != null && !requirement.pool().isBlank()
                    ? constraintService.maxObtainableInPool(structure, requirement.pool(), normalized)
                    : constraintService.maxObtainable(structure, normalized);
            double chestChance = chestChanceForRequirement(catalog, requirement, normalized);
            if (requirement.minCount() > maxFeasible) {
                if (requirement.pool() != null && !requirement.pool().isBlank()) {
                    errors.add(ConstraintEngine.formatMaxObtainableInPool(
                            normalized,
                            maxFeasible,
                            formatPoolLabel(requirement.pool())));
                } else {
                    errors.add(ConstraintEngine.formatMaxObtainable(normalized, maxFeasible));
                }
            } else if (chestChance > 0 && chestChance < 5.0) {
                warnings.add(
                        requirement.minCount() + "x " + requirement.item()
                                + " is rare (~" + String.format("%.1f", chestChance) + "% chance per chest).");
            } else if (requirement.minCount() > maxFeasible / 2) {
                warnings.add(
                        requirement.minCount() + "x " + requirement.item()
                                + " is demanding; upper bound per chest is " + maxFeasible + ".");
            }
        }

        var evaluation = constraintService.evaluate(structure, requirements);
        errors.addAll(evaluation.constraint().errors());

        List<PoolUsage> poolUsage = evaluation.constraint().poolUsage().stream()
                .map(p -> new PoolUsage(
                        p.poolName(),
                        p.poolLabel(),
                        p.rollLabel(),
                        p.rollsRequired(),
                        p.maxRolls(),
                        p.rollMin(),
                        p.itemRolls().stream()
                                .map(i -> new com.mcseed.platform.model.ItemRollUsage(
                                        i.item(), i.amount(), i.rollsRequired(), i.maxPerRoll()))
                                .toList()
                ))
                .toList();

        ChestPreviewDto preview = toPreviewDto(evaluation.preview());
        boolean feasible = errors.isEmpty();
        return new LootValidationResult(feasible, warnings, errors, catalog, poolUsage, preview);
    }

    private static ChestPreviewDto emptyPreview() {
        List<ChestPreviewSlotDto> slots = new ArrayList<>();
        for (int i = 0; i < ChestPreview.CHEST_SIZE; i++) {
            slots.add(new ChestPreviewSlotDto(null, null));
        }
        return new ChestPreviewDto(slots, ChestPreview.DEFAULT_DISCLAIMER);
    }

    private static ChestPreviewDto toPreviewDto(ChestPreview preview) {
        List<ChestPreviewSlotDto> slots = new ArrayList<>();
        for (PreviewStack stack : preview.slots()) {
            if (stack == null) {
                slots.add(new ChestPreviewSlotDto(null, null));
            } else {
                slots.add(new ChestPreviewSlotDto(stack.item(), stack.count()));
            }
        }
        return new ChestPreviewDto(slots, preview.disclaimer());
    }

    private static double chestChanceForRequirement(
            StructureLootCatalog catalog,
            LootItemRequirement requirement,
            String normalizedItem
    ) {
        if (requirement.pool() != null && !requirement.pool().isBlank()) {
            for (var pool : catalog.pools()) {
                if (!pool.name().equals(requirement.pool())) {
                    continue;
                }
                for (var entry : pool.entries()) {
                    if (entry.item().equals(normalizedItem)) {
                        return entry.chancePerChestInPool();
                    }
                }
            }
            return 0.0;
        }
        return catalog.items().stream()
                .filter(s -> s.item().equals(normalizedItem))
                .mapToDouble(s -> s.chancePerChestPercent())
                .findFirst()
                .orElse(0.0);
    }

    private static String formatPoolLabel(String poolName) {
        var match = java.util.regex.Pattern.compile("^(.+)_pool_(\\d+)$").matcher(poolName);
        if (!match.matches()) {
            return poolName;
        }
        return "Pool " + match.group(2);
    }
}
