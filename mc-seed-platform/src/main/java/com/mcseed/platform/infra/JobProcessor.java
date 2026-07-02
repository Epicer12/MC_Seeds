package com.mcseed.platform.infra;

import com.mcseed.platform.constraint.ConstraintParser;
import com.mcseed.platform.constraint.ConstraintParser.ParsedQuery;
import com.mcseed.platform.engine.SearchJobListener;
import com.mcseed.platform.engine.SeedSearchEngine;
import com.mcseed.platform.model.SearchJob;
import com.mcseed.platform.model.SearchJobStatus;
import com.mcseed.platform.worldgen.MinecraftVersions;
import com.mcseed.platform.worldgen.MinecraftVersions.ResolvedVersion;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import java.io.StringReader;

@ApplicationScoped
public class JobProcessor {

    private SeedSearchEngine searchEngine;

    protected JobProcessor() {}

    @Inject
    public JobProcessor(SeedSearchEngine searchEngine) {
        this.searchEngine = searchEngine;
    }

    public void run(String jobId, JobStore jobStore, JobInfrastructure infrastructure) {
        JobRecord record = jobStore.find(jobId)
                .orElseThrow(() -> new IllegalStateException("Job not found: " + jobId));

        if (record.status() != SearchJobStatus.QUEUED) {
            return;
        }

        try (var reader = Json.createReader(new StringReader(record.requestJson()))) {
            JsonObject body = reader.readObject();
            ParsedQuery parsed = ConstraintParser.parse(body);
            ResolvedVersion version = MinecraftVersions.resolve(parsed.version());

            SearchJob runtimeJob = toRuntimeJob(record, parsed);
            SearchJobListener listener = job -> sync(record, job, jobStore);

            record.setStatus(SearchJobStatus.RUNNING);
            jobStore.update(record);

            searchEngine.runJob(runtimeJob, version, listener);
            sync(record, runtimeJob, jobStore);
            onTerminal(record, infrastructure);
        } catch (Exception ex) {
            record.setStatus(SearchJobStatus.FAILED);
            record.setErrorMessage(ex.getMessage());
            jobStore.update(record);
            onTerminal(record, infrastructure);
        }
    }

    private void onTerminal(JobRecord record, JobInfrastructure infrastructure) {
        if (record.status() != SearchJobStatus.COMPLETED
                && record.status() != SearchJobStatus.FAILED) {
            return;
        }
        String fingerprint = QueryFingerprint.ofRequestJson(record.requestJson());
        JobArchiveStore archive = infrastructure.jobArchiveStore();
        if (archive != null) {
            archive.archive(record, fingerprint);
        }
        QueryCacheStore cache = infrastructure.queryCacheStore();
        if (cache != null) {
            cache.put(fingerprint, record.jobId(), record.status());
        }
    }

    private static void sync(JobRecord record, SearchJob job, JobStore jobStore) {
        record.setStatus(job.status());
        record.setSeedsExamined(job.seedsExamined());
        record.setErrorMessage(job.errorMessage());
        record.setResults(job.results());
        jobStore.update(record);
    }

    static SearchJob toRuntimeJob(JobRecord record, ParsedQuery parsed) {
        return new SearchJob(
                record.jobId(),
                parsed.version(),
                record.simulatedVersion(),
                record.versionWarning(),
                parsed.constraints(),
                parsed.search()
        );
    }
}
