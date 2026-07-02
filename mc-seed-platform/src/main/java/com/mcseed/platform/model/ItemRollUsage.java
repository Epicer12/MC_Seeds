package com.mcseed.platform.model;

public record ItemRollUsage(
        String item,
        int amount,
        int rollsRequired,
        int maxPerRoll
) {}
