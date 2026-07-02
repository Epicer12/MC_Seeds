package com.mcseed.platform.constraint;

import com.mcseed.platform.model.LootItemRequirement;
import com.mcseed.platform.model.StructureType;
import java.util.List;

public record StructureLootNearSpawnConstraint(
        StructureType structure,
        int maxDistanceBlocks,
        List<LootItemRequirement> items
) implements ConstraintNode {}
