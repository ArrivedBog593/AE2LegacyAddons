package com.github.arrivedbog593.ae2legacyaddons.datagen;

import appeng.core.ConventionTags;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.recipes.handlers.InscriberProcessType;
import appeng.recipes.handlers.InscriberRecipeBuilder;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.definition.AE2ThingsBlocks;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGAItems;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGATags;
import com.github.arrivedbog593.ae2legacyaddons.recipe.CrystalGrowthRecipe;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Recipes of AE2 Things' machines: the Advanced Inscriber and Crystal Growth Chamber as in AE2 Things, their MEGA
 * versions with an accumulation processor (as every MEGA machine), the chamber's certus quartz growth, and the
 * Universal Inscriber Press (ours).
 */
public class AE2ThingsRecipeProvider extends RecipeProvider.Runner {
    public AE2ThingsRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @NotNull
    @Override
    protected RecipeProvider createRecipeProvider(
            @NotNull HolderLookup.Provider registries, @NotNull RecipeOutput output) {
        return new Provider(registries, output);
    }

    @NotNull
    @Override
    public String getName() {
        return "AE2 Things Machine Recipes";
    }

    private static class Provider extends RecipeProvider {
        protected Provider(HolderLookup.Provider registries, RecipeOutput output) {
            super(registries, output);
        }

        @Override
        protected void buildRecipes() {
            ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, AE2ThingsBlocks.ADVANCED_INSCRIBER)
                    .pattern("aha")
                    .pattern("eie")
                    .pattern("aha")
                    .define('a', Tags.Items.INGOTS_IRON)
                    .define('h', Items.HOPPER)
                    .define('e', AEItems.ENGINEERING_PROCESSOR)
                    .define('i', AEBlocks.INSCRIBER)
                    .unlockedBy("has_inscriber", has(AEBlocks.INSCRIBER))
                    .save(output, recipeKey("ae2_things/advanced_inscriber"));
            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, AE2ThingsBlocks.MEGA_ADVANCED_INSCRIBER)
                    .requires(AE2ThingsBlocks.ADVANCED_INSCRIBER)
                    .requires(MEGAItems.ACCUMULATION_PROCESSOR)
                    .unlockedBy("has_accumulation_processor", has(MEGAItems.ACCUMULATION_PROCESSOR))
                    .unlockedBy("has_advanced_inscriber", has(AE2ThingsBlocks.ADVANCED_INSCRIBER))
                    .save(output, recipeKey("ae2_things/mega_advanced_inscriber"));

            ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, AE2ThingsBlocks.CRYSTAL_GROWTH_CHAMBER)
                    .pattern("aha")
                    .pattern("aca")
                    .pattern("aga")
                    .define('a', AEBlocks.GROWTH_ACCELERATOR)
                    .define('h', Items.HOPPER)
                    .define('c', Tags.Items.CHESTS_WOODEN)
                    .define('g', ConventionTags.GLASS_CABLE)
                    .unlockedBy("has_growth_accelerator", has(AEBlocks.GROWTH_ACCELERATOR))
                    .save(output, recipeKey("ae2_things/crystal_growth_chamber"));
            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, AE2ThingsBlocks.MEGA_CRYSTAL_GROWTH_CHAMBER)
                    .requires(AE2ThingsBlocks.CRYSTAL_GROWTH_CHAMBER)
                    .requires(MEGAItems.ACCUMULATION_PROCESSOR)
                    .unlockedBy("has_accumulation_processor", has(MEGAItems.ACCUMULATION_PROCESSOR))
                    .unlockedBy("has_crystal_growth_chamber", has(AE2ThingsBlocks.CRYSTAL_GROWTH_CHAMBER))
                    .save(output, recipeKey("ae2_things/mega_crystal_growth_chamber"));

            // AE2's four presses on sky steel (MEGA's, always here), around a slime ball that binds them.
            ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, AE2ThingsBlocks.UNIVERSAL_PRESS)
                    .pattern("scs")
                    .pattern("ebl")
                    .pattern("sps")
                    .define('s', MEGATags.SKY_STEEL_INGOT)
                    .define('c', AEItems.CALCULATION_PROCESSOR_PRESS)
                    .define('e', AEItems.ENGINEERING_PROCESSOR_PRESS)
                    .define('l', AEItems.LOGIC_PROCESSOR_PRESS)
                    .define('p', AEItems.SILICON_PRESS)
                    .define('b', Tags.Items.SLIME_BALLS)
                    .unlockedBy("has_silicon_press", has(AEItems.SILICON_PRESS))
                    .save(output, recipeKey("ae2_things/universal_press"));
            // Copied as AE2's presses are (the press does not stand in for theirs in these: see UniversalPress).
            InscriberRecipeBuilder.inscribe(Items.IRON_BLOCK, AE2ThingsBlocks.UNIVERSAL_PRESS, 1)
                    .setTop(Ingredient.of(AE2ThingsBlocks.UNIVERSAL_PRESS))
                    .setMode(InscriberProcessType.INSCRIBE)
                    .save(output, AE2LegacyAddons.id("inscriber/universal_press_extra"));

            output.accept(
                    recipeKey("crystal_growth/certus_quartz_crystal"),
                    new CrystalGrowthRecipe(
                            Optional.of(AEBlocks.FLAWLESS_BUDDING_QUARTZ.asItem()),
                            Optional.of(AEBlocks.FLAWED_BUDDING_QUARTZ.asItem()),
                            Optional.of(AEBlocks.CHIPPED_BUDDING_QUARTZ.asItem()),
                            Optional.of(AEBlocks.DAMAGED_BUDDING_QUARTZ.asItem()),
                            // AE2 renews budding certus with charged certus, from a certus quartz block up to flawed.
                            Optional.of(AEBlocks.QUARTZ_BLOCK.asItem()),
                            Optional.of(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED.asItem()),
                            new ItemStackTemplate(AEItems.CERTUS_QUARTZ_CRYSTAL.asItem())),
                    null);
        }

        @SuppressWarnings("NullableProblems") // Same as in MEGARecipeProvider#recipeKey
        private static ResourceKey<Recipe<?>> recipeKey(String path) {
            return ResourceKey.create(Registries.RECIPE, AE2LegacyAddons.id(path));
        }
    }
}
