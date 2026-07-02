package com.mcseed.platform.worldgen;

import com.seedfinding.mcfeature.loot.item.Item;
import com.seedfinding.mcfeature.loot.item.Items;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class LootItemResolver {

    private static final Map<String, Item> BY_NAME = new HashMap<>();

    static {
        for (Field field : Items.class.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            if (!Item.class.isAssignableFrom(field.getType())) {
                continue;
            }
            try {
                Item item = (Item) field.get(null);
                if (item == null) {
                    continue;
                }
                String name = item.getName();
                BY_NAME.put(normalize(name), item);
                BY_NAME.put(normalize(field.getName()), item);
            } catch (IllegalAccessException ignored) {
                // skip
            }
        }
    }

    private LootItemResolver() {}

    private static final Map<String, String> LOOT_SEARCH_ALIASES = Map.of(
            "buried_treasure_map", "map",
            "enchanted_book", "book"
    );

    public static Item resolve(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("item id is required");
        }
        String normalized = normalize(raw);
        String lookup = LOOT_SEARCH_ALIASES.getOrDefault(normalized, normalized);
        Item item = BY_NAME.get(lookup);
        if (item == null) {
            throw new IllegalArgumentException("Unknown item: " + raw);
        }
        return item;
    }

    public static String itemId(Item item) {
        return normalize(item.getName());
    }

    public static String normalize(String raw) {
        String value = raw.trim().toLowerCase(Locale.ROOT);
        if (value.startsWith("minecraft:")) {
            value = value.substring("minecraft:".length());
        }
        return value.replace('-', '_');
    }
}
