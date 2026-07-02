package com.mcseed.platform.infra;

import com.mcseed.platform.constraint.ConstraintNode;
import com.mcseed.platform.model.SearchJob;
import com.mcseed.platform.model.SearchOptions;
import java.util.Optional;

public interface JobStore {

    void save(JobRecord record);

    Optional<JobRecord> find(String jobId);

    void update(JobRecord record);

    /** @return true if the backing store is reachable */
    boolean ping();
}
