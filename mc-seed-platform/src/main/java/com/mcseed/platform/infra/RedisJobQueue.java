package com.mcseed.platform.infra;

import java.util.List;
import java.util.Optional;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

public final class RedisJobQueue implements JobQueue {

    static final String QUEUE_KEY = "mcseed:queue:search";

    private final JedisPool pool;

    public RedisJobQueue(JedisPool pool) {
        this.pool = pool;
    }

    @Override
    public void enqueue(String jobId) {
        try (Jedis jedis = pool.getResource()) {
            jedis.lpush(QUEUE_KEY, jobId);
        }
    }

    @Override
    public Optional<String> blockingDequeue(int timeoutSeconds) {
        try (Jedis jedis = pool.getResource()) {
            List<String> response = jedis.brpop(timeoutSeconds, QUEUE_KEY);
            if (response == null || response.size() < 2) {
                return Optional.empty();
            }
            return Optional.of(response.get(1));
        }
    }
}
