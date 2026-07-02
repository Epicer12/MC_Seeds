package com.mcseed.platform.infra;

import com.mcseed.platform.model.SearchJobStatus;
import com.mcseed.platform.model.SeedMatchResult;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Serializable job state persisted in memory or Redis.
 */
public final class JobRecord {

    private final String jobId;
    private final String requestedVersion;
    private final String simulatedVersion;
    private final String versionWarning;
    private final String requestJson;
    private final Instant createdAt;

    private volatile SearchJobStatus status;
    private volatile long seedsExamined;
    private volatile String errorMessage;
    private final List<SeedMatchResult> results = new ArrayList<>();

    public JobRecord(
            String jobId,
            String requestedVersion,
            String simulatedVersion,
            String versionWarning,
            String requestJson,
            Instant createdAt,
            SearchJobStatus status,
            long seedsExamined,
            String errorMessage,
            List<SeedMatchResult> results
    ) {
        this.jobId = jobId;
        this.requestedVersion = requestedVersion;
        this.simulatedVersion = simulatedVersion;
        this.versionWarning = versionWarning;
        this.requestJson = requestJson;
        this.createdAt = createdAt;
        this.status = status;
        this.seedsExamined = seedsExamined;
        this.errorMessage = errorMessage;
        if (results != null) {
            this.results.addAll(results);
        }
    }

    public static JobRecord queued(
            String jobId,
            String requestedVersion,
            String simulatedVersion,
            String versionWarning,
            String requestJson
    ) {
        return new JobRecord(
                jobId,
                requestedVersion,
                simulatedVersion,
                versionWarning,
                requestJson,
                Instant.now(),
                SearchJobStatus.QUEUED,
                0L,
                null,
                List.of()
        );
    }

    public String jobId() {
        return jobId;
    }

    public String requestedVersion() {
        return requestedVersion;
    }

    public String simulatedVersion() {
        return simulatedVersion;
    }

    public String versionWarning() {
        return versionWarning;
    }

    public String requestJson() {
        return requestJson;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public SearchJobStatus status() {
        return status;
    }

    public void setStatus(SearchJobStatus status) {
        this.status = status;
    }

    public long seedsExamined() {
        return seedsExamined;
    }

    public void setSeedsExamined(long seedsExamined) {
        this.seedsExamined = seedsExamined;
    }

    public String errorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public List<SeedMatchResult> results() {
        synchronized (results) {
            return List.copyOf(results);
        }
    }

    public void setResults(List<SeedMatchResult> newResults) {
        synchronized (results) {
            results.clear();
            results.addAll(newResults);
        }
    }

    public void addResult(SeedMatchResult result) {
        synchronized (results) {
            results.add(result);
        }
    }
}
