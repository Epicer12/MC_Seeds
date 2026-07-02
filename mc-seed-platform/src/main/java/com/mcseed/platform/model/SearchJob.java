package com.mcseed.platform.model;

import com.mcseed.platform.constraint.ConstraintNode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public final class SearchJob {

    private final String jobId;
    private final String requestedVersion;
    private final String simulatedVersion;
    private final String versionWarning;
    private final ConstraintNode constraints;
    private final SearchOptions options;
    private final Instant createdAt;

    private volatile SearchJobStatus status = SearchJobStatus.QUEUED;
    private volatile long seedsExamined;
    private volatile String errorMessage;
    private final List<SeedMatchResult> results = new ArrayList<>();

    public SearchJob(
            String jobId,
            String requestedVersion,
            String simulatedVersion,
            String versionWarning,
            ConstraintNode constraints,
            SearchOptions options
    ) {
        this.jobId = jobId;
        this.requestedVersion = requestedVersion;
        this.simulatedVersion = simulatedVersion;
        this.versionWarning = versionWarning;
        this.constraints = constraints;
        this.options = options;
        this.createdAt = Instant.now();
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

    public ConstraintNode constraints() {
        return constraints;
    }

    public SearchOptions options() {
        return options;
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

    public void addResult(SeedMatchResult result) {
        synchronized (results) {
            results.add(result);
        }
    }
}
