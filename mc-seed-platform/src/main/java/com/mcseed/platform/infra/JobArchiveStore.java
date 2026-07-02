package com.mcseed.platform.infra;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Indexes;
import java.time.Instant;
import java.util.Date;
import org.bson.Document;

public final class JobArchiveStore {

    private static final String COLLECTION = "query_jobs";

    private final MongoCollection<Document> collection;

    public JobArchiveStore(MongoConnectionFactory factory) {
        collection = factory.database().getCollection(COLLECTION);
        collection.createIndex(Indexes.ascending("jobId"));
        collection.createIndex(Indexes.ascending("fingerprint"));
        collection.createIndex(Indexes.descending("archivedAt"));
    }

    public void archive(JobRecord record, String fingerprint) {
        Document doc = new Document()
                .append("jobId", record.jobId())
                .append("fingerprint", fingerprint)
                .append("status", record.status().name())
                .append("requestedVersion", record.requestedVersion())
                .append("simulatedVersion", record.simulatedVersion())
                .append("seedsExamined", record.seedsExamined())
                .append("requestJson", record.requestJson())
                .append("jobJson", JobJsonCodec.encode(record))
                .append("archivedAt", Date.from(Instant.now()));
        collection.replaceOne(
                new Document("jobId", record.jobId()),
                doc,
                new com.mongodb.client.model.ReplaceOptions().upsert(true));
    }
}
