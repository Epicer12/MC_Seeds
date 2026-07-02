package com.mcseed.platform.loot.model;

public record ItemRollUsage(
        String item,
        int amount,
        int rollsRequired,
        int maxPerRoll
) {}
