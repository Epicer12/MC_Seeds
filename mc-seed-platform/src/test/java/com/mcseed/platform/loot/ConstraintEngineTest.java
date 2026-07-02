package com.mcseed.platform.loot;

import com.mcseed.platform.loot.model.ConstraintResult;
import com.mcseed.platform.loot.model.LootTable;
import com.mcseed.platform.model.StructureType;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConstraintEngineTest {

    private static LootTable desertPyramid;

    @BeforeAll
    static void loadTable() {
        desertPyramid = LootTableService.load(StructureType.DESERT_PYRAMID);
    }

    @Test
    void fourNotchApplesOnlyIsFeasible() {
        ConstraintResult result = ConstraintEngine.validate(
                desertPyramid, Map.of("enchanted_golden_apple", 4));
        assertTrue(result.feasible(), () -> String.join("; ", result.errors()));
    }

    @Test
    void fourNotchApplesPlusEightDiamondsIsInfeasible() {
        ConstraintResult result = ConstraintEngine.validate(
                desertPyramid,
                Map.of(
                        "enchanted_golden_apple", 4,
                        "diamond", 8));
        assertFalse(result.feasible());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("requires 5 rolls")));
    }

    @Test
    void twoNotchApplesAndTwoDiamondsIsFeasible() {
        ConstraintResult result = ConstraintEngine.validate(
                desertPyramid,
                Map.of(
                        "enchanted_golden_apple", 2,
                        "diamond", 2));
        assertTrue(result.feasible(), () -> String.join("; ", result.errors()));
    }

    @Test
    void thirteenDiamondsRejectedByMaxObtainable() {
        ConstraintResult result = ConstraintEngine.validate(
                desertPyramid, Map.of("diamond", 13));
        assertFalse(result.feasible());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("Maximum obtainable diamond is 12")));
    }

    @Test
    void eightEachSandStringGunpowderRottenBoneIsFeasible() {
        Map<String, Integer> reqs = new LinkedHashMap<>();
        reqs.put("sand", 8);
        reqs.put("string", 8);
        reqs.put("gunpowder", 8);
        reqs.put("rotten_flesh", 8);
        reqs.put("bone", 8);
        ConstraintResult result = ConstraintEngine.validate(desertPyramid, reqs);
        assertTrue(result.feasible(), () -> String.join("; ", result.errors()));
    }

    @Test
    void thirtyThreeSandIsInfeasible() {
        ConstraintResult result = ConstraintEngine.validate(
                desertPyramid, Map.of("sand", 33));
        assertFalse(result.feasible());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("Maximum obtainable sand is 32")));
    }

    @Test
    void chestPreviewGeneratesStacks() {
        ConstraintResult result = ConstraintEngine.validate(
                desertPyramid, Map.of("diamond", 8));
        assertTrue(result.feasible());
        var preview = ChestPreviewGenerator.generate(desertPyramid, result);
        long diamondStacks = preview.slots().stream()
                .filter(s -> s != null && "diamond".equals(s.item()))
                .count();
        assertTrue(diamondStacks >= 3);
    }

    @Test
    void poolPinnedRottenFleshFromTwoPoolsIsFeasible() {
        Map<String, Map<String, Integer>> poolNeeds = new LinkedHashMap<>();
        poolNeeds.put("desert_pyramid_pool_1", Map.of("rotten_flesh", 2));
        poolNeeds.put("desert_pyramid_pool_2", Map.of("rotten_flesh", 8));
        ConstraintResult result = ConstraintEngine.validatePoolPinned(desertPyramid, poolNeeds);
        assertTrue(result.feasible(), () -> String.join("; ", result.errors()));
        assertEquals(2, result.allocations().size());
    }

    @Test
    void poolPinnedSandUsesPoolTwoLimitOnly() {
        Map<String, Map<String, Integer>> poolNeeds = new LinkedHashMap<>();
        poolNeeds.put("desert_pyramid_pool_2", Map.of("sand", 32));
        ConstraintResult result = ConstraintEngine.validatePoolPinned(desertPyramid, poolNeeds);
        assertTrue(result.feasible(), () -> String.join("; ", result.errors()));
    }
}
