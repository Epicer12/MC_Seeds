package com.mcseed.platform.worldgen;

import com.mcseed.platform.model.RollCatalog;
import java.util.List;

public final class LootProbabilityCalculator {

    private LootProbabilityCalculator() {}

    public static double rollChancePercent(int weight, int poolTotalWeight) {
        if (poolTotalWeight <= 0 || weight <= 0) {
            return 0.0;
        }
        return 100.0 * weight / poolTotalWeight;
    }

    /** Probability of at least one hit in a pool opening, given per-roll hit rate p (0..1). */
    public static double chanceAtLeastOneInPool(double pRoll, RollCatalog rolls) {
        if (pRoll <= 0.0) {
            return 0.0;
        }
        double probabilityNone = 0.0;
        if ("uniform".equals(rolls.type()) && rolls.min() != null && rolls.max() != null) {
            int min = rolls.min();
            int max = rolls.max();
            int options = max - min + 1;
            if (options <= 0) {
                return 0.0;
            }
            for (int rollsCount = min; rollsCount <= max; rollsCount++) {
                probabilityNone += (1.0 / options) * Math.pow(1.0 - pRoll, rollsCount);
            }
        } else if ("constant".equals(rolls.type()) && rolls.value() != null) {
            probabilityNone = Math.pow(1.0 - pRoll, rolls.value());
        }
        return 1.0 - probabilityNone;
    }

    /** Independent pools: P(hit in any pool) = 1 - product(1 - P_pool). */
    public static double combinePools(List<Double> poolChances) {
        double probabilityNone = 1.0;
        for (double poolChance : poolChances) {
            probabilityNone *= (1.0 - poolChance);
        }
        return 1.0 - probabilityNone;
    }

    public static int maxRolls(RollCatalog rolls) {
        return switch (rolls.type()) {
            case "uniform" -> rolls.max() != null ? rolls.max() : 0;
            case "constant" -> rolls.value() != null ? rolls.value() : 0;
            default -> 0;
        };
    }
}
