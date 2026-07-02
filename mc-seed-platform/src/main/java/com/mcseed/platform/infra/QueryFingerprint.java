package com.mcseed.platform.infra;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonValue;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;

/** Stable SHA-256 fingerprint for seed query request bodies (cache key). */
public final class QueryFingerprint {

    private QueryFingerprint() {}

    public static String of(JsonObject body) {
        return sha256(canonicalJson(body));
    }

    public static String ofRequestJson(String requestJson) {
        try (var reader = Json.createReader(new java.io.StringReader(requestJson))) {
            return of(reader.readObject());
        }
    }

    static String canonicalJson(JsonObject object) {
        return canonicalizeObject(object).toString();
    }

    private static JsonObject canonicalizeObject(JsonObject object) {
        Map<String, JsonValue> sorted = new TreeMap<>();
        for (var entry : object.entrySet()) {
            sorted.put(entry.getKey(), canonicalizeValue(entry.getValue()));
        }
        JsonObjectBuilder builder = Json.createObjectBuilder();
        for (var entry : sorted.entrySet()) {
            builder.add(entry.getKey(), entry.getValue());
        }
        return builder.build();
    }

    private static JsonValue canonicalizeValue(JsonValue value) {
        return switch (value.getValueType()) {
            case OBJECT -> canonicalizeObject(value.asJsonObject());
            case ARRAY -> {
                var array = value.asJsonArray();
                var builder = Json.createArrayBuilder();
                for (JsonValue item : array) {
                    builder.add(canonicalizeValue(item));
                }
                yield builder.build();
            }
            default -> value;
        };
    }

    private static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 not available", ex);
        }
    }
}
