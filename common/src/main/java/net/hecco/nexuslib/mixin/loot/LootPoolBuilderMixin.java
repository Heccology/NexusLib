package net.hecco.nexuslib.mixin.loot;

import com.google.common.collect.ImmutableList;
import net.hecco.nexuslib.mixinimpl.loot.INexusPoolBuilder;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Collection;

@Mixin(LootPool.Builder.class)
public class LootPoolBuilderMixin implements INexusPoolBuilder {
    @Shadow @Final private ImmutableList.Builder<LootPoolEntryContainer> entries;
    @Shadow @Final private ImmutableList.Builder<LootItemCondition> conditions;
    @Shadow @Final private ImmutableList.Builder<LootItemFunction> functions;

    @Override
    public LootPool.Builder nexusLib$addEntry(LootPoolEntryContainer entry) {
        this.entries.add(entry);
        return (LootPool.Builder)(Object)this;
    }

    @Override
    public LootPool.Builder nexusLib$addEntry(Collection<? extends LootPoolEntryContainer> entries) {
        this.entries.addAll(entries);
        return (LootPool.Builder)(Object)this;
    }

    @Override
    public LootPool.Builder nexusLib$addCondition(LootItemCondition condition) {
        this.conditions.add(condition);
        return (LootPool.Builder)(Object)this;
    }

    @Override
    public LootPool.Builder nexusLib$addCondition(Collection<? extends LootItemCondition> conditions) {
        this.conditions.addAll(conditions);
        return (LootPool.Builder)(Object)this;
    }

    @Override
    public LootPool.Builder nexusLib$applyFunction(LootItemFunction function) {
        this.functions.add(function);
        return (LootPool.Builder)(Object)this;
    }

    @Override
    public LootPool.Builder nexusLib$applyFunction(Collection<? extends LootItemFunction> functions) {
        this.functions.addAll(functions);
        return (LootPool.Builder)(Object)this;
    }
}
