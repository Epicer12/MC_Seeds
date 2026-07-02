package com.mcseed.platform.infra;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class QueryFingerprintTest {

    @Test
    void sameQueryDifferentKeyOrderProducesSameFingerprint() {
        JsonObject a = Json.createObjectBuilder()
                .add("version", "1.17.1")
                .add("constraints", Json.createObjectBuilder()
                        .add("operator", "AND")
                        .add("clauses", Json.createArrayBuilder()))
                .add("search", Json.createObjectBuilder()
                        .add("maxResults", 1)
                        .add("maxSeedsToCheck", 100))
                .build();

        JsonObject b = Json.createObjectBuilder()
                .add("search", Json.createObjectBuilder()
                        .add("maxSeedsToCheck", 100)
                        .add("maxResults", 1))
                .add("version", "1.17.1")
                .add("constraints", Json.createObjectBuilder()
                        .add("clauses", Json.createArrayBuilder())
                        .add("operator", "AND"))
                .build();

        assertEquals(QueryFingerprint.of(a), QueryFingerprint.of(b));
    }

    @Test
    void differentQueriesProduceDifferentFingerprints() {
        JsonObject a = Json.createObjectBuilder()
                .add("version", "1.17.1")
                .add("constraints", Json.createObjectBuilder()
                        .add("operator", "AND")
                        .add("clauses", Json.createArrayBuilder()))
                .add("search", Json.createObjectBuilder().add("maxResults", 1))
                .build();

        JsonObject b = Json.createObjectBuilder()
                .add("version", "1.17.1")
                .add("constraints", Json.createObjectBuilder()
                        .add("operator", "AND")
                        .add("clauses", Json.createArrayBuilder()))
                .add("search", Json.createObjectBuilder().add("maxResults", 2))
                .build();

        assertNotEquals(QueryFingerprint.of(a), QueryFingerprint.of(b));
    }
}
