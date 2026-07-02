package com.mcseed.platform.infra;

public interface JobQueue {

    void enqueue(String jobId);

    /**
     * Blocks up to {@code timeoutSeconds} waiting for a job id.
     *
     * @return next job id, or empty if the timeout elapsed
     */
    java.util.Optional<String> blockingDequeue(int timeoutSeconds);
}
