package com.mcseed.platform.infra;

import com.mcseed.platform.model.SearchJobStatus;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import org.bson.Document;

public final class QueryCacheStore {

    private static final String COLLECTION = "query_cache";

    private final MongoCollection<Document> collection;
    private final int ttlDays;

    public QueryCacheStore(MongoConnectionFactory factory, InfrastructureConfig config) {
        collection = factory.database().getCollection(COLLECTION);
        ttlDays = config.mongoCacheTtlDays();
        ensureIndexes();
    }

    private void ensureIndexes() {
        collection.createIndex(Indexes.ascending("fingerprint"), new IndexOptions().unique(true));
        collection.createIndex(
                Indexes.ascending("createdAt"),
                new IndexOptions().expireAfter((long) ttlDays, java.util.concurrent.TimeUnit.DAYS));
    }

    public Optional<String> findJobId(String fingerprint) {
        Document doc = collection.find(new Document("fingerprint", fingerprint)).first();
        if (doc == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(doc.getString("jobId"));
    }

    public void put(String fingerprint, String jobId, SearchJobStatus status) {
        Document doc = new Document()
                .append("fingerprint", fingerprint)
                .append("jobId", jobId)
                .append("status", status.name())
                .append("createdAt", Date.from(Instant.now()));
        collection.replaceOne(
                new Document("fingerprint", fingerprint),
                doc,
                new com.mongodb.client.model.ReplaceOptions().upsert(true));
    }
}
