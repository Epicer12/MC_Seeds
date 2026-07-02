package com.mcseed.platform.loot;

import com.mcseed.platform.loot.model.LootEntry;
import com.mcseed.platform.loot.model.LootPool;
import com.mcseed.platform.loot.model.LootTable;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonNumber;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Parses official Minecraft loot table JSON into generic {@link LootTable} models.
 * No structure-specific logic — only JSON shape.
 */
public final class LootTableJsonLoader {

    private LootTableJsonLoader() {}

    public static LootTable loadFromClasspath(String lootTableId, String jsonFileName) {
        JsonObject root = readJson(jsonFileName);
        return parse(lootTableId, root);
    }

    public static LootTable parse(String lootTableId, JsonObject root) {
        List<LootPool> pools = new ArrayList<>();
        JsonArray poolArray = root.getJsonArray("pools");
        if (poolArray != null) {
            int index = 0;
            for (JsonValue poolValue : poolArray) {
                pools.add(parsePool(poolValue.asJsonObject(), lootTableId, index++));
            }
        }
        return new LootTable(lootTableId, pools);
    }

    private static JsonObject readJson(String fileName) {
        String resourcePath = "/libs/loot/" + fileName;
        InputStream stream = LootTableJsonLoader.class.getResourceAsStream(resourcePath);
        if (stream == null) {
            throw new IllegalStateException("Missing loot resource: " + resourcePath);
        }
        try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return Json.createReader(reader).readObject();
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to read loot JSON: " + fileName, ex);
        }
    }

    private static LootPool parsePool(JsonObject pool, String tableId, int index) {
        String baseName = tableId.contains("/")
                ? tableId.substring(tableId.lastIndexOf('/') + 1)
                : tableId;
        String poolName = baseName + "_pool_" + (index + 1);

        Integer rollMin = null;
        Integer rollMax = null;
        Integer rollFixed = null;
        JsonValue rollsValue = pool.get("rolls");
        if (rollsValue != null && rollsValue.getValueType() == JsonValue.ValueType.NUMBER) {
            rollFixed = (int) Math.floor(((JsonNumber) rollsValue).doubleValue());
        } else if (rollsValue != null && rollsValue.getValueType() == JsonValue.ValueType.OBJECT) {
            JsonObject rolls = rollsValue.asJsonObject();
            if ("minecraft:uniform".equals(rolls.getString("type", ""))) {
                rollMin = (int) Math.floor(rolls.getJsonNumber("min").doubleValue());
                rollMax = (int) Math.floor(rolls.getJsonNumber("max").doubleValue());
            }
        }

        JsonArray entries = pool.getJsonArray("entries");
        List<JsonObject> entryObjects = new ArrayList<>();
        if (entries != null) {
            for (JsonValue value : entries) {
                entryObjects.add(value.asJsonObject());
            }
        }

        int totalWeight = entryObjects.stream()
                .mapToInt(entry -> entry.containsKey("weight") ? entry.getInt("weight") : 1)
                .sum();

        List<LootEntry> lootEntries = new ArrayList<>();
        for (JsonObject entry : entryObjects) {
            if ("minecraft:empty".equals(entry.getString("type", ""))) {
                continue;
            }
            String baseItem = itemId(entry.getString("name", ""));
            String item = resolveCatalogItemId(baseItem, entry.getJsonArray("functions"));
            int weight = entry.containsKey("weight") ? entry.getInt("weight") : 1;
            CountRange count = parseSetCount(entry.getJsonArray("functions"));
            lootEntries.add(new LootEntry(item, weight, count.min(), count.max()));
        }

        return new LootPool(poolName, index, rollMin, rollMax, rollFixed, totalWeight, lootEntries);
    }

    private static CountRange parseSetCount(JsonArray functions) {
        if (functions == null) {
            return new CountRange(1, 1);
        }
        for (JsonValue value : functions) {
            JsonObject fn = value.asJsonObject();
            if (!"minecraft:set_count".equals(fn.getString("function", ""))) {
                continue;
            }
            JsonValue count = fn.get("count");
            if (count == null) {
                continue;
            }
            if (count.getValueType() == JsonValue.ValueType.NUMBER) {
                int n = (int) Math.floor(((JsonNumber) count).doubleValue());
                return new CountRange(n, n);
            }
            JsonObject countObj = count.asJsonObject();
            if ("minecraft:uniform".equals(countObj.getString("type", ""))) {
                int min = (int) Math.floor(countObj.getJsonNumber("min").doubleValue());
                int max = (int) Math.floor(countObj.getJsonNumber("max").doubleValue());
                return new CountRange(min, max);
            }
        }
        return new CountRange(1, 1);
    }

    private static String itemId(String name) {
        return name.startsWith("minecraft:") ? name.substring("minecraft:".length()) : name;
    }

    /**
     * Distinct catalog ids for loot rows that share a base item id but differ in-game
     * (e.g. exploration map vs empty map, enchanted book vs book).
     */
    static String resolveCatalogItemId(String baseItem, JsonArray functions) {
        if (functions == null || functions.isEmpty()) {
            return baseItem;
        }
        boolean explorationMap = false;
        boolean enchantedBook = false;
        for (JsonValue value : functions) {
            JsonObject fn = value.asJsonObject();
            String function = fn.getString("function", "");
            if ("minecraft:exploration_map".equals(function)) {
                explorationMap = true;
            }
            if ("book".equals(baseItem)
                    && ("minecraft:enchant_randomly".equals(function)
                            || "minecraft:enchant_with_levels".equals(function))) {
                enchantedBook = true;
            }
        }
        if (explorationMap && "map".equals(baseItem)) {
            return "buried_treasure_map";
        }
        if (enchantedBook) {
            return "enchanted_book";
        }
        return baseItem;
    }

    private record CountRange(int min, int max) {}
}
