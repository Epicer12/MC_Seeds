package com.mcseed.platform.service;



import com.mcseed.platform.constraint.ConstraintParser;

import com.mcseed.platform.constraint.ConstraintParser.ParsedQuery;

import com.mcseed.platform.infra.JobInfrastructure;

import com.mcseed.platform.infra.JobRecord;

import com.mcseed.platform.infra.QueryCacheStore;

import com.mcseed.platform.infra.QueryFingerprint;

import com.mcseed.platform.model.SearchJobStatus;

import com.mcseed.platform.worldgen.MinecraftVersions;

import com.mcseed.platform.worldgen.MinecraftVersions.ResolvedVersion;

import jakarta.enterprise.context.ApplicationScoped;

import jakarta.inject.Inject;

import jakarta.json.JsonObject;

import java.util.Optional;

import java.util.UUID;



@ApplicationScoped

public class SearchJobService {



    private JobInfrastructure infrastructure;



    /** Required for CDI @ApplicationScoped proxy creation. */

    protected SearchJobService() {}



    @Inject

    public SearchJobService(JobInfrastructure infrastructure) {

        this.infrastructure = infrastructure;

    }



    public JobRecord submit(JsonObject body) {

        if (infrastructure.redisConfigured() && !infrastructure.redisUp()) {

            throw new IllegalStateException(

                    "Redis job store is configured but Redis is not reachable");

        }



        String fingerprint = QueryFingerprint.of(body);

        QueryCacheStore cache = infrastructure.queryCacheStore();

        if (cache != null) {

            Optional<String> cachedJobId = cache.findJobId(fingerprint);

            if (cachedJobId.isPresent()) {

                Optional<JobRecord> cached = infrastructure.jobStore().find(cachedJobId.get());

                if (cached.isPresent()) {

                    JobRecord record = cached.get();

                    if (record.status() == SearchJobStatus.COMPLETED

                            || record.status() == SearchJobStatus.RUNNING

                            || record.status() == SearchJobStatus.QUEUED) {

                        return record;

                    }

                }

            }

        }



        ParsedQuery parsed = ConstraintParser.parse(body);

        ResolvedVersion version = MinecraftVersions.resolve(parsed.version());



        String jobId = "q_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);

        JobRecord record = JobRecord.queued(

                jobId,

                parsed.version(),

                version.version().toString(),

                version.fallback() ? version.warning() : null,

                body.toString()

        );



        infrastructure.jobStore().save(record);

        infrastructure.jobQueue().enqueue(jobId);

        return record;

    }



    public Optional<JobRecord> find(String jobId) {

        return infrastructure.jobStore().find(jobId);

    }

}

