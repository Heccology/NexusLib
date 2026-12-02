package net.hecco.nexuslib.mixin.loot;

import net.hecco.nexuslib.mixinimpl.loot.INexusLootPool;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;

@Mixin(LootPool.class)
public class LootPoolMixin implements INexusLootPool {
    @Shadow @Final private NumberProvider rolls;
    @Shadow @Final private NumberProvider bonusRolls;
    @Shadow @Final private List<LootPoolEntryContainer> entries;
    @Shadow @Final private List<LootItemCondition> conditions;
    @Shadow @Final private List<LootItemFunction> functions;

    @Override public NumberProvider nexusLib$rolls() { return this.rolls; }
    @Override public NumberProvider nexusLib$bonusRolls() { return this.bonusRolls; }
    @Override public List<LootPoolEntryContainer> nexusLib$entries() { return this.entries; }
    @Override public List<LootItemCondition> nexusLib$conditions() { return this.conditions; }
    @Override public List<LootItemFunction> nexusLib$functions() { return this.functions; }
}
