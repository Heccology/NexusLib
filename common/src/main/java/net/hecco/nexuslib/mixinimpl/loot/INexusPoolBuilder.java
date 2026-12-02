package net.hecco.nexuslib.mixinimpl.loot;

import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Collection;

public interface INexusPoolBuilder {
    LootPool.Builder nexusLib$addEntry(LootPoolEntryContainer entry);
    LootPool.Builder nexusLib$addEntry(Collection<? extends LootPoolEntryContainer> entries);

    LootPool.Builder nexusLib$addCondition(LootItemCondition condition);
    LootPool.Builder nexusLib$addCondition(Collection<? extends LootItemCondition> conditions);

    LootPool.Builder nexusLib$applyFunction(LootItemFunction function);
    LootPool.Builder nexusLib$applyFunction(Collection<? extends LootItemFunction> functions);

    /** "Deconstructs" a Loot Pool into a builder, allowing for modifications. */
    static LootPool.Builder deconstruct(LootPool pool) {
        LootPool.Builder builder = LootPool.lootPool();

        INexusLootPool impl = ((INexusLootPool)pool);
        INexusPoolBuilder buildimpl = ((INexusPoolBuilder)builder);

        builder.setRolls(impl.nexusLib$rolls());
        builder.setBonusRolls(impl.nexusLib$bonusRolls());

        buildimpl.nexusLib$addEntry(impl.nexusLib$entries());
        buildimpl.nexusLib$addCondition(impl.nexusLib$conditions());
        buildimpl.nexusLib$applyFunction(impl.nexusLib$functions());

        return builder;
    }
}
