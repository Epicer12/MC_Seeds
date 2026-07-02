package com.mcseed.platform.infra;

import com.mcseed.platform.model.LootItemStack;
import com.mcseed.platform.model.MatchedLootChest;
import com.mcseed.platform.model.SearchJobStatus;
import com.mcseed.platform.model.SeedMatchResult;
import com.mcseed.platform.model.StructureMatch;
import com.mcseed.platform.model.StructureType;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.json.JsonValue;
import java.io.StringReader;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public final class JobJsonCodec {

    private JobJsonCodec() {}

    public static String encode(JobRecord record) {
        JsonObject json = Json.createObjectBuilder()
                .add("jobId", record.jobId())
                .add("requestedVersion", record.requestedVersion())
                .add("simulatedVersion", record.simulatedVersion())
                .add("versionWarning", record.versionWarning() == null
                        ? JsonValue.NULL
                        : Json.createValue(record.versionWarning()))
                .add("requestJson", record.requestJson())
                .add("createdAt", record.createdAt().toString())
                .add("status", record.status().name())
                .add("seedsExamined", record.seedsExamined())
                .add("errorMessage", record.errorMessage() == null
                        ? JsonValue.NULL
                        : Json.createValue(record.errorMessage()))
                .add("results", encodeResults(record.results()))
                .build();
        return json.toString();
    }

    public static JobRecord decode(String json) {
        try (JsonReader reader = Json.createReader(new StringReader(json))) {
            JsonObject obj = reader.readObject();
            String versionWarning = obj.isNull("versionWarning")
                    ? null
                    : obj.getString("versionWarning");
            String errorMessage = obj.isNull("errorMessage")
                    ? null
                    : obj.getString("errorMessage");
            return new JobRecord(
                    obj.getString("jobId"),
                    obj.getString("requestedVersion"),
                    obj.getString("simulatedVersion"),
                    versionWarning,
                    obj.getString("requestJson"),
                    Instant.parse(obj.getString("createdAt")),
                    SearchJobStatus.valueOf(obj.getString("status")),
                    obj.getJsonNumber("seedsExamined").longValue(),
                    errorMessage,
                    decodeResults(obj.getJsonArray("results"))
            );
        }
    }

    private static JsonArray encodeResults(List<SeedMatchResult> results) {
        var builder = Json.createArrayBuilder();
        for (SeedMatchResult result : results) {
            var structures = Json.createArrayBuilder();
            for (StructureMatch match : result.structures()) {
                var matchObj = Json.createObjectBuilder()
                        .add("type", match.structure().id())
                        .add("chunkX", match.chunkX())
                        .add("chunkZ", match.chunkZ())
                        .add("blockX", match.blockX())
                        .add("blockZ", match.blockZ())
                        .add("distanceFromSpawn", match.distanceFromSpawnBlocks());
                if (match.matchedLootChest() != null) {
                    matchObj.add("matchedChest", encodeMatchedChest(match.matchedLootChest()));
                }
                structures.add(matchObj);
            }
            builder.add(Json.createObjectBuilder()
                    .add("seed", result.seed())
                    .add("structures", structures));
        }
        return builder.build();
    }

    private static JsonObject encodeMatchedChest(MatchedLootChest chest) {
        var items = Json.createArrayBuilder();
        for (LootItemStack item : chest.items()) {
            items.add(Json.createObjectBuilder()
                    .add("item", item.item())
                    .add("count", item.count()));
        }
        return Json.createObjectBuilder()
                .add("lootType", chest.lootType())
                .add("chestIndex", chest.chestIndex())
                .add("position", Json.createObjectBuilder()
                        .add("x", chest.x())
                        .add("y", chest.y())
                        .add("z", chest.z()))
                .add("items", items)
                .build();
    }

    private static List<SeedMatchResult> decodeResults(JsonArray array) {
        List<SeedMatchResult> results = new ArrayList<>();
        for (JsonValue value : array) {
            JsonObject seedObj = value.asJsonObject();
            long seed = seedObj.getJsonNumber("seed").longValue();
            List<StructureMatch> structures = new ArrayList<>();
            for (JsonValue structVal : seedObj.getJsonArray("structures")) {
                structures.add(decodeStructureMatch(structVal.asJsonObject()));
            }
            results.add(new SeedMatchResult(seed, structures));
        }
        return results;
    }

    private static StructureMatch decodeStructureMatch(JsonObject obj) {
        MatchedLootChest chest = obj.containsKey("matchedChest")
                ? decodeMatchedChest(obj.getJsonObject("matchedChest"))
                : null;
        return new StructureMatch(
                StructureType.fromId(obj.getString("type")),
                obj.getInt("chunkX"),
                obj.getInt("chunkZ"),
                obj.getInt("blockX"),
                obj.getInt("blockZ"),
                obj.getJsonNumber("distanceFromSpawn").doubleValue(),
                chest
        );
    }

    private static MatchedLootChest decodeMatchedChest(JsonObject obj) {
        JsonObject pos = obj.getJsonObject("position");
        List<LootItemStack> items = new ArrayList<>();
        for (JsonValue itemVal : obj.getJsonArray("items")) {
            JsonObject item = itemVal.asJsonObject();
            items.add(new LootItemStack(item.getString("item"), item.getInt("count")));
        }
        return new MatchedLootChest(
                obj.getString("lootType"),
                obj.getInt("chestIndex"),
                pos.getInt("x"),
                pos.getInt("y"),
                pos.getInt("z"),
                items
        );
    }
}
