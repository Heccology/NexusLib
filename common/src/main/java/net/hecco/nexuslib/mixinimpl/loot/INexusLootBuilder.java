package net.hecco.nexuslib.mixinimpl.loot;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

@NonExtendable
public interface INexusLootBuilder
{
    LootTable.Builder nexusLib$addPools(List<LootPool> list);
    LootTable.Builder nexusLib$addFuncts(List<? extends LootItemFunction> list);

    /** Modifies all loot pools in a loot table using the provided consumer. */
    LootTable.Builder nexusLib$withAll(Consumer<? super LootPool.Builder> modifier);

    /** "Deconstructs" a Loot Table into a builder, allowing for modifications. */
    static LootTable.Builder deconstruct(LootTable table) {
        LootTable.Builder builder = LootTable.lootTable();
        builder.setParamSet(table.getParamSet());

        INexusLootTable impl = ((INexusLootTable)table);
        INexusLootBuilder buildimpl = ((INexusLootBuilder)builder);

        buildimpl.nexusLib$addPools(impl.nexusLib$getPoolList());
        buildimpl.nexusLib$addFuncts(impl.nexusLib$getFuncts());

        Optional<ResourceLocation> sequence = impl.nexusLib$sequenceId();
        sequence.ifPresent(builder::setRandomSequence);

        return builder;
    }
}
