package com.mcseed.platform.constraint;

import com.mcseed.platform.model.StructureType;
import java.util.List;

/**
 * Root of a constraint expression tree (AND groups and leaf clauses).
 */
public sealed interface ConstraintNode
        permits AndConstraint, StructureNearSpawnConstraint, StructureLootNearSpawnConstraint {
}
