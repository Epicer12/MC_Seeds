package com.mcseed.platform.model;

import java.util.List;

public record SeedMatchResult(
        long seed,
        List<StructureMatch> structures
) {}
