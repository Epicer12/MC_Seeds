package com.mcseed.platform.engine;

import com.mcseed.platform.constraint.ConstraintEvaluator;
import com.mcseed.platform.constraint.ConstraintNode;
import com.mcseed.platform.model.SearchJob;
import com.mcseed.platform.model.SearchOptions;
import com.mcseed.platform.model.SeedMatchResult;
import com.mcseed.platform.worldgen.LootConstraintEvaluator;
import com.mcseed.platform.worldgen.MinecraftVersions.ResolvedVersion;
import com.mcseed.platform.worldgen.StructureEngine;
import com.seedfinding.mccore.version.MCVersion;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;

@ApplicationScoped
public class SeedSearchEngine {

    private StructureEngine structureEngine;
    private LootConstraintEvaluator lootConstraintEvaluator;

    /** Required for CDI @ApplicationScoped proxy creation. */
    protected SeedSearchEngine() {}

    @Inject
    public SeedSearchEngine(
            StructureEngine structureEngine,
            LootConstraintEvaluator lootConstraintEvaluator
    ) {
        this.structureEngine = structureEngine;
        this.lootConstraintEvaluator = lootConstraintEvaluator;
    }

    public void runJob(SearchJob job, ResolvedVersion version) {
        runJob(job, version, null);
    }

    public void runJob(SearchJob job, ResolvedVersion version, SearchJobListener listener) {
        ConstraintEvaluator evaluator = new ConstraintEvaluator(
                structureEngine, lootConstraintEvaluator);
        MCVersion mcVersion = version.version();
        SearchOptions options = job.options();
        ConstraintNode constraints = job.constraints();

        long end = options.effectiveEnd();
        int maxResults = options.maxResults();

        job.setStatus(com.mcseed.platform.model.SearchJobStatus.RUNNING);
        reportProgress(job, listener);

        for (long seed = options.seedStart(); seed < end; seed++) {
            long examined = seed - options.seedStart() + 1;
            job.setSeedsExamined(examined);

            var matches = evaluator.evaluate(
                    constraints, seed, mcVersion, options.requireBiomeAndTerrain());
            if (matches.isPresent()) {
                job.addResult(new SeedMatchResult(seed, matches.get()));
                reportProgress(job, listener);
                if (job.results().size() >= maxResults) {
                    break;
                }
            } else if (listener != null && examined % 1000 == 0) {
                reportProgress(job, listener);
            }
        }

        job.setStatus(com.mcseed.platform.model.SearchJobStatus.COMPLETED);
        reportProgress(job, listener);
    }

    private static void reportProgress(SearchJob job, SearchJobListener listener) {
        if (listener != null) {
            listener.onProgress(job);
        }
    }
}
