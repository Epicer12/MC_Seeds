package com.mcseed.platform.api;

import com.mcseed.platform.infra.JobRecord;
import com.mcseed.platform.model.SearchJobStatus;
import com.mcseed.platform.model.SeedMatchResult;
import com.mcseed.platform.model.MatchedLootChest;
import com.mcseed.platform.model.StructureMatch;
import com.mcseed.platform.service.SearchJobService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
@Path("seeds")
@Produces(MediaType.APPLICATION_JSON)
public class SeedSearchResource {

    @Inject
    private SearchJobService jobService;

    @POST
    @Path("query")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response submitQuery(JsonObject body) {
        try {
            JobRecord job = jobService.submit(body);
            JsonObject response = Json.createObjectBuilder()
                    .add("jobId", job.jobId())
                    .add("status", job.status().name().toLowerCase())
                    .add("pollUrl", "/api/v1/seeds/query/" + job.jobId())
                    .add("requestedVersion", job.requestedVersion())
                    .add("simulatedVersion", job.simulatedVersion())
                    .build();
            return Response.accepted(response).build();
        } catch (IllegalStateException ex) {
            return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                    .entity(error(ex.getMessage()))
                    .build();
        } catch (IllegalArgumentException ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(error(ex.getMessage()))
                    .build();
        }
    }

    @GET
    @Path("query/{jobId}")
    public Response getJob(@PathParam("jobId") String jobId) {
        return jobService.find(jobId)
                .map(job -> Response.ok(toJobJson(job)).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND)
                        .entity(error("Job not found: " + jobId))
                        .build());
    }

    private static JsonObject toJobJson(JobRecord job) {
        JsonObjectBuilder builder = Json.createObjectBuilder()
                .add("jobId", job.jobId())
                .add("status", job.status().name().toLowerCase())
                .add("requestedVersion", job.requestedVersion())
                .add("simulatedVersion", job.simulatedVersion())
                .add("progress", Json.createObjectBuilder()
                        .add("seedsExamined", job.seedsExamined()))
                .add("results", toResultsArray(job).build());

        if (job.versionWarning() != null) {
            builder.add("versionWarning", job.versionWarning());
        }
        if (job.status() == SearchJobStatus.FAILED && job.errorMessage() != null) {
            builder.add("error", job.errorMessage());
        }
        return builder.build();
    }

    private static JsonArrayBuilder toResultsArray(JobRecord job) {
        JsonArrayBuilder array = Json.createArrayBuilder();
        for (SeedMatchResult result : job.results()) {
            JsonObjectBuilder seedObj = Json.createObjectBuilder()
                    .add("seed", result.seed())
                    .add("structures", toStructuresArray(result).build());
            array.add(seedObj);
        }
        return array;
    }

    private static JsonArrayBuilder toStructuresArray(SeedMatchResult result) {
        JsonArrayBuilder array = Json.createArrayBuilder();
        for (StructureMatch match : result.structures()) {
            JsonObjectBuilder matchObj = Json.createObjectBuilder()
                    .add("type", match.structure().id())
                    .add("chunkX", match.chunkX())
                    .add("chunkZ", match.chunkZ())
                    .add("x", match.blockX())
                    .add("z", match.blockZ())
                    .add("distanceFromSpawn", match.distanceFromSpawnBlocks());
            if (match.matchedLootChest() != null) {
                matchObj.add("matchedChest", toMatchedChestJson(match.matchedLootChest()));
            }
            array.add(matchObj);
        }
        return array;
    }

    private static JsonObject toMatchedChestJson(MatchedLootChest chest) {
        JsonArrayBuilder items = Json.createArrayBuilder();
        for (var item : chest.items()) {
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

    private static JsonObject error(String message) {
        return Json.createObjectBuilder().add("error", message).build();
    }
}
