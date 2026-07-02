package com.mcseed.platform.constraint;

import java.util.List;

public record AndConstraint(List<ConstraintNode> clauses) implements ConstraintNode {}
