package com.mcseed.platform.infra;

import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/** In-memory queue used only when job store is memory (inline worker pool). */
public final class InMemoryJobQueue implements JobQueue {

    private final BlockingQueue<String> queue = new LinkedBlockingQueue<>();

    @Override
    public void enqueue(String jobId) {
        queue.offer(jobId);
    }

    @Override
    public Optional<String> blockingDequeue(int timeoutSeconds) {
        try {
            String jobId = queue.poll(timeoutSeconds, TimeUnit.SECONDS);
            return Optional.ofNullable(jobId);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        }
    }
}
