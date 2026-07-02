package com.mcseed.platform.infra;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public final class MongoConnectionFactory implements AutoCloseable {

    private final MongoClient client;
    private final MongoDatabase database;

    public MongoConnectionFactory(InfrastructureConfig config) {
        client = MongoClients.create(config.mongoUri());
        database = client.getDatabase(config.mongoDatabase());
    }

    public MongoDatabase database() {
        return database;
    }

    public boolean ping() {
        try {
            database().runCommand(new org.bson.Document("ping", 1));
            return true;
        } catch (RuntimeException ex) {
            return false;
        }
    }

    @Override
    public void close() {
        client.close();
    }
}
