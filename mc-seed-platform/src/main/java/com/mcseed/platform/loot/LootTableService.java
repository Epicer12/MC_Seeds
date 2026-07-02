package com.mcseed.platform.loot;

import com.mcseed.platform.loot.model.LootPool;
import com.mcseed.platform.loot.model.LootTable;
import com.mcseed.platform.model.StructureType;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads {@link LootTable} instances for platform structures from registered JSON sources.
 */
public final class LootTableService {

    private LootTableService() {}

    public static LootTable load(StructureType structure) {
        List<LootTableSource.Source> sources = LootTableSource.sourcesFor(structure);
        if (sources.size() == 1) {
            LootTableSource.Source source = sources.getFirst();
            return LootTableJsonLoader.loadFromClasspath(source.lootTableId(), source.jsonFile());
        }

        List<LootPool> allPools = new ArrayList<>();
        String primaryId = sources.getFirst().lootTableId();
        for (LootTableSource.Source source : sources) {
            LootTable table = LootTableJsonLoader.loadFromClasspath(source.lootTableId(), source.jsonFile());
            allPools.addAll(table.pools());
        }
        return new LootTable(primaryId, allPools);
    }

    public static int chestCount(StructureType structure) {
        return LootTableSource.sourcesFor(structure).stream()
                .mapToInt(LootTableSource.Source::chestCount)
                .max()
                .orElse(1);
    }
}
