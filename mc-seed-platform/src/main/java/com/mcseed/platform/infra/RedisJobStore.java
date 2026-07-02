package com.mcseed.platform.infra;

import java.util.Optional;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

public final class RedisJobStore implements JobStore {

    static final String JOB_KEY_PREFIX = "mcseed:job:";

    private final JedisPool pool;
    private final int jobTtlSeconds;

    public RedisJobStore(JedisPool pool, InfrastructureConfig config) {
        this.pool = pool;
        this.jobTtlSeconds = config.jobTtlSeconds();
    }

    @Override
    public void save(JobRecord record) {
        write(record);
    }

    @Override
    public Optional<JobRecord> find(String jobId) {
        try (Jedis jedis = pool.getResource()) {
            String json = jedis.get(jobKey(jobId));
            if (json == null || json.isBlank()) {
                return Optional.empty();
            }
            return Optional.of(JobJsonCodec.decode(json));
        }
    }

    @Override
    public void update(JobRecord record) {
        write(record);
    }

    @Override
    public boolean ping() {
        try (Jedis jedis = pool.getResource()) {
            return "PONG".equalsIgnoreCase(jedis.ping());
        } catch (RuntimeException ex) {
            return false;
        }
    }

    private void write(JobRecord record) {
        String json = JobJsonCodec.encode(record);
        try (Jedis jedis = pool.getResource()) {
            jedis.setex(jobKey(record.jobId()), jobTtlSeconds, json);
        }
    }

    static String jobKey(String jobId) {
        return JOB_KEY_PREFIX + jobId;
    }
}
