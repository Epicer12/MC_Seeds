package com.mcseed.platform.infra;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryJobStore implements JobStore {

    private final Map<String, JobRecord> jobs = new ConcurrentHashMap<>();

    @Override
    public void save(JobRecord record) {
        jobs.put(record.jobId(), record);
    }

    @Override
    public Optional<JobRecord> find(String jobId) {
        return Optional.ofNullable(jobs.get(jobId));
    }

    @Override
    public void update(JobRecord record) {
        jobs.put(record.jobId(), record);
    }

    @Override
    public boolean ping() {
        return true;
    }
}
