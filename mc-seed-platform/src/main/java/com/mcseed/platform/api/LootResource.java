package com.mcseed.platform.api;

import com.mcseed.platform.model.LootCatalogEntry;
import com.mcseed.platform.model.LootChestPreview;
import com.mcseed.platform.model.LootItemRequirement;
import com.mcseed.platform.model.LootItemStack;
import com.mcseed.platform.model.LootPoolCatalog;
import com.mcseed.platform.model.LootPreviewResult;
import com.mcseed.platform.model.LootValidationResult;
import com.mcseed.platform.model.StructureLootCatalog;
import com.mcseed.platform.model.StructureType;
import com.mcseed.platform.worldgen.LootCatalogService;
import com.mcseed.platform.worldgen.LootEngine;
import com.mcseed.platform.worldgen.LootValidationService;
import com.mcseed.platform.worldgen.MinecraftVersions;
import com.mcseed.platform.worldgen.MinecraftVersions.ResolvedVersion;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
@Path("loot")
@Produces(MediaType.APPLICATION_JSON)
public class LootResource {

    @Inject
    private LootEngine lootEngine;

    @Inject
    private LootCatalogService catalogService;

    @Inject
    private LootValidationService validationService;

    @GET
    @Path("catalog")
    public Response catalog(
            @QueryParam("structure") String structureRaw,
            @QueryParam("version") @DefaultValue("1.17.1") String versionRaw
    ) {
        try {
            StructureType structure = StructureType.fromId(structureRaw);
            ResolvedVersion version = MinecraftVersions.resolve(versionRaw);
            StructureLootCatalog catalog = catalogService.catalog(structure, version.version());
            return Response.ok(LootJson.catalog(catalog)).build();
        } catch (IllegalArgumentException ex) {
            return badRequest(ex.getMessage());
        }
    }

    @POST
    @Path("validate")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response validate(JsonObject body) {
        try {
            String versionRaw = body.getString("version", "1.17.1");
            StructureType structure = StructureType.fromId(body.getString("structure"));
            List<LootItemRequirement> items = parseItems(body.getJsonArray("items"));
            ResolvedVersion version = MinecraftVersions.resolve(versionRaw);
            LootValidationResult result = validationService.validate(
                    structure, version.version(), items);

            JsonObjectBuilder response = Json.createObjectBuilder()
                    .add("feasible", result.feasible())
                    .add("warnings", toStringArray(result.warnings()))
                    .add("errors", toStringArray(result.errors()))
                    .add("poolUsage", poolUsageArray(result.poolUsage()))
                    .add("chestPreview", chestPreviewJson(result.chestPreview()))
                    .add("catalog", LootJson.catalog(result.catalog()));

            if (version.fallback()) {
                response.add("versionWarning", version.warning());
            }
            return Response.ok(response.build()).build();
        } catch (IllegalArgumentException ex) {
            return badRequest(ex.getMessage());
        }
    }

    @GET
    @Path("preview")
    public Response preview(
            @QueryParam("seed") String seedRaw,
            @QueryParam("structure") String structureRaw,
            @QueryParam("chunkX") Integer chunkX,
            @QueryParam("chunkZ") Integer chunkZ,
            @QueryParam("version") @DefaultValue("1.17.1") String versionRaw
    ) {
        try {
            if (seedRaw == null || seedRaw.isBlank()) {
                throw new IllegalArgumentException("seed query parameter is required");
            }
            if (structureRaw == null || structureRaw.isBlank()) {
                throw new IllegalArgumentException("structure query parameter is required");
            }
            if (chunkX == null || chunkZ == null) {
                throw new IllegalArgumentException("chunkX and chunkZ query parameters are required");
            }

            long seed = Long.parseLong(seedRaw.trim());
            StructureType structure = StructureType.fromId(structureRaw);
            ResolvedVersion version = MinecraftVersions.resolve(versionRaw);

            LootPreviewResult result = lootEngine.preview(
                    seed, structure, chunkX, chunkZ, version.version());

            JsonObjectBuilder body = Json.createObjectBuilder()
                    .add("seed", result.seed())
                    .add("structure", result.structure())
                    .add("chunkX", result.chunkX())
                    .add("chunkZ", result.chunkZ())
                    .add("chests", LootJson.chests(result.chests()));

            if (version.fallback()) {
                body.add("versionWarning", version.warning());
            }

            return Response.ok(body.build()).build();
        } catch (NumberFormatException ex) {
            return badRequest("Invalid seed: " + seedRaw);
        } catch (IllegalArgumentException ex) {
            return badRequest(ex.getMessage());
        }
    }

