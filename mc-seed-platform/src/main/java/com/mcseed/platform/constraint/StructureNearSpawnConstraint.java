package com.mcseed.platform.constraint;

import com.mcseed.platform.model.StructureType;

public record StructureNearSpawnConstraint(
        StructureType structure,
        int maxDistanceBlocks
) implements ConstraintNode {}
