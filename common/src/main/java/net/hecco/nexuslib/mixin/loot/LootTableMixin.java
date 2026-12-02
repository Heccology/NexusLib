package net.hecco.nexuslib.mixin.loot;

import net.hecco.nexuslib.mixinimpl.loot.INexusLootTable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;
import java.util.Optional;

@Mixin(LootTable.class)
public class LootTableMixin implements INexusLootTable {
    @Shadow @Final private List<LootPool> pools;
    @Shadow @Final private List<LootItemFunction> functions;
    @Shadow @Final private Optional<ResourceLocation> randomSequence;

    @Override public List<LootPool> nexusLib$getPoolList() { return this.pools; }
    @Override public List<LootItemFunction> nexusLib$getFuncts() { return this.functions; }
    @Override public Optional<ResourceLocation> nexusLib$sequenceId() { return this.randomSequence; }
}