    private static List<LootItemRequirement> parseItems(jakarta.json.JsonArray items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("items array is required");
        }
        List<LootItemRequirement> requirements = new ArrayList<>();
        for (jakarta.json.JsonValue value : items) {
            JsonObject item = value.asJsonObject();
            String pool = item.containsKey("pool") && !item.isNull("pool")
                    ? item.getString("pool")
                    : null;
            requirements.add(new LootItemRequirement(
                    item.getString("item"),
                    item.getInt("minCount", 1),
                    pool
            ));
        }
        return requirements;
    }

    private static JsonArrayBuilder toStringArray(List<String> values) {
        JsonArrayBuilder array = Json.createArrayBuilder();
        for (String value : values) {
            array.add(value);
        }
        return array;
    }

    private static JsonArrayBuilder poolUsageArray(List<com.mcseed.platform.model.PoolUsage> usage) {
        JsonArrayBuilder array = Json.createArrayBuilder();
        if (usage == null) {
            return array;
        }
        for (var pool : usage) {
            JsonArrayBuilder itemRolls = Json.createArrayBuilder();
            if (pool.itemRolls() != null) {
                for (var item : pool.itemRolls()) {
                    itemRolls.add(Json.createObjectBuilder()
                            .add("item", item.item())
                            .add("amount", item.amount())
                            .add("rollsRequired", item.rollsRequired())
                            .add("maxPerRoll", item.maxPerRoll()));
                }
            }
            JsonObjectBuilder obj = Json.createObjectBuilder()
                    .add("name", pool.name())
                    .add("poolLabel", pool.poolLabel())
                    .add("rollLabel", pool.rollLabel())
                    .add("minRollsNeeded", pool.minRollsNeeded())
                    .add("maxRolls", pool.maxRolls())
                    .add("itemRolls", itemRolls);
            if (pool.rollMin() != null) {
                obj.add("rollMin", pool.rollMin());
            }
            array.add(obj);
        }
        return array;
    }

    private static JsonObject chestPreviewJson(com.mcseed.platform.model.ChestPreviewDto preview) {
        if (preview == null) {
            return Json.createObjectBuilder().build();
        }
        JsonArrayBuilder slots = Json.createArrayBuilder();
        for (var slot : preview.slots()) {
            if (slot.item() == null) {
                slots.add(Json.createObjectBuilder().build());
            } else {
                slots.add(Json.createObjectBuilder()
                        .add("item", slot.item())
                        .add("count", slot.count()));
            }
        }
        return Json.createObjectBuilder()
                .add("slots", slots)
                .add("disclaimer", preview.disclaimer())
                .build();
    }

    private static Response badRequest(String message) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(Json.createObjectBuilder().add("error", message).build())
                .build();
    }

    /** JSON helpers for loot API responses. */
    static final class LootJson {
        private LootJson() {}

        static JsonObject catalog(StructureLootCatalog catalog) {
            JsonArrayBuilder pools = Json.createArrayBuilder();
            for (LootPoolCatalog pool : catalog.pools()) {
                JsonArrayBuilder entries = Json.createArrayBuilder();
                for (LootCatalogEntry entry : pool.entries()) {
                    entries.add(Json.createObjectBuilder()
                            .add("item", entry.item())
                            .add("weight", entry.weight())
                            .add("minCount", entry.minCount())
                            .add("maxCount", entry.maxCount())
                            .add("rollChancePercent", round2(entry.rollChancePercent()))
                            .add("chancePerChestInPool", round2(entry.chancePerChestInPool()))
                            .add("maxPerChestInPool", entry.maxPerChestInPool()));
                }
                JsonObjectBuilder rolls = Json.createObjectBuilder()
                        .add("type", pool.rolls().type());
                if (pool.rolls().min() != null) {
                    rolls.add("min", pool.rolls().min());
                }
                if (pool.rolls().max() != null) {
                    rolls.add("max", pool.rolls().max());
                }
                if (pool.rolls().value() != null) {
                    rolls.add("value", pool.rolls().value());
                }
                pools.add(Json.createObjectBuilder()
                        .add("name", pool.name())
                        .add("lootTableId", pool.lootTableId())
                        .add("poolTotalWeight", pool.poolTotalWeight())
                        .add("rolls", rolls)
                        .add("entries", entries));
            }
            JsonArrayBuilder itemSummaries = Json.createArrayBuilder();
            for (var summary : catalog.items()) {
                JsonArrayBuilder poolNames = Json.createArrayBuilder();
                for (String poolName : summary.pools()) {
                    poolNames.add(poolName);
                }
                itemSummaries.add(Json.createObjectBuilder()
                        .add("item", summary.item())
                        .add("maxPerChest", summary.maxPerChest())
                        .add("maxCountPerStack", summary.maxCountPerStack())
                        .add("chancePerChestPercent", round2(summary.chancePerChestPercent()))
                        .add("rollChancePercent", round2(summary.rollChancePercent()))
                        .add("pools", poolNames));
            }
            JsonArrayBuilder tableIds = Json.createArrayBuilder();
            for (String id : catalog.lootTableIds()) {
                tableIds.add(id);
            }
            return Json.createObjectBuilder()
                    .add("structure", catalog.structure())
                    .add("version", catalog.version())
                    .add("lootTableIds", tableIds)
                    .add("referenceUrl", catalog.referenceUrl())
                    .add("chestCount", catalog.chestCount())
                    .add("items", itemSummaries)
                    .add("pools", pools)
                    .build();
        }

        private static double round2(double value) {
            return Math.round(value * 100.0) / 100.0;
        }

        static JsonArrayBuilder chests(List<LootChestPreview> chests) {
            JsonArrayBuilder array = Json.createArrayBuilder();
            for (LootChestPreview chest : chests) {
                JsonObjectBuilder chestObj = Json.createObjectBuilder()
                        .add("lootType", chest.lootType())
                        .add("position", Json.createObjectBuilder()
                                .add("x", chest.x())
                                .add("y", chest.y())
                                .add("z", chest.z()))
                        .add("items", items(chest.items()));
                if (chest.chestType() != null) {
                    chestObj.add("chestType", chest.chestType());
                }
                array.add(chestObj);
            }
            return array;
        }

        static JsonArrayBuilder items(List<LootItemStack> items) {
            JsonArrayBuilder array = Json.createArrayBuilder();
            for (LootItemStack item : items) {
                array.add(Json.createObjectBuilder()
                        .add("item", item.item())
                        .add("count", item.count()));
            }
            return array;
        }
    }
}
