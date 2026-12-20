package net.hecco.nexuslib.lib.compat;

import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.hecco.nexuslib.NexusLib;
import net.hecco.nexuslib.datagen.StonecutterRecipeTreeGenerator;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import oshi.util.tuples.Pair;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FabricNLCompatAPI {
    public static void generateCompatDatapacks(FabricDataGenerator dataGenerator, CompatManager manager) {
        for (ModIntegration integration : manager.getIntegrations()) {
            if (integration.shouldCreateDatapack()) {
                if (integration.modIds().isEmpty()) {
                    NexusLib.LOGGER.error("Cannot create datapack with no mod ids for integration " + integration);
                    continue;
                }
                StringBuilder id = new StringBuilder();
                for (String modId : integration.modIds()) {
                    id.append(modId).append("_");
                }
                id.append("dat");
                var pack = dataGenerator.createBuiltinResourcePack(ResourceLocation.fromNamespaceAndPath(manager.modId, id.toString()));
                pack.addProvider((a, b) -> new FabricRecipeProvider(a, b) {
                    @Override
                    public void buildRecipes(RecipeOutput exporter) {
                        integration.recipeGeneration(exporter);
                        Pair<List<Map.Entry<ItemLike, Pair<ItemLike, Integer>>>, List<Map.Entry<ItemLike, Pair<ItemLike, Integer>>>> stonecutterRecipes = integration.recipeGeneration(exporter, new ArrayList<>(), new ArrayList<>());
                        StonecutterRecipeTreeGenerator stonecutter = new StonecutterRecipeTreeGenerator();
                        for (Map.Entry<ItemLike, Pair<ItemLike, Integer>> shadows : stonecutterRecipes.getB()) {
                            stonecutter.putShadowRecipe(shadows.getValue().getA(), shadows.getKey(), shadows.getValue().getB());
                        }
                        for (Map.Entry<ItemLike, Pair<ItemLike, Integer>> recipes : stonecutterRecipes.getA()) {
                            stonecutter.putShadowRecipe(recipes.getValue().getA(), recipes.getKey(), recipes.getValue().getB());
                        }
                        stonecutter.generateRecipes(exporter);
                    }
                });
            }
        }
    }
}
