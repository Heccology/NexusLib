package net.hecco.nexuslib.mixinimpl.loot;

import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

import java.util.List;

public interface INexusLootPool {
    NumberProvider nexusLib$rolls();
    NumberProvider nexusLib$bonusRolls();
    List<LootPoolEntryContainer> nexusLib$entries();
    List<LootItemCondition> nexusLib$conditions();
    List<LootItemFunction> nexusLib$functions();
}