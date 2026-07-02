package com.mcseed.platform.worldgen;

import com.mcseed.platform.model.StructureType;
import com.seedfinding.mccore.state.Dimension;
import com.seedfinding.mcfeature.structure.Mineshaft;
import com.seedfinding.mcfeature.structure.RegionStructure;
import com.seedfinding.mcfeature.structure.Stronghold;

/**
 * Wrapper for SeedFinding structure instances that use different placement algorithms.
 */
public sealed interface StructureBinding permits StructureBinding.Region, StructureBinding.Mineshaft, StructureBinding.Stronghold {

    StructureType type();

    Dimension dimension();

    record Region(StructureType type, Dimension dimension, RegionStructure<?, ?> structure)
            implements StructureBinding {}

    record Mineshaft(StructureType type, com.seedfinding.mcfeature.structure.Mineshaft structure)
            implements StructureBinding {

        @Override
        public Dimension dimension() {
            return Dimension.OVERWORLD;
        }
    }

    record Stronghold(StructureType type, com.seedfinding.mcfeature.structure.Stronghold structure)
            implements StructureBinding {

        @Override
        public Dimension dimension() {
            return Dimension.OVERWORLD;
        }
    }
}
