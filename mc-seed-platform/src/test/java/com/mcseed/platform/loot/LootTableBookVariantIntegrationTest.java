package com.mcseed.platform.loot;

import com.mcseed.platform.loot.model.LootTable;
import com.mcseed.platform.model.StructureType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LootTableBookVariantIntegrationTest {

    @Test
    void desertPyramidUsesEnchantedBookForEnchantRandomlyRow() {
        LootTable table = LootTableService.load(StructureType.DESERT_PYRAMID);
        assertTrue(
                table.pools().stream()
                        .flatMap(pool -> pool.entries().stream())
                        .anyMatch(entry -> "enchanted_book".equals(entry.item())),
                "desert pyramid pool should expose enchanted_book, not plain book");
        assertFalse(
                table.pools().stream()
                        .flatMap(pool -> pool.entries().stream())
                        .anyMatch(entry -> "book".equals(entry.item())),
                "desert pyramid should not list plain book when JSON row uses enchant_randomly");
    }

    @Test
    void shipwreckMapUsesPlainBookOnly() {
        LootTable table = LootTableService.load(StructureType.SHIPWRECK_MAP);
        assertTrue(
                table.pools().stream()
                        .flatMap(pool -> pool.entries().stream())
                        .anyMatch(entry -> "book".equals(entry.item())),
                "shipwreck map pool should expose plain book");
        assertFalse(
                table.pools().stream()
                        .flatMap(pool -> pool.entries().stream())
                        .anyMatch(entry -> "enchanted_book".equals(entry.item())),
                "shipwreck map should not expose enchanted_book");
    }
}
