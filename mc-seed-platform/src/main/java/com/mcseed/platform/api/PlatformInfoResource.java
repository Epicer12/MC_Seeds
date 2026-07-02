package com.mcseed.platform.api;

import com.mcseed.platform.PlatformScope;
import com.mcseed.platform.infra.JobInfrastructure;
import com.mcseed.platform.model.StructureType;
import com.mcseed.platform.worldgen.LootSupport;
import com.mcseed.platform.worldgen.MinecraftVersions;
import com.seedfinding.mccore.state.Dimension;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
@Path("")
@Produces(MediaType.APPLICATION_JSON)
public class PlatformInfoResource {

    @Inject
    private JobInfrastructure jobInfrastructure;

    @GET
    @Path("health")
    public Response health() {
        String jobStore = jobInfrastructure.config().jobStore();
        String redisStatus = jobInfrastructure.redisConfigured()
                ? (jobInfrastructure.redisUp() ? "up" : "down")
                : "n/a";

        String mongoStatus = jobInfrastructure.mongoConfigured()
                ? (jobInfrastructure.mongoUp() ? "up" : "down")
                : "n/a";

        JsonObjectBuilder infra = Json.createObjectBuilder()
                .add("jobStore", jobStore)
                .add("redis", redisStatus)
                .add("mongo", mongoStatus)
                .add("workerThreads", jobInfrastructure.config().workerThreads());

        JsonObject body = Json.createObjectBuilder()
                .add("status", "ok")
                .add("scope", PlatformScope.SCOPE_DESCRIPTION)
                .add("defaultVersion", PlatformScope.DEFAULT_VERSION)
                .add("infrastructure", infra)
                .build();
        return Response.ok(body).build();
    }

    @GET
    @Path("platform")
    public Response platform() {
        JsonObjectBuilder structures = Json.createObjectBuilder();
        structures.add("overworld", structureIdsFor(Dimension.OVERWORLD));
        structures.add("nether", structureIdsFor(Dimension.NETHER));
        structures.add("end", structureIdsFor(Dimension.END));

        JsonObject body = Json.createObjectBuilder()
                .add("scope", PlatformScope.SCOPE_DESCRIPTION)
                .add("defaultVersion", PlatformScope.DEFAULT_VERSION)
                .add("maxSupportedMinor", PlatformScope.MAX_SUPPORTED_1_X_MINOR)
                .add("targetVersion", MinecraftVersions.TARGET_VERSION)
                .add("capabilities", Json.createArrayBuilder()
                        .add("structures")
                        .add("biomes")
                        .add("chest_loot")
                        .add("block_data"))
                .add("structures", structures)
                .add("lootSearchStructures", lootSearchStructureIds())
                .add("lootPreviewStructures", lootPreviewStructureIds())
                .build();
        return Response.ok(body).build();
    }

    private static JsonArrayBuilder lootSearchStructureIds() {
        JsonArrayBuilder array = Json.createArrayBuilder();
        for (StructureType type : LootSupport.searchStructures()) {
            array.add(type.id());
        }
        return array;
    }

    private static JsonArrayBuilder lootPreviewStructureIds() {
        JsonArrayBuilder array = Json.createArrayBuilder();
        for (StructureType type : LootSupport.previewStructures()) {
            array.add(type.id());
        }
        return array;
    }

    private static JsonArrayBuilder structureIdsFor(Dimension dimension) {
        JsonArrayBuilder array = Json.createArrayBuilder();
        for (StructureType type : StructureType.values()) {
            if (type.dimension() == dimension) {
                array.add(type.id());
            }
        }
        return array;
    }
}
