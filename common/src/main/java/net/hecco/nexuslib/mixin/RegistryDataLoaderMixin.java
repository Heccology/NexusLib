package net.hecco.nexuslib.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.hecco.nexuslib.NexusLib;
import net.hecco.nexuslib.lib.featureReplacementRegistry.NLFeatureReplacementRegistry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ChatType;
import net.minecraft.resources.*;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.animal.WolfVariant;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.armortrim.TrimMaterial;
import net.minecraft.world.item.armortrim.TrimPattern;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.providers.EnchantmentProvider;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorPreset;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.LinkedHashMap;
import java.util.Map;

@Mixin(RegistryDataLoader.class)
public abstract class RegistryDataLoaderMixin {

    @WrapOperation(method = "loadContentsFromManager", at = @At(value = "INVOKE", target = "Lnet/minecraft/resources/FileToIdConverter;listMatchingResources(Lnet/minecraft/server/packs/resources/ResourceManager;)Ljava/util/Map;"))
    private static <E> Map<ResourceLocation, Resource> nexuslib$modifyPlacedFeatures(FileToIdConverter instance, ResourceManager resourceManager, Operation<Map<ResourceLocation, Resource>> original, @Local(argsOnly = true) WritableRegistry<E> registry) {
        Map<ResourceLocation, Resource> resources = original.call(instance, resourceManager);
        if (!(registry.key().equals(Registries.PLACED_FEATURE) || registry.key().equals(Registries.CONFIGURED_FEATURE))) {
            return resources;
        }
        Map<ResourceLocation, Resource> modified = new LinkedHashMap<>(resources);
        if (registry.key().equals(Registries.PLACED_FEATURE)) {
            for (NLFeatureReplacementRegistry.PlacedFeatureReplacement entry : NLFeatureReplacementRegistry.getPlacedReplacements()) {
                nexuslib$replace(instance, entry, resources, modified);
            }
        } else if (registry.key().equals(Registries.CONFIGURED_FEATURE)) {
            for (NLFeatureReplacementRegistry.PlacedFeatureReplacement entry : NLFeatureReplacementRegistry.getConfiguredReplacements()) {
                nexuslib$replace(instance, entry, resources, modified);
            }
        }
        return modified;
    }

    @Unique
    private static void nexuslib$replace(FileToIdConverter instance, NLFeatureReplacementRegistry.PlacedFeatureReplacement entry, Map<ResourceLocation, Resource> resources, Map<ResourceLocation, Resource> modified) {
        if (!entry.condition().getAsBoolean()) {
            return;
        }
        ResourceLocation targetFile = instance.idToFile(entry.targetFeature());
        if (!resources.containsKey(targetFile)) {
            NexusLib.LOGGER.warn("Target feature {} for replacement feature {} was not found, skipping", entry.targetFeature(), entry.targetFeature());
            return;
        }

        ResourceLocation replacementFile = instance.idToFile(entry.replacementFeature());
        if (!resources.containsKey(replacementFile)) {
            NexusLib.LOGGER.warn("Replacement feature {} was not found, skipping", entry.targetFeature());
            return;
        }
        modified.remove(targetFile);
        modified.put(targetFile, resources.get(replacementFile));
        NexusLib.LOGGER.info("Successfully replaced feature {} with {}", entry.targetFeature(), entry.replacementFeature());
    }
}