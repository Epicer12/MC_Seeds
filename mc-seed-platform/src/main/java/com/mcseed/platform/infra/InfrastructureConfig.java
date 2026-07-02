package com.mcseed.platform.infra;

/**
 * Reads MCSEED_* from JVM system properties first, then environment variables.
 */
public final class InfrastructureConfig {

    public static final String JOB_STORE_MEMORY = "memory";
    public static final String JOB_STORE_REDIS = "redis";

    private final String jobStore;
    private final String redisHost;
    private final int redisPort;
    private final String redisPassword;
    private final int workerThreads;
    private final int jobTtlSeconds;
    private final boolean mongoEnabled;
    private final String mongoUri;
    private final String mongoDatabase;
    private final int mongoCacheTtlDays;

    public InfrastructureConfig() {
        jobStore = read("MCSEED_JOB_STORE", JOB_STORE_MEMORY).toLowerCase();
        redisHost = read("MCSEED_REDIS_HOST", "localhost");
        redisPort = parseInt(read("MCSEED_REDIS_PORT", "6379"), 6379);
        redisPassword = read("MCSEED_REDIS_PASSWORD", "");
        workerThreads = Math.max(1, parseInt(read("MCSEED_WORKER_THREADS", "2"), 2));
        jobTtlSeconds = Math.max(60, parseInt(read("MCSEED_JOB_TTL_SECONDS", "86400"), 86400));
        mongoEnabled = parseBoolean(read("MCSEED_MONGO_ENABLED", "false"));
        mongoUri = read("MCSEED_MONGO_URI", "mongodb://localhost:27017");
        mongoDatabase = read("MCSEED_MONGO_DATABASE", "mcseed");
        mongoCacheTtlDays = Math.max(1, parseInt(read("MCSEED_MONGO_CACHE_TTL_DAYS", "7"), 7));
    }

    public boolean useRedis() {
        return JOB_STORE_REDIS.equals(jobStore);
    }

    public boolean mongoEnabled() {
        return mongoEnabled;
    }

    public String jobStore() {
        return jobStore;
    }

    public String redisHost() {
        return redisHost;
    }

    public int redisPort() {
        return redisPort;
    }

    public String redisPassword() {
        return redisPassword;
    }

    public boolean hasRedisPassword() {
        return redisPassword != null && !redisPassword.isBlank();
    }

    public int workerThreads() {
        return workerThreads;
    }

    public int jobTtlSeconds() {
        return jobTtlSeconds;
    }

    public String mongoUri() {
        return mongoUri;
    }

    public String mongoDatabase() {
        return mongoDatabase;
    }

    public int mongoCacheTtlDays() {
        return mongoCacheTtlDays;
    }

    private static String read(String key, String defaultValue) {
        String property = System.getProperty(key);
        if (property != null && !property.isBlank()) {
            return property.trim();
        }
        String env = System.getenv(key);
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        return defaultValue;
    }

    private static int parseInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private static boolean parseBoolean(String value) {
        return "true".equalsIgnoreCase(value.trim())
                || "1".equals(value.trim())
                || "yes".equalsIgnoreCase(value.trim());
    }
}
