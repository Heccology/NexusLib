package net.hecco.nexuslib.platform;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.serialization.MapCodec;
import net.hecco.nexuslib.NexusLib;
import net.hecco.nexuslib.lib.util.ItemGroupAddition;
import net.hecco.nexuslib.platform.services.NLRegistryHelper;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.commands.synchronization.ArgumentTypeInfos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import oshi.util.tuples.Pair;

import java.nio.file.Path;
import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;


public class NeoForgeRegistryHelper implements NLRegistryHelper {
    private final Map<String, Map<ResourceKey<? extends Registry<?>>, DeferredRegister<?>>> mod_registries = new HashMap<>();
    private IEventBus eventBus = ModLoadingContext.get().getActiveContainer().getEventBus();

    public NeoForgeRegistryHelper(IEventBus eventBus) {
        this.eventBus = eventBus;
    }

    public NeoForgeRegistryHelper() {
    }

    private Map<ResourceKey<? extends Registry<?>>, DeferredRegister<?>> startRegistry(String modId) {
        if (!mod_registries.containsKey(modId)) mod_registries.put(modId, new HashMap<>());
        return mod_registries.get(modId);
    }

    @Override
    public <T> Supplier<T> register(String modId, String id, Registry<T> registry1, Supplier<T> supplier) {
        DeferredRegister<T> deferredRegister = DeferredRegister.create(registry1.key(), modId);
        deferredRegister.register(eventBus);
        deferredRegister.register(id, supplier);
        return () -> registry1.get(ResourceLocation.fromNamespaceAndPath(modId, id));
    }

