package com.mcseed.platform.infra;

import com.mcseed.platform.model.SearchJobStatus;
import com.mcseed.platform.model.SeedMatchResult;
import com.mcseed.platform.model.StructureMatch;
import com.mcseed.platform.model.StructureType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class JobJsonCodecTest {

    @Test
    void roundTripPreservesJobState() {
        JobRecord original = JobRecord.queued(
                "q_abc123",
                "1.17.1",
                "1.17.1",
                null,
                "{\"version\":\"1.17.1\",\"constraints\":{\"operator\":\"AND\",\"clauses\":[]}}"
        );
        original.setStatus(SearchJobStatus.RUNNING);
        original.setSeedsExamined(42L);
        original.addResult(new SeedMatchResult(
                12345L,
                java.util.List.of(new StructureMatch(
                        StructureType.DESERT_PYRAMID,
                        1, 2, 16, 32,
                        100.0
                ))
        ));

        JobRecord decoded = JobJsonCodec.decode(JobJsonCodec.encode(original));

        assertEquals(original.jobId(), decoded.jobId());
        assertEquals(SearchJobStatus.RUNNING, decoded.status());
        assertEquals(42L, decoded.seedsExamined());
        assertNull(decoded.versionWarning());
        assertEquals(1, decoded.results().size());
        assertEquals(12345L, decoded.results().get(0).seed());
        assertEquals(
                StructureType.DESERT_PYRAMID,
                decoded.results().get(0).structures().get(0).structure()
        );
    }
}
