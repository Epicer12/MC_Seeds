package com.mcseed.platform.model;

public record LootItemRequirement(String item, int minCount, String pool) {

    public LootItemRequirement(String item, int minCount) {
        this(item, minCount, null);
    }
}
