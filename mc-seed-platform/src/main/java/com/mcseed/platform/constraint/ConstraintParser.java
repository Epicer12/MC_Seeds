package com.mcseed.platform.constraint;

import com.mcseed.platform.model.LootItemRequirement;
import com.mcseed.platform.model.SearchOptions;
import com.mcseed.platform.model.StructureType;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import java.util.ArrayList;
import java.util.List;

public final class ConstraintParser {

    private ConstraintParser() {}

    public static ParsedQuery parse(JsonObject root) {
        String version = root.getString("version", "1.17.1");
        JsonObject constraints = root.getJsonObject("constraints");
        if (constraints == null) {
            throw new IllegalArgumentException("constraints object is required");
        }
        ConstraintNode node = parseNode(constraints);
        SearchOptions options = parseSearch(root.getJsonObject("search"));
        return new ParsedQuery(version, node, options);
    }

    private static SearchOptions parseSearch(JsonObject search) {
        if (search == null) {
            return SearchOptions.defaults();
        }
        int maxResults = search.getInt("maxResults", SearchOptions.DEFAULT_MAX_RESULTS);
        long maxSeeds = search.getInt("maxSeedsToCheck", (int) SearchOptions.DEFAULT_MAX_SEEDS);
        long seedStart = search.containsKey("seedStart")
                ? search.getJsonNumber("seedStart").longValue()
                : 0L;
        long seedEnd = search.containsKey("seedEnd")
                ? search.getJsonNumber("seedEnd").longValue()
                : seedStart + maxSeeds;
        boolean requireBiome = search.getBoolean("requireBiomeAndTerrain", true);
        return new SearchOptions(maxResults, maxSeeds, seedStart, seedEnd, requireBiome);
    }

    private static ConstraintNode parseNode(JsonObject obj) {
        String operator = obj.getString("operator", "AND").toUpperCase();
        JsonArray clauses = obj.getJsonArray("clauses");
        if (clauses == null || clauses.isEmpty()) {
            throw new IllegalArgumentException("constraints.clauses must not be empty");
        }
        List<ConstraintNode> children = new ArrayList<>();
        for (JsonValue value : clauses) {
            children.add(parseClause(value.asJsonObject()));
        }
        return switch (operator) {
            case "AND" -> new AndConstraint(children);
            default -> throw new IllegalArgumentException("Unsupported operator: " + operator);
        };
    }

    private static ConstraintNode parseClause(JsonObject clause) {
        String type = clause.getString("type");
        return switch (type) {
            case "structure_near_spawn" -> new StructureNearSpawnConstraint(
                    StructureType.fromId(clause.getString("structure")),
                    clause.getInt("maxDistanceBlocks", 300)
            );
            case "structure_loot_near_spawn" -> new StructureLootNearSpawnConstraint(
                    StructureType.fromId(clause.getString("structure")),
                    clause.getInt("maxDistanceBlocks", 300),
                    parseLootItems(clause.getJsonArray("items"))
            );
            default -> throw new IllegalArgumentException("Unsupported clause type: " + type);
        };
    }

    private static List<LootItemRequirement> parseLootItems(JsonArray items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("structure_loot_near_spawn requires a non-empty items array");
        }
        List<LootItemRequirement> requirements = new ArrayList<>();
        for (JsonValue value : items) {
            JsonObject item = value.asJsonObject();
            requirements.add(new LootItemRequirement(
                    item.getString("item"),
                    item.getInt("minCount", 1)
            ));
        }
        return requirements;
    }

    public record ParsedQuery(String version, ConstraintNode constraints, SearchOptions search) {}
}
