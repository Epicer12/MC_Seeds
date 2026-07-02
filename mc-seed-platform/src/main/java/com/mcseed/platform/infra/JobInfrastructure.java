package com.mcseed.platform.infra;

import com.mcseed.platform.engine.SeedSearchEngine;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

@ApplicationScoped
public class JobInfrastructure {

    private static final Logger LOG = Logger.getLogger(JobInfrastructure.class.getName());

    private final InfrastructureConfig config = new InfrastructureConfig();
    private JobStore jobStore;
    private JobQueue jobQueue;
    private JedisPool jedisPool;
    private MongoConnectionFactory mongoFactory;
    private QueryCacheStore queryCacheStore;
    private JobArchiveStore jobArchiveStore;
    private ExecutorService workerPool;

    @Inject
    private JobProcessor jobProcessor;

    @PostConstruct
    void start() {
        if (config.useRedis()) {
            jedisPool = createPool(config);
            jobStore = new RedisJobStore(jedisPool, config);
            jobQueue = new RedisJobQueue(jedisPool);
            if (!jobStore.ping()) {
                LOG.log(Level.WARNING,
                        "MCSEED_JOB_STORE=redis but Redis is not reachable at {0}:{1}",
                        new Object[]{config.redisHost(), config.redisPort()});
            } else {
                LOG.info("Redis job store connected at "
                        + config.redisHost() + ":" + config.redisPort());
            }
        } else {
            jobStore = new InMemoryJobStore();
            jobQueue = new InMemoryJobQueue();
            LOG.info("Using in-memory job store (set MCSEED_JOB_STORE=redis for durable jobs)");
        }

        if (config.mongoEnabled()) {
            try {
                mongoFactory = new MongoConnectionFactory(config);
                if (mongoFactory.ping()) {
                    queryCacheStore = new QueryCacheStore(mongoFactory, config);
                    jobArchiveStore = new JobArchiveStore(mongoFactory);
                    LOG.info("MongoDB connected at " + config.mongoUri()
                            + " database=" + config.mongoDatabase());
                } else {
                    LOG.log(Level.WARNING, "MCSEED_MONGO_ENABLED=true but MongoDB ping failed");
                    closeMongoQuietly();
                }
            } catch (RuntimeException ex) {
                LOG.log(Level.WARNING, "MongoDB initialization failed", ex);
                closeMongoQuietly();
            }
        }

        int threads = config.workerThreads();
        workerPool = Executors.newFixedThreadPool(threads);
        for (int i = 0; i < threads; i++) {
            workerPool.submit(this::workerLoop);
        }
        LOG.info("Started " + threads + " search job worker thread(s)");
    }

    @PreDestroy
    void stop() {
        if (workerPool != null) {
            workerPool.shutdownNow();
            try {
                workerPool.awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
        if (jedisPool != null) {
            jedisPool.close();
        }
        closeMongoQuietly();
    }

    private void closeMongoQuietly() {
        if (mongoFactory != null) {
            try {
                mongoFactory.close();
            } catch (RuntimeException ignored) {
                // shutting down
            }
            mongoFactory = null;
            queryCacheStore = null;
            jobArchiveStore = null;
        }
    }

    public InfrastructureConfig config() {
        return config;
    }

    public JobStore jobStore() {
        return jobStore;
    }

    public JobQueue jobQueue() {
        return jobQueue;
    }

    public QueryCacheStore queryCacheStore() {
        return queryCacheStore;
    }

    public JobArchiveStore jobArchiveStore() {
        return jobArchiveStore;
    }

    public boolean redisConfigured() {
        return config.useRedis();
    }

    public boolean redisUp() {
        return config.useRedis() && jobStore != null && jobStore.ping();
    }

    public boolean mongoConfigured() {
        return config.mongoEnabled();
    }

    public boolean mongoUp() {
        return config.mongoEnabled() && mongoFactory != null && mongoFactory.ping();
    }

    private void workerLoop() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                jobQueue.blockingDequeue(5).ifPresent(jobId -> jobProcessor.run(jobId, jobStore, this));
            } catch (Exception ex) {
                if (Thread.currentThread().isInterrupted()) {
                    break;
                }
                LOG.log(Level.WARNING, "Job worker error", ex);
            }
        }
    }

    private static JedisPool createPool(InfrastructureConfig config) {
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        poolConfig.setMaxTotal(16);
        poolConfig.setMaxIdle(8);
        if (config.hasRedisPassword()) {
            return new JedisPool(
                    poolConfig,
                    config.redisHost(),
                    config.redisPort(),
                    2000,
                    config.redisPassword()
            );
        }
        return new JedisPool(poolConfig, config.redisHost(), config.redisPort(), 2000);
    }
}
