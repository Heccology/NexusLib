package net.hecco.nexuslib.mixinimpl.loot;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;

import java.util.List;
import java.util.Optional;

public interface INexusLootTable {
    List<LootPool> nexusLib$getPoolList();
    List<LootItemFunction> nexusLib$getFuncts();
    Optional<ResourceLocation> nexusLib$sequenceId();
}
