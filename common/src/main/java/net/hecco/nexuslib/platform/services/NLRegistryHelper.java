package net.hecco.nexuslib.platform.services;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.serialization.MapCodec;
import net.hecco.nexuslib.lib.util.ItemGroupAddition;
import net.hecco.nexuslib.mixin.FireBlockSetFlammableInvoker;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import org.jetbrains.annotations.NotNull;
import oshi.util.tuples.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public interface NLRegistryHelper {

    <T> Supplier<T> register(String modid, String id, Registry<T> registry, Supplier<T> supplier);

    <T> Holder<T> registerForHolder(String modid, String id, Registry<T> registry, Supplier<T> holder);

    @SuppressWarnings("unchecked")
    default <T extends Block> Supplier<T> registerBlock(String modid, String id, Supplier<T> block) {
        Supplier<T> registeredBlock = register(modid, id, (Registry<T>) BuiltInRegistries.BLOCK, block);
        register(modid, id, BuiltInRegistries.ITEM, () -> new BlockItem(registeredBlock.get(), new Item.Properties()));
        return registeredBlock;
    }

    @SuppressWarnings("unchecked")
    default <T extends Block> Supplier<T> registerBlockNoItem(String modid, String id, Supplier<T> block) {
        return register(modid, id, (Registry<T>) BuiltInRegistries.BLOCK, block);
    }

    @SuppressWarnings("unchecked")
    default <T extends Block> Supplier<T> registerBlock(String modid, String id, Supplier<T> block, Item.Properties itemProperties) {
        Supplier<T> registeredBlock = register(modid, id, (Registry<T>) BuiltInRegistries.BLOCK, block);
        register(modid, id, BuiltInRegistries.ITEM, () -> new BlockItem(registeredBlock.get(), itemProperties));
        return registeredBlock;
    }

    @SuppressWarnings("unchecked")
    default <T extends Item> Supplier<T> registerItem(String modid, String id, Supplier<T> item) {
        return register(modid, id, (Registry<T>) BuiltInRegistries.ITEM, item);
    }

    <T extends BlockEntity> Supplier<BlockEntityType<T>> registerBlockEntityType(String modid, String id, Supplier<BlockEntityType<T>> supplier);

    <T extends BlockEntity> BlockEntityType<T> createBlockEntity(BlockEntitySupplier<T> supplier, Supplier<Block>... blocks);
    <T extends BlockEntity> BlockEntityType<T> createBlockEntity(BlockEntitySupplier<T> supplier, List<Supplier<Block>> blocks);

    @FunctionalInterface
    interface BlockEntitySupplier<T extends BlockEntity> {

        @NotNull T create(BlockPos pos, BlockState state);
    }

    <T extends EntityType<?>> Supplier<T> registerEntityType(String modid, String id, Supplier<T> supplier);

    <T> Supplier<EntityDataSerializer<T>> registerEntityDataSerializer(String modId, String id, Supplier<EntityDataSerializer<T>> supplier);

    Holder<SoundEvent> registerSoundReference(String modId, String id);

    <T> Supplier<DataComponentType<T>> registerComponentType(String modId, String name, UnaryOperator<DataComponentType.Builder<T>> builder);

    Supplier<SimpleParticleType> registerParticleType(String modid, String id);

    <T extends ParticleOptions> Supplier<ParticleType<T>> registerParticleType(String modId, String id, final Function<ParticleType<T>, MapCodec<T>> codecGetter, final Function<ParticleType<T>, StreamCodec<? super RegistryFriendlyByteBuf, T>> streamCodecGetter);

    <T extends AbstractContainerMenu> Supplier<MenuType<T>> registerMenu(String modId, String id, MenuSupplier<T> factory);

    <T extends Recipe<?>> Supplier<RecipeType<T>> registerRecipeType(String modId, String id);

    <T extends Recipe<?>> Supplier<RecipeSerializer<T>> registerRecipeSerializer(String modId, String id, RecipeSerializer<T> serializer);

    @FunctionalInterface
    interface MenuSupplier<T extends AbstractContainerMenu> {

        @NotNull T create(int var1, Inventory var2);
    }

    <A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>> void registerCommandArgumentType(String modId, String id, Class<A> clazz, ArgumentTypeInfo<A, T> serializer);

    Supplier<PoiType> registerPoiType(String modId, String id, Set<BlockState> matchingStates, int maxTickets, int validRange);

    @SuppressWarnings("unchecked")
    default <T extends CriterionTrigger<?>> Supplier<T> registerCriterionTriggerType(String modid, String id, Supplier<T> trigger) {
        return register(modid, id, (Registry<T>) BuiltInRegistries.TRIGGER_TYPES, trigger);
    }

    <T extends Structure> Supplier<StructureType<T>> registerStructureType(String modId, String id, Supplier<MapCodec<T>> pieceType);
    <T extends StructurePieceType> Supplier<T> registerStructurePiece(String modId, String id, Supplier<T> pieceType);
    <P extends StructureProcessor> Supplier<StructureProcessorType<P>> registerStructureProcessor(String modId, String name, Supplier<MapCodec<P>> codec);

    default void setFlammable(Block block, int encouragement, int flammability) {
        ((FireBlockSetFlammableInvoker) Blocks.FIRE).nexuslib$setFlammable(block, encouragement, flammability);
    }

    default void setFlammable(TagKey<Block> block, int encouragement, int flammability) {
        for(Holder<Block> holder : BuiltInRegistries.BLOCK.getTagOrEmpty(block)) {
            ((FireBlockSetFlammableInvoker) Blocks.FIRE).nexuslib$setFlammable(holder.value(), encouragement, flammability);
        }
    }

    void addItemsToItemGroup(ResourceKey<CreativeModeTab> tab, ArrayList<ItemGroupAddition> items);

    void registerBuiltInResourcepack(String modId, String packId, String displayName, boolean required, boolean enabledByDefault);

    void registerBuiltInDatapack(String modId, String packId, String displayName, boolean required, boolean enabledByDefault);

    void registerDefaultAttributes(Supplier<?> entity, Supplier<AttributeSupplier.Builder> attributes);
}
