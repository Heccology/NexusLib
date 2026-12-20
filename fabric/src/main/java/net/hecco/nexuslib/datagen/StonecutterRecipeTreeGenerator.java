package net.hecco.nexuslib.datagen;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class StonecutterRecipeTreeGenerator {
    public List<Map.Entry<ItemLike, ItemLike>> SHADOW_RECIPES = new ArrayList<>();
    public List<Map.Entry<ItemLike, ItemLike>> RECIPES = new ArrayList<>();
    private final Map<Map.Entry<ItemLike, ItemLike>, Integer> ENTRY_TO_COUNT = new HashMap<>();

    public StonecutterRecipeTreeGenerator() {
    }

    public StonecutterRecipeTreeGenerator putShadowRecipe(ItemLike output, ItemLike input) {
        SHADOW_RECIPES.add(Map.entry(input, output));
        ENTRY_TO_COUNT.put(Map.entry(input, output), 1);
        return this;
    }
    public StonecutterRecipeTreeGenerator putShadowRecipe(ItemLike output, ItemLike input, int count) {
        SHADOW_RECIPES.add(Map.entry(input, output));
        ENTRY_TO_COUNT.put(Map.entry(input, output), count);
        return this;
    }
    public StonecutterRecipeTreeGenerator putRecipe(ItemLike output, ItemLike input) {
        RECIPES.add(Map.entry(input, output));
        ENTRY_TO_COUNT.put(Map.entry(input, output), 1);
        return this;
    }

    public StonecutterRecipeTreeGenerator putRecipe(ItemLike output, ItemLike input, int count) {
        RECIPES.add(Map.entry(input, output));
        ENTRY_TO_COUNT.put(Map.entry(input, output), count);
        return this;
    }

    public void generateRecipes(RecipeOutput recipeOutput) {
        for (Map.Entry<ItemLike, ItemLike> entry : RECIPES) {
            FabricRecipeProvider.stonecutterResultFromBase(recipeOutput, RecipeCategory.BUILDING_BLOCKS, entry.getValue(), entry.getKey(), ENTRY_TO_COUNT.get(entry));
        }
        List<Map.Entry<ItemLike, ItemLike>> recipes = new ArrayList<>(Stream.concat(RECIPES.stream(), SHADOW_RECIPES.stream()).toList());
        for (Map.Entry<ItemLike, ItemLike> entry : recipes) {
            if (recipes.contains(entry)) {
                for (Map.Entry<ItemLike, ItemLike> secondEntry : recipes) {
                    if (secondEntry.getValue() == entry.getKey()) {
                        FabricRecipeProvider.stonecutterResultFromBase(recipeOutput, RecipeCategory.BUILDING_BLOCKS, entry.getValue(), secondEntry.getKey(), ENTRY_TO_COUNT.get(entry));

                        for (Map.Entry<ItemLike, ItemLike> thirdEntry : recipes) {
                            if (thirdEntry.getValue() == secondEntry.getKey()) {
                                FabricRecipeProvider.stonecutterResultFromBase(recipeOutput, RecipeCategory.BUILDING_BLOCKS, entry.getValue(), thirdEntry.getKey(), ENTRY_TO_COUNT.get(entry));

                                for (Map.Entry<ItemLike, ItemLike> fourthEntry : recipes) {
                                    if (fourthEntry.getValue() == thirdEntry.getKey()) {
                                        FabricRecipeProvider.stonecutterResultFromBase(recipeOutput, RecipeCategory.BUILDING_BLOCKS, entry.getValue(), fourthEntry.getKey(), ENTRY_TO_COUNT.get(entry));

                                        for (Map.Entry<ItemLike, ItemLike> fifthEntry : recipes) {
                                            if (fifthEntry.getValue() == fourthEntry.getKey()) {
                                                FabricRecipeProvider.stonecutterResultFromBase(recipeOutput, RecipeCategory.BUILDING_BLOCKS, entry.getValue(), fifthEntry.getKey(), ENTRY_TO_COUNT.get(entry));
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
