package com.mcseed.platform.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class LootTableJsonLoaderVariantTest {

    @Test
    void explorationMapBecomesBuriedTreasureMap() {
        assertEquals(
                "buried_treasure_map",
                LootTableJsonLoader.resolveCatalogItemId(
                        "map",
                        jakarta.json.Json.createArrayBuilder()
                                .add(jakarta.json.Json.createObjectBuilder()
                                        .add("function", "minecraft:exploration_map"))
                                .build()));
    }

    @Test
    void plainMapStaysMap() {
        assertEquals("map", LootTableJsonLoader.resolveCatalogItemId("map", null));
    }

    @Test
    void enchantRandomlyOnBookBecomesEnchantedBook() {
        assertEquals(
                "enchanted_book",
                LootTableJsonLoader.resolveCatalogItemId(
                        "book",
                        jakarta.json.Json.createArrayBuilder()
                                .add(jakarta.json.Json.createObjectBuilder()
                                        .add("function", "minecraft:enchant_randomly"))
                                .build()));
    }

    @Test
    void plainBookStaysBook() {
        assertEquals(
                "book",
                LootTableJsonLoader.resolveCatalogItemId(
                        "book",
                        jakarta.json.Json.createArrayBuilder()
                                .add(jakarta.json.Json.createObjectBuilder()
                                        .add("function", "minecraft:set_count")
                                        .add("count", 1))
                                .build()));
    }
}