    @Override
    public <T> Holder<T> registerForHolder(String modId, String id, Registry<T> registry1, Supplier<T> holder) {
        DeferredRegister<T> registry;
        var registries = startRegistry(modId);
        if (!registries.containsKey(registry1.key())) {
            var i = DeferredRegister.create((ResourceKey) registry1.key(), modId);
            i.register(eventBus);
            registries.put(registry1.key(), i);
        }
        registry = (DeferredRegister<T>) registries.get(registry1.key());
        var register = registry.register(id, holder);
        return register;
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T extends BlockEntity> Supplier<BlockEntityType<T>> registerBlockEntityType(String modId, String id, Supplier<BlockEntityType<T>> supplier) {
        var registryKey = Registries.BLOCK_ENTITY_TYPE;
        var registries = startRegistry(modId);

        if (!registries.containsKey(registryKey)) {
            var i = DeferredRegister.create((ResourceKey) registryKey, modId);
            i.register(eventBus);
            registries.put(registryKey, i);
        }
        var registry = (DeferredRegister<BlockEntityType<?>>) registries.get(registryKey);
        return registry.register(id, supplier);
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> createBlockEntity(NLRegistryHelper.BlockEntitySupplier<T> supplier, Supplier<Block>... blocks) {
        return BlockEntityType.Builder.of(supplier::create, Arrays.stream(blocks).map(Supplier::get).toArray(Block[]::new)).build(null);
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> createBlockEntity(BlockEntitySupplier<T> supplier, List<Supplier<Block>> blocks) {
        return BlockEntityType.Builder.of(supplier::create, blocks.stream().map(Supplier::get).toArray(Block[]::new)).build(null);
    }

    @Override
    @SuppressWarnings({"unchecked"})
    public <T extends EntityType<?>> Supplier<T> registerEntityType(String modId, String id, Supplier<T> supplier) {
        DeferredRegister<T> registry;
        var registries = startRegistry(modId);

        if (!registries.containsKey(Registries.ENTITY_TYPE)) {
            var i = DeferredRegister.create(Registries.ENTITY_TYPE, modId);
            i.register(eventBus);
            registries.put(Registries.ENTITY_TYPE, i);
        }
        registry = (DeferredRegister<T>) registries.get(Registries.ENTITY_TYPE);
        registry.register(id, supplier);
        return () -> (T) BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath(modId, id));
    }

    @Override
    public <T> Supplier<EntityDataSerializer<T>> registerEntityDataSerializer(String modId, String id, Supplier<EntityDataSerializer<T>> supplier) {
        DeferredRegister<EntityDataSerializer<?>> reg = DeferredRegister.create(NeoForgeRegistries.ENTITY_DATA_SERIALIZERS, modId);
        DeferredHolder<EntityDataSerializer<?>, EntityDataSerializer<T>> holder = reg.register(id, supplier);
        reg.register(eventBus);
        return holder;
    }

    @Override
    @SuppressWarnings({"unchecked"})
    public Holder<SoundEvent> registerSoundReference(String modId, String id) {
        DeferredRegister<SoundEvent> registry;
        var registries = startRegistry(modId);
        if (!registries.containsKey(Registries.SOUND_EVENT)) {
            var i = DeferredRegister.create((ResourceKey) Registries.SOUND_EVENT, modId);
            i.register(eventBus);
            registries.put(Registries.SOUND_EVENT, i);
        }
        registry = (DeferredRegister<SoundEvent>) registries.get(Registries.SOUND_EVENT);
        var register = registry.register(id, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(modId, id)));
        return register;
    }

    @Override
    @SuppressWarnings({"unchecked"})
    public <T> Supplier<DataComponentType<T>> registerComponentType(String modId, String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
        DeferredRegister.DataComponents registry;
        var registries = startRegistry(modId);
        if (!registries.containsKey(Registries.DATA_COMPONENT_TYPE)) {
            registry = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, modId);
            registry.register(eventBus);
            registries.put(Registries.DATA_COMPONENT_TYPE, registry);
        } else {
            registry = (DeferredRegister.DataComponents) registries.get(Registries.DATA_COMPONENT_TYPE);
        }
        registry.registerComponentType(name, builder);
        return () -> (DataComponentType<T>) BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.fromNamespaceAndPath(modId, name));
    }

    @Override
    @SuppressWarnings({"unchecked"})
    public Supplier<SimpleParticleType> registerParticleType(String modId, String id) {
        DeferredRegister<ParticleType<?>> registry;
        var registries = startRegistry(modId);
        if (!registries.containsKey(Registries.PARTICLE_TYPE)) {
            var i = DeferredRegister.create(Registries.PARTICLE_TYPE, modId);
            i.register(eventBus);
            registries.put(Registries.PARTICLE_TYPE, i);
        }
        registry = (DeferredRegister<ParticleType<?>>) registries.get(Registries.PARTICLE_TYPE);
        registry.register(id, () -> new SimpleParticleType(false));
        return () -> (SimpleParticleType) BuiltInRegistries.PARTICLE_TYPE.get(ResourceLocation.fromNamespaceAndPath(modId, id));
    }

    @Override
    @SuppressWarnings({"unchecked"})
    public <T extends ParticleOptions> Supplier<ParticleType<T>> registerParticleType(String modId, String id, final Function<ParticleType<T>, MapCodec<T>> codecGetter, final Function<ParticleType<T>, StreamCodec<? super RegistryFriendlyByteBuf, T>> streamCodecGetter) {
        DeferredRegister<ParticleType<?>> registry;
        var registries = startRegistry(modId);
        if (!registries.containsKey(Registries.PARTICLE_TYPE)) {
            var i = DeferredRegister.create(Registries.PARTICLE_TYPE, modId);
            i.register(eventBus);
            registries.put(Registries.PARTICLE_TYPE, i);
        }
        registry = (DeferredRegister<ParticleType<?>>) registries.get(Registries.PARTICLE_TYPE);
        registry.register(id, () -> new ParticleType<T>(false) {
            public MapCodec<T> codec() {
                return codecGetter.apply(this);
            }

            public StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
                return streamCodecGetter.apply(this);
            }
        });
        return () -> (ParticleType<T>) BuiltInRegistries.PARTICLE_TYPE.get(ResourceLocation.fromNamespaceAndPath(modId, id));
    }

    @Override
    @SuppressWarnings({"unchecked"})
    public <T extends AbstractContainerMenu> Supplier<MenuType<T>> registerMenu(String modId, String id, MenuSupplier<T> factory) {
        DeferredRegister<MenuType<?>> registry;
        var registries = startRegistry(modId);
        if (!registries.containsKey(Registries.MENU)) {
            var i = DeferredRegister.create(Registries.MENU, modId);
            i.register(eventBus);
            registries.put(Registries.MENU, i);
        }
        registry = (DeferredRegister<MenuType<?>>) registries.get(Registries.MENU);
        return registry.register(id, () -> new MenuType<>(factory::create, FeatureFlags.DEFAULT_FLAGS));
    }

    @Override
    @SuppressWarnings({"unchecked"})
    public <T extends Recipe<?>> Supplier<RecipeType<T>> registerRecipeType(String modId, String id) {
        DeferredRegister<RecipeType<?>> registry;
        var registries = startRegistry(modId);
        if (!registries.containsKey(Registries.RECIPE_TYPE)) {
            var i = DeferredRegister.create(Registries.RECIPE_TYPE, modId);
            i.register(eventBus);
            registries.put(Registries.RECIPE_TYPE, i);
        }
        registry = (DeferredRegister<RecipeType<?>>) registries.get(Registries.RECIPE_TYPE);

        return registry.register(id, () -> RecipeType.simple(ResourceLocation.fromNamespaceAndPath(modId, id)));
    }

    @Override
    @SuppressWarnings({"unchecked"})
    public <T extends Recipe<?>> Supplier<RecipeSerializer<T>> registerRecipeSerializer(String modId, String id, RecipeSerializer<T> serializer) {
        DeferredRegister<RecipeSerializer<?>> registry;
        var registries = startRegistry(modId);
        if (!registries.containsKey(Registries.RECIPE_SERIALIZER)) {
            var i = DeferredRegister.create(Registries.RECIPE_SERIALIZER, modId);
            i.register(eventBus);
            registries.put(Registries.RECIPE_SERIALIZER, i);
        }
        registry = (DeferredRegister<RecipeSerializer<?>>) registries.get(Registries.RECIPE_SERIALIZER);

        return registry.register(id, () -> serializer);
    }

    @SuppressWarnings({"unchecked"})
    @Override
    public <A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>> void registerCommandArgumentType(String modId, String id, Class<A> clazz, ArgumentTypeInfo<A, T> serializer) {
        DeferredRegister<ArgumentTypeInfo<?, ?>> registry;
        var registries = startRegistry(modId);
        if (!registries.containsKey(Registries.COMMAND_ARGUMENT_TYPE)) {
            var i = DeferredRegister.create(Registries.COMMAND_ARGUMENT_TYPE, modId);
            i.register(eventBus);
            registries.put(Registries.COMMAND_ARGUMENT_TYPE, i);
        }
        registry = (DeferredRegister<ArgumentTypeInfo<?, ?>>) registries.get(Registries.COMMAND_ARGUMENT_TYPE);

        registry.register(id, () -> {
            ArgumentTypeInfos.registerByClass(clazz, serializer);
            return serializer;
        });
    }

    @SuppressWarnings({"unchecked"})
    @Override
    public Supplier<PoiType> registerPoiType(String modId, String id, Set<BlockState> matchingStates, int maxTickets, int validRange) {
        DeferredRegister<PoiType> registry;
        var registries = startRegistry(modId);
        if (!registries.containsKey(Registries.POINT_OF_INTEREST_TYPE)) {
            var i = DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, modId);
            i.register(eventBus);
            registries.put(Registries.POINT_OF_INTEREST_TYPE, i);
        }
        registry = (DeferredRegister<PoiType>) registries.get(Registries.POINT_OF_INTEREST_TYPE);

        return registry.register(id, () -> new PoiType(matchingStates, maxTickets, validRange));
    }

    @SuppressWarnings({"unchecked"})
    @Override
    public <T extends Structure> Supplier<StructureType<T>> registerStructureType(String modId, String id, Supplier<MapCodec<T>> pieceType) {
        DeferredRegister<StructureType<T>> registry;
        var registries = startRegistry(modId);
        if (!registries.containsKey(Registries.STRUCTURE_TYPE)) {
            var i = DeferredRegister.create(Registries.STRUCTURE_TYPE, modId);
            i.register(eventBus);
            registries.put(Registries.STRUCTURE_TYPE, i);
        }
        registry = (DeferredRegister<StructureType<T>>) registries.get(Registries.STRUCTURE_TYPE);

        return registry.register(id, () -> pieceType::get);
    }

    @SuppressWarnings({"unchecked"})
    @Override
    public <T extends StructurePieceType> Supplier<T> registerStructurePiece(String modId, String id, Supplier<T> pieceType) {
        DeferredRegister<StructurePieceType> registry;
        var registries = startRegistry(modId);
        if (!registries.containsKey(Registries.STRUCTURE_PIECE)) {
            var i = DeferredRegister.create(Registries.STRUCTURE_PIECE, modId);
            i.register(eventBus);
            registries.put(Registries.STRUCTURE_PIECE, i);
        }
        registry = (DeferredRegister<StructurePieceType>) registries.get(Registries.STRUCTURE_PIECE);

        return registry.register(id, pieceType);
    }

    @SuppressWarnings({"unchecked"})
    @Override
    public <P extends StructureProcessor> Supplier<StructureProcessorType<P>> registerStructureProcessor(String modId, String name, Supplier<MapCodec<P>> codec) {
        DeferredRegister<StructureProcessorType<P>> registry;
        var registries = startRegistry(modId);
        if (!registries.containsKey(Registries.STRUCTURE_PROCESSOR)) {
            var i = DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, modId);
            i.register(eventBus);
            registries.put(Registries.STRUCTURE_PROCESSOR, i);
        }
        registry = (DeferredRegister<StructureProcessorType<P>>) registries.get(Registries.STRUCTURE_PROCESSOR);

        return registry.register(name, () -> codec::get);
    }


    @Override
    public void addItemsToItemGroup(ResourceKey<CreativeModeTab> tab, ArrayList<ItemGroupAddition> items) {
        this.eventBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == tab) {
                items.forEach(addition -> {
                    switch (addition.type()) {
                        case ADD_AFTER -> {
                            if (addition.origin().isEmpty()) {
                                NexusLib.LOGGER.warn("Error adding item stack {} to creative tab {}: Origin item for ADD_AFTER addition type cannot be empty!", addition.stack(), event.getTabKey());
                            }
                            try {
                                event.insertAfter(addition.origin().get().asItem().getDefaultInstance(), addition.stack(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                            } catch (IllegalArgumentException e) {
                                NexusLib.LOGGER.warn("Tried to add item stack {} to creative tab {}, but origin stack {} was not found", addition.stack(), event.getTabKey(), addition.origin().get());
                            }
                        }
                        case ADD_BEFORE -> {
                            if (addition.origin().isEmpty()) {
                                NexusLib.LOGGER.warn("Error adding item stack {} to creative tab {}: Origin item for ADD_BEFORE addition type cannot be empty!", addition.stack(), event.getTabKey());
                            }
                            try {
                                event.insertBefore(addition.origin().get().asItem().getDefaultInstance(), addition.stack(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                            } catch (IllegalArgumentException e) {
                                NexusLib.LOGGER.warn("Tried to add item stack {} to creative tab {}, but origin stack {} was not found", addition.stack(), event.getTabKey(), addition.origin().get());
                            }
                        }
                        case ADD_LAST ->
                                event.accept(addition.stack(), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                    }
                });
            }
        });
    }

    @Override
    public void registerBuiltInResourcepack(String modId, String packId, String displayName, boolean required, boolean enabledByDefault) {
        this.eventBus.addListener((AddPackFindersEvent event) -> {
            if (event.getPackType() == PackType.CLIENT_RESOURCES) {
                Path path = ModList.get().getModFileById(modId).getFile().findResource("resourcepacks/" + packId);
                event.addRepositorySource(source -> source.accept(new Pack(
                        new PackLocationInfo(modId + ":" + packId, Component.literal(displayName), PackSource.BUILT_IN, Optional.empty()),
                        new PathPackResources.PathResourcesSupplier(path),
                        new Pack.Metadata(Component.empty(), PackCompatibility.COMPATIBLE, FeatureFlagSet.of(), List.of(), false),
                        new PackSelectionConfig(required, Pack.Position.TOP, false)
                )));
            }
        });
    }

    @Override
    public void registerBuiltInDatapack(String modId, String packId, String displayName, boolean required, boolean enabledByDefault) {
        this.eventBus.addListener((AddPackFindersEvent event) -> {
            if (event.getPackType() == PackType.SERVER_DATA) {
                Path path = ModList.get().getModFileById(modId).getFile().findResource("resourcepacks/" + packId);
                event.addRepositorySource(source -> source.accept(new Pack(
                        new PackLocationInfo(modId + ":" + packId, Component.literal(displayName), PackSource.BUILT_IN, Optional.empty()),
                        new PathPackResources.PathResourcesSupplier(path),
                        new Pack.Metadata(Component.empty(), PackCompatibility.COMPATIBLE, FeatureFlagSet.of(), List.of(), false),
                        new PackSelectionConfig(required, Pack.Position.TOP, false)
                )));
            }
        });
    }

    @Override
    public void registerDefaultAttributes(Supplier<?> entity, Supplier<AttributeSupplier.Builder> attributes) {
        this.eventBus.addListener((EntityAttributeCreationEvent event) -> {
            event.put((EntityType<? extends LivingEntity>) entity.get(), attributes.get().build());
        });
    }
}
