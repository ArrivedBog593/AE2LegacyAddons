package com.github.arrivedbog593.ae2legacyaddons.datagen;

import appeng.api.util.AEColor;
import appeng.core.ConventionTags;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import appeng.core.definitions.BlockDefinition;
import appeng.core.definitions.ItemDefinition;
import appeng.items.storage.StorageTier;
import appeng.recipes.game.CraftingUnitTransformRecipe;
import appeng.recipes.game.StorageCellDisassemblyRecipe;
import appeng.recipes.handlers.InscriberProcessType;
import appeng.recipes.handlers.InscriberRecipeBuilder;
import appeng.recipes.transform.TransformCircumstance;
import appeng.recipes.transform.TransformRecipeBuilder;
import com.glodblock.github.extendedae.recipe.CrystalAssemblerRecipeBuilder;
import com.github.arrivedbog593.ae2legacyaddons.MEGACells;
import com.github.arrivedbog593.ae2legacyaddons.datagen.integration.DummyObjects;
import com.github.arrivedbog593.ae2legacyaddons.definition.AE2ThingsBlocks;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGABlocks;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGAItems;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGATags;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.UnaryOperator;

public class MEGARecipeProvider extends RecipeProvider.Runner {
    public MEGARecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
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
        return "Recipes";
    }

    private static class Provider extends RecipeProvider {
        protected Provider(HolderLookup.Provider registries, RecipeOutput output) {
            super(registries, output);
        }

        @Override
        protected void buildRecipes() {
            // spotless:off
            component(output, MEGAItems.TIER_1M, StorageTier.SIZE_256K, Ingredient.of(AEItems.SKY_DUST.asItem()));
            component(output, MEGAItems.TIER_4M, MEGAItems.TIER_1M, Ingredient.of(items.getOrThrow(ConventionTags.ENDER_PEARL_DUST)));
            component(output, MEGAItems.TIER_16M, MEGAItems.TIER_4M, Ingredient.of(items.getOrThrow(ConventionTags.ENDER_PEARL_DUST)));
            component(output, MEGAItems.TIER_64M, MEGAItems.TIER_16M, Ingredient.of(AEItems.MATTER_BALL.asItem()));
            component(output, MEGAItems.TIER_256M, MEGAItems.TIER_64M, Ingredient.of(AEItems.MATTER_BALL.asItem()));

            housing(output, MEGAItems.MEGA_ITEM_CELL_HOUSING, Ingredient.of(items.getOrThrow(MEGATags.SKY_STEEL_INGOT)));
            housing(output, MEGAItems.MEGA_FLUID_CELL_HOUSING, Ingredient.of(items.getOrThrow(MEGATags.SKY_BRONZE_INGOT)));
            housing(conditional(output, Addons.MEKANISM), MEGAItems.MEGA_CHEMICAL_CELL_HOUSING, Ingredient.of(items.getOrThrow(MEGATags.SKY_OSMIUM_INGOT)));
            housing(conditional(output, Addons.APPEX), MEGAItems.MEGA_EXPERIENCE_CELL_HOUSING, Ingredient.of(Items.EXPERIENCE_BOTTLE));

            cell(output, MEGAItems.ITEM_CELL_1M, MEGAItems.CELL_COMPONENT_1M, MEGAItems.MEGA_ITEM_CELL_HOUSING, Ingredient.of(items.getOrThrow(MEGATags.SKY_STEEL_INGOT)));
            cell(output, MEGAItems.ITEM_CELL_4M, MEGAItems.CELL_COMPONENT_4M, MEGAItems.MEGA_ITEM_CELL_HOUSING, Ingredient.of(items.getOrThrow(MEGATags.SKY_STEEL_INGOT)));
            cell(output, MEGAItems.ITEM_CELL_16M, MEGAItems.CELL_COMPONENT_16M, MEGAItems.MEGA_ITEM_CELL_HOUSING, Ingredient.of(items.getOrThrow(MEGATags.SKY_STEEL_INGOT)));
            cell(output, MEGAItems.ITEM_CELL_64M, MEGAItems.CELL_COMPONENT_64M, MEGAItems.MEGA_ITEM_CELL_HOUSING, Ingredient.of(items.getOrThrow(MEGATags.SKY_STEEL_INGOT)));
            cell(output, MEGAItems.ITEM_CELL_256M, MEGAItems.CELL_COMPONENT_256M, MEGAItems.MEGA_ITEM_CELL_HOUSING, Ingredient.of(items.getOrThrow(MEGATags.SKY_STEEL_INGOT)));

            cell(output, MEGAItems.FLUID_CELL_1M, MEGAItems.CELL_COMPONENT_1M, MEGAItems.MEGA_FLUID_CELL_HOUSING, Ingredient.of(items.getOrThrow(MEGATags.SKY_BRONZE_INGOT)));
            cell(output, MEGAItems.FLUID_CELL_4M, MEGAItems.CELL_COMPONENT_4M, MEGAItems.MEGA_FLUID_CELL_HOUSING, Ingredient.of(items.getOrThrow(MEGATags.SKY_BRONZE_INGOT)));
            cell(output, MEGAItems.FLUID_CELL_16M, MEGAItems.CELL_COMPONENT_16M, MEGAItems.MEGA_FLUID_CELL_HOUSING, Ingredient.of(items.getOrThrow(MEGATags.SKY_BRONZE_INGOT)));
            cell(output, MEGAItems.FLUID_CELL_64M, MEGAItems.CELL_COMPONENT_64M, MEGAItems.MEGA_FLUID_CELL_HOUSING, Ingredient.of(items.getOrThrow(MEGATags.SKY_BRONZE_INGOT)));
            cell(output, MEGAItems.FLUID_CELL_256M, MEGAItems.CELL_COMPONENT_256M, MEGAItems.MEGA_FLUID_CELL_HOUSING, Ingredient.of(items.getOrThrow(MEGATags.SKY_BRONZE_INGOT)));

            cell(conditional(output, Addons.MEKANISM), MEGAItems.CHEMICAL_CELL_1M, MEGAItems.CELL_COMPONENT_1M, MEGAItems.MEGA_CHEMICAL_CELL_HOUSING, Ingredient.of(items.getOrThrow(MEGATags.SKY_OSMIUM_INGOT)));
            cell(conditional(output, Addons.MEKANISM), MEGAItems.CHEMICAL_CELL_4M, MEGAItems.CELL_COMPONENT_4M, MEGAItems.MEGA_CHEMICAL_CELL_HOUSING, Ingredient.of(items.getOrThrow(MEGATags.SKY_OSMIUM_INGOT)));
            cell(conditional(output, Addons.MEKANISM), MEGAItems.CHEMICAL_CELL_16M, MEGAItems.CELL_COMPONENT_16M, MEGAItems.MEGA_CHEMICAL_CELL_HOUSING, Ingredient.of(items.getOrThrow(MEGATags.SKY_OSMIUM_INGOT)));
            cell(conditional(output, Addons.MEKANISM), MEGAItems.CHEMICAL_CELL_64M, MEGAItems.CELL_COMPONENT_64M, MEGAItems.MEGA_CHEMICAL_CELL_HOUSING, Ingredient.of(items.getOrThrow(MEGATags.SKY_OSMIUM_INGOT)));
            cell(conditional(output, Addons.MEKANISM), MEGAItems.CHEMICAL_CELL_256M, MEGAItems.CELL_COMPONENT_256M, MEGAItems.MEGA_CHEMICAL_CELL_HOUSING, Ingredient.of(items.getOrThrow(MEGATags.SKY_OSMIUM_INGOT)));

            cell(conditional(output, Addons.BOTANIA), MEGAItems.MANA_CELL_1M, MEGAItems.CELL_COMPONENT_1M, MEGAItems.MEGA_MANA_CELL_HOUSING);
            cell(conditional(output, Addons.BOTANIA), MEGAItems.MANA_CELL_4M, MEGAItems.CELL_COMPONENT_4M, MEGAItems.MEGA_MANA_CELL_HOUSING);
            cell(conditional(output, Addons.BOTANIA), MEGAItems.MANA_CELL_16M, MEGAItems.CELL_COMPONENT_16M, MEGAItems.MEGA_MANA_CELL_HOUSING);
            cell(conditional(output, Addons.BOTANIA), MEGAItems.MANA_CELL_64M, MEGAItems.CELL_COMPONENT_64M, MEGAItems.MEGA_MANA_CELL_HOUSING);
            cell(conditional(output, Addons.BOTANIA), MEGAItems.MANA_CELL_256M, MEGAItems.CELL_COMPONENT_256M, MEGAItems.MEGA_MANA_CELL_HOUSING);

            cell(conditional(output, Addons.ARSENG), MEGAItems.SOURCE_CELL_1M, MEGAItems.CELL_COMPONENT_1M, MEGAItems.MEGA_SOURCE_CELL_HOUSING);
            cell(conditional(output, Addons.ARSENG), MEGAItems.SOURCE_CELL_4M, MEGAItems.CELL_COMPONENT_4M, MEGAItems.MEGA_SOURCE_CELL_HOUSING);
            cell(conditional(output, Addons.ARSENG), MEGAItems.SOURCE_CELL_16M, MEGAItems.CELL_COMPONENT_16M, MEGAItems.MEGA_SOURCE_CELL_HOUSING);
            cell(conditional(output, Addons.ARSENG), MEGAItems.SOURCE_CELL_64M, MEGAItems.CELL_COMPONENT_64M, MEGAItems.MEGA_SOURCE_CELL_HOUSING);
            cell(conditional(output, Addons.ARSENG), MEGAItems.SOURCE_CELL_256M, MEGAItems.CELL_COMPONENT_256M, MEGAItems.MEGA_SOURCE_CELL_HOUSING);

            cell(conditional(output, Addons.APPEX), MEGAItems.EXPERIENCE_CELL_1M, MEGAItems.CELL_COMPONENT_1M, MEGAItems.MEGA_EXPERIENCE_CELL_HOUSING, Ingredient.of(Items.EXPERIENCE_BOTTLE));
            cell(conditional(output, Addons.APPEX), MEGAItems.EXPERIENCE_CELL_4M, MEGAItems.CELL_COMPONENT_4M, MEGAItems.MEGA_EXPERIENCE_CELL_HOUSING, Ingredient.of(Items.EXPERIENCE_BOTTLE));
            cell(conditional(output, Addons.APPEX), MEGAItems.EXPERIENCE_CELL_16M, MEGAItems.CELL_COMPONENT_16M, MEGAItems.MEGA_EXPERIENCE_CELL_HOUSING, Ingredient.of(Items.EXPERIENCE_BOTTLE));
            cell(conditional(output, Addons.APPEX), MEGAItems.EXPERIENCE_CELL_64M, MEGAItems.CELL_COMPONENT_64M, MEGAItems.MEGA_EXPERIENCE_CELL_HOUSING, Ingredient.of(Items.EXPERIENCE_BOTTLE));
            cell(conditional(output, Addons.APPEX), MEGAItems.EXPERIENCE_CELL_256M, MEGAItems.CELL_COMPONENT_256M, MEGAItems.MEGA_EXPERIENCE_CELL_HOUSING, Ingredient.of(Items.EXPERIENCE_BOTTLE));

            portable(output, MEGAItems.PORTABLE_ITEM_CELL_1M, MEGAItems.CELL_COMPONENT_1M, MEGAItems.MEGA_ITEM_CELL_HOUSING);
            portable(output, MEGAItems.PORTABLE_ITEM_CELL_4M, MEGAItems.CELL_COMPONENT_4M, MEGAItems.MEGA_ITEM_CELL_HOUSING);
            portable(output, MEGAItems.PORTABLE_ITEM_CELL_16M, MEGAItems.CELL_COMPONENT_16M, MEGAItems.MEGA_ITEM_CELL_HOUSING);
            portable(output, MEGAItems.PORTABLE_ITEM_CELL_64M, MEGAItems.CELL_COMPONENT_64M, MEGAItems.MEGA_ITEM_CELL_HOUSING);
            portable(output, MEGAItems.PORTABLE_ITEM_CELL_256M, MEGAItems.CELL_COMPONENT_256M, MEGAItems.MEGA_ITEM_CELL_HOUSING);

            portable(output, MEGAItems.PORTABLE_FLUID_CELL_1M, MEGAItems.CELL_COMPONENT_1M, MEGAItems.MEGA_FLUID_CELL_HOUSING);
            portable(output, MEGAItems.PORTABLE_FLUID_CELL_4M, MEGAItems.CELL_COMPONENT_4M, MEGAItems.MEGA_FLUID_CELL_HOUSING);
            portable(output, MEGAItems.PORTABLE_FLUID_CELL_16M, MEGAItems.CELL_COMPONENT_16M, MEGAItems.MEGA_FLUID_CELL_HOUSING);
            portable(output, MEGAItems.PORTABLE_FLUID_CELL_64M, MEGAItems.CELL_COMPONENT_64M, MEGAItems.MEGA_FLUID_CELL_HOUSING);
            portable(output, MEGAItems.PORTABLE_FLUID_CELL_256M, MEGAItems.CELL_COMPONENT_256M, MEGAItems.MEGA_FLUID_CELL_HOUSING);

            portable(conditional(output, Addons.MEKANISM), MEGAItems.PORTABLE_CHEMICAL_CELL_1M, MEGAItems.CELL_COMPONENT_1M, MEGAItems.MEGA_CHEMICAL_CELL_HOUSING);
            portable(conditional(output, Addons.MEKANISM), MEGAItems.PORTABLE_CHEMICAL_CELL_4M, MEGAItems.CELL_COMPONENT_4M, MEGAItems.MEGA_CHEMICAL_CELL_HOUSING);
            portable(conditional(output, Addons.MEKANISM), MEGAItems.PORTABLE_CHEMICAL_CELL_16M, MEGAItems.CELL_COMPONENT_16M, MEGAItems.MEGA_CHEMICAL_CELL_HOUSING);
            portable(conditional(output, Addons.MEKANISM), MEGAItems.PORTABLE_CHEMICAL_CELL_64M, MEGAItems.CELL_COMPONENT_64M, MEGAItems.MEGA_CHEMICAL_CELL_HOUSING);
            portable(conditional(output, Addons.MEKANISM), MEGAItems.PORTABLE_CHEMICAL_CELL_256M, MEGAItems.CELL_COMPONENT_256M, MEGAItems.MEGA_CHEMICAL_CELL_HOUSING);

            portable(conditional(output, Addons.BOTANIA), MEGAItems.PORTABLE_MANA_CELL_1M, MEGAItems.CELL_COMPONENT_1M, MEGAItems.MEGA_MANA_CELL_HOUSING);
            portable(conditional(output, Addons.BOTANIA), MEGAItems.PORTABLE_MANA_CELL_4M, MEGAItems.CELL_COMPONENT_4M, MEGAItems.MEGA_MANA_CELL_HOUSING);
            portable(conditional(output, Addons.BOTANIA), MEGAItems.PORTABLE_MANA_CELL_16M, MEGAItems.CELL_COMPONENT_16M, MEGAItems.MEGA_MANA_CELL_HOUSING);
            portable(conditional(output, Addons.BOTANIA), MEGAItems.PORTABLE_MANA_CELL_64M, MEGAItems.CELL_COMPONENT_64M, MEGAItems.MEGA_MANA_CELL_HOUSING);
            portable(conditional(output, Addons.BOTANIA), MEGAItems.PORTABLE_MANA_CELL_256M, MEGAItems.CELL_COMPONENT_256M, MEGAItems.MEGA_MANA_CELL_HOUSING);

            portable(conditional(output, Addons.ARSENG), MEGAItems.PORTABLE_SOURCE_CELL_1M, MEGAItems.CELL_COMPONENT_1M, MEGAItems.MEGA_SOURCE_CELL_HOUSING);
            portable(conditional(output, Addons.ARSENG), MEGAItems.PORTABLE_SOURCE_CELL_4M, MEGAItems.CELL_COMPONENT_4M, MEGAItems.MEGA_SOURCE_CELL_HOUSING);
            portable(conditional(output, Addons.ARSENG), MEGAItems.PORTABLE_SOURCE_CELL_16M, MEGAItems.CELL_COMPONENT_16M, MEGAItems.MEGA_SOURCE_CELL_HOUSING);
            portable(conditional(output, Addons.ARSENG), MEGAItems.PORTABLE_SOURCE_CELL_64M, MEGAItems.CELL_COMPONENT_64M, MEGAItems.MEGA_SOURCE_CELL_HOUSING);
            portable(conditional(output, Addons.ARSENG), MEGAItems.PORTABLE_SOURCE_CELL_256M, MEGAItems.CELL_COMPONENT_256M, MEGAItems.MEGA_SOURCE_CELL_HOUSING);

            portable(conditional(output, Addons.APPEX), MEGAItems.PORTABLE_EXPERIENCE_CELL_1M, MEGAItems.CELL_COMPONENT_1M, MEGAItems.MEGA_EXPERIENCE_CELL_HOUSING);
            portable(conditional(output, Addons.APPEX), MEGAItems.PORTABLE_EXPERIENCE_CELL_4M, MEGAItems.CELL_COMPONENT_4M, MEGAItems.MEGA_EXPERIENCE_CELL_HOUSING);
            portable(conditional(output, Addons.APPEX), MEGAItems.PORTABLE_EXPERIENCE_CELL_16M, MEGAItems.CELL_COMPONENT_16M, MEGAItems.MEGA_EXPERIENCE_CELL_HOUSING);
            portable(conditional(output, Addons.APPEX), MEGAItems.PORTABLE_EXPERIENCE_CELL_64M, MEGAItems.CELL_COMPONENT_64M, MEGAItems.MEGA_EXPERIENCE_CELL_HOUSING);
            portable(conditional(output, Addons.APPEX), MEGAItems.PORTABLE_EXPERIENCE_CELL_256M, MEGAItems.CELL_COMPONENT_256M, MEGAItems.MEGA_EXPERIENCE_CELL_HOUSING);

            cell(conditional(output, Addons.APPLIEDSOUL), MEGAItems.SOUL_CELL_1M, MEGAItems.CELL_COMPONENT_1M, MEGAItems.MEGA_SOUL_CELL_HOUSING);
            cell(conditional(output, Addons.APPLIEDSOUL), MEGAItems.SOUL_CELL_4M, MEGAItems.CELL_COMPONENT_4M, MEGAItems.MEGA_SOUL_CELL_HOUSING);
            cell(conditional(output, Addons.APPLIEDSOUL), MEGAItems.SOUL_CELL_16M, MEGAItems.CELL_COMPONENT_16M, MEGAItems.MEGA_SOUL_CELL_HOUSING);
            cell(conditional(output, Addons.APPLIEDSOUL), MEGAItems.SOUL_CELL_64M, MEGAItems.CELL_COMPONENT_64M, MEGAItems.MEGA_SOUL_CELL_HOUSING);
            cell(conditional(output, Addons.APPLIEDSOUL), MEGAItems.SOUL_CELL_256M, MEGAItems.CELL_COMPONENT_256M, MEGAItems.MEGA_SOUL_CELL_HOUSING);


            // spotless:on

            ShapedRecipeBuilder.shaped(items, RecipeCategory.BUILDING_BLOCKS, MEGABlocks.SKY_STEEL_BLOCK)
                    .pattern("###")
                    .pattern("###")
                    .pattern("###")
                    .define('#', MEGATags.SKY_STEEL_INGOT)
                    .unlockedBy("has_sky_steel_ingot", has(MEGATags.SKY_STEEL_INGOT))
                    .save(output, recipeKey("crafting/sky_steel_block"));
            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, MEGAItems.SKY_STEEL_INGOT, 9)
                    .requires(MEGABlocks.SKY_STEEL_BLOCK)
                    .unlockedBy("has_sky_steel_ingot", has(MEGATags.SKY_STEEL_INGOT))
                    .save(
                            output,
                            recipeKey("crafting/sky_steel_ingot_from_sky_steel_block"));

            ShapedRecipeBuilder.shaped(items, RecipeCategory.BUILDING_BLOCKS, MEGABlocks.SKY_BRONZE_BLOCK)
                    .pattern("###")
                    .pattern("###")
                    .pattern("###")
                    .define('#', MEGATags.SKY_BRONZE_INGOT)
                    .unlockedBy("has_sky_bronze_ingot", has(MEGATags.SKY_BRONZE_INGOT))
                    .save(output, recipeKey("crafting/sky_bronze_block"));
            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, MEGAItems.SKY_BRONZE_INGOT, 9)
                    .requires(MEGABlocks.SKY_BRONZE_BLOCK)
                    .unlockedBy("has_sky_bronze_ingot", has(MEGATags.SKY_BRONZE_INGOT))
                    .save(
                            output,
                            recipeKey("crafting/sky_bronze_ingot_from_sky_bronze_block"));

            ShapedRecipeBuilder.shaped(items, RecipeCategory.BUILDING_BLOCKS, MEGABlocks.SKY_OSMIUM_BLOCK)
                    .pattern("###")
                    .pattern("###")
                    .pattern("###")
                    .define('#', MEGATags.SKY_OSMIUM_INGOT)
                    .unlockedBy("has_sky_osmium_ingot", has(MEGATags.SKY_OSMIUM_INGOT))
                    .save(output, recipeKey("crafting/sky_osmium_block"));
            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, MEGAItems.SKY_OSMIUM_INGOT, 9)
                    .requires(MEGABlocks.SKY_OSMIUM_BLOCK)
                    .unlockedBy("has_sky_osmium_ingot", has(MEGATags.SKY_OSMIUM_INGOT))
                    .save(
                            output,
                            recipeKey("crafting/sky_osmium_ingot_from_sky_osmium_block"));

            TransformRecipeBuilder.transform(
                    output,
                    MEGACells.makeId("transform/sky_steel_ingot"),
                    MEGAItems.SKY_STEEL_INGOT,
                    2,
                    TransformCircumstance.fluid(FluidTags.LAVA),
                    Ingredient.of(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED),
                    Ingredient.of(items.getOrThrow(ConventionTags.IRON_INGOT)),
                    Ingredient.of(AEBlocks.SKY_STONE_BLOCK));
            TransformRecipeBuilder.transform(
                    output,
                    MEGACells.makeId("transform/sky_bronze_ingot"),
                    MEGAItems.SKY_BRONZE_INGOT,
                    2,
                    TransformCircumstance.fluid(FluidTags.LAVA),
                    Ingredient.of(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED),
                    Ingredient.of(items.getOrThrow(ConventionTags.COPPER_INGOT)),
                    Ingredient.of(AEBlocks.SKY_STONE_BLOCK));
            // Osmium only exists with Mekanism: like the other chemical recipes, only with its integration loaded.
            TransformRecipeBuilder.transform(
                    conditional(output, Addons.MEKANISM),
                    MEGACells.makeId("transform/sky_osmium_ingot"),
                    MEGAItems.SKY_OSMIUM_INGOT,
                    2,
                    TransformCircumstance.fluid(FluidTags.LAVA),
                    Ingredient.of(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED),
                    Ingredient.of(items.getOrThrow(ItemTags.create(Identifier.parse("c:ingots/osmium")))),
                    Ingredient.of(AEBlocks.SKY_STONE_BLOCK));

            InscriberRecipeBuilder.inscribe(AEItems.SINGULARITY, MEGAItems.ACCUMULATION_PROCESSOR_PRESS, 1)
                    .setTop(Ingredient.of(AEItems.CALCULATION_PROCESSOR_PRESS))
                    .setBottom(Ingredient.of(AEItems.ENGINEERING_PROCESSOR_PRESS))
                    .setMode(InscriberProcessType.PRESS)
                    .save(output, MEGACells.makeId("inscriber/accumulation_processor_press"));
            InscriberRecipeBuilder.inscribe(Items.IRON_BLOCK, MEGAItems.ACCUMULATION_PROCESSOR_PRESS, 1)
                    .setTop(Ingredient.of(MEGAItems.ACCUMULATION_PROCESSOR_PRESS))
                    .setMode(InscriberProcessType.INSCRIBE)
                    .save(output, MEGACells.makeId("inscriber/accumulation_processor_press_extra"));

            InscriberRecipeBuilder.inscribe(
                            items.getOrThrow(MEGATags.SKY_STEEL_INGOT), MEGAItems.ACCUMULATION_PROCESSOR_PRINT, 1)
                    .setTop(Ingredient.of(MEGAItems.ACCUMULATION_PROCESSOR_PRESS))
                    .setMode(InscriberProcessType.INSCRIBE)
                    .save(output, MEGACells.makeId("inscriber/accumulation_processor_print"));
            InscriberRecipeBuilder.inscribe(
                            items.getOrThrow(ConventionTags.FLUIX_DUST), MEGAItems.ACCUMULATION_PROCESSOR, 1)
                    .setTop(Ingredient.of(MEGAItems.ACCUMULATION_PROCESSOR_PRINT))
                    .setBottom(Ingredient.of(AEItems.SILICON_PRINT))
                    .setMode(InscriberProcessType.PRESS)
                    .save(output, MEGACells.makeId("inscriber/accumulation_processor"));

            ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, MEGAItems.BULK_CELL_COMPONENT)
                    .pattern("aba")
                    .pattern("cdc")
                    .pattern("aea")
                    .define('a', AEItems.SKY_DUST)
                    .define('b', AEItems.SPATIAL_2_CELL_COMPONENT)
                    .define('c', MEGAItems.ACCUMULATION_PROCESSOR)
                    .define('d', AEBlocks.QUARTZ_VIBRANT_GLASS)
                    .define('e', MEGAItems.CELL_COMPONENT_1M)
                    .unlockedBy("has_cell_component_1m", has(MEGAItems.CELL_COMPONENT_1M))
                    .unlockedBy("has_2_cubed_spatial_cell_component", has(AEItems.SPATIAL_2_CELL_COMPONENT))
                    .save(
                            output,
                            recipeKey("crafting/bulk_cell_component"));

            ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, MEGAItems.BULK_ITEM_CELL)
                    .pattern("aba")
                    .pattern("bcb")
                    .pattern("ddd")
                    .define('a', AEBlocks.QUARTZ_VIBRANT_GLASS)
                    .define('b', AEItems.SKY_DUST)
                    .define('c', MEGAItems.BULK_CELL_COMPONENT)
                    .define('d', Items.NETHERITE_INGOT)
                    .unlockedBy("has_bulk_cell_component", has(MEGAItems.BULK_CELL_COMPONENT))
                    .save(
                            output,
                            recipeKey("cells/standard/bulk_item_cell"));

            ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, MEGABlocks.MEGA_ENERGY_CELL)
                    .pattern("aaa")
                    .pattern("aba")
                    .pattern("aaa")
                    .define('a', AEBlocks.DENSE_ENERGY_CELL)
                    .define('b', MEGAItems.ACCUMULATION_PROCESSOR)
                    .unlockedBy("has_dense_energy_cell", has(AEBlocks.DENSE_ENERGY_CELL))
                    .unlockedBy("has_accumulation_processor", has(MEGAItems.ACCUMULATION_PROCESSOR))
                    .save(output, recipeKey("crafting/mega_energy_cell"));

            ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, MEGABlocks.MEGA_CRAFTING_UNIT)
                    .pattern("aba")
                    .pattern("cdc")
                    .pattern("aba")
                    .define('a', AEBlocks.CRAFTING_UNIT)
                    .define('b', AEItems.LOGIC_PROCESSOR)
                    .define('c', AEParts.SMART_CABLE.item(AEColor.TRANSPARENT))
                    .define('d', MEGAItems.ACCUMULATION_PROCESSOR)
                    .unlockedBy("has_logic_processor", has(AEItems.LOGIC_PROCESSOR))
                    .unlockedBy("has_accumulation_processor", has(MEGAItems.ACCUMULATION_PROCESSOR))
                    .save(
                            output,
                            recipeKey("crafting/mega_crafting_unit"));
            craftingBlock(output, MEGABlocks.CRAFTING_ACCELERATOR, AEItems.ENGINEERING_PROCESSOR);
            craftingBlock(output, MEGABlocks.CRAFTING_STORAGE_1M, MEGAItems.CELL_COMPONENT_1M);
            craftingBlock(output, MEGABlocks.CRAFTING_STORAGE_4M, MEGAItems.CELL_COMPONENT_4M);
            craftingBlock(output, MEGABlocks.CRAFTING_STORAGE_16M, MEGAItems.CELL_COMPONENT_16M);
            craftingBlock(output, MEGABlocks.CRAFTING_STORAGE_64M, MEGAItems.CELL_COMPONENT_64M);
            craftingBlock(output, MEGABlocks.CRAFTING_STORAGE_256M, MEGAItems.CELL_COMPONENT_256M);
            craftingBlock(output, MEGABlocks.CRAFTING_MONITOR, AEParts.STORAGE_MONITOR);

            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, MEGAItems.GREATER_ENERGY_CARD)
                    .requires(AEItems.ADVANCED_CARD)
                    .requires(MEGABlocks.MEGA_ENERGY_CELL)
                    .unlockedBy("has_advanced_card", has(AEItems.ADVANCED_CARD))
                    .unlockedBy("has_mega_energy_cell", has(MEGABlocks.MEGA_ENERGY_CELL))
                    .save(
                            output,
                            recipeKey("crafting/greater_energy_card"));
            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, MEGAItems.GREATER_ENERGY_CARD)
                    .requires(AEItems.ENERGY_CARD)
                    .requires(MEGABlocks.MEGA_ENERGY_CELL)
                    .unlockedBy("has_advanced_card", has(AEItems.ADVANCED_CARD))
                    .unlockedBy("has_mega_energy_cell", has(MEGABlocks.MEGA_ENERGY_CELL))
                    .save(
                            output,
                            recipeKey("crafting/greater_energy_card_upgraded"));

            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, MEGAItems.COMPRESSION_CARD)
                    .requires(AEItems.ADVANCED_CARD)
                    .requires(AEItems.MATTER_BALL)
                    .unlockedBy("has_advanced_card", has(AEItems.ADVANCED_CARD))
                    .unlockedBy("has_matter_ball", has(AEItems.MATTER_BALL))
                    .save(output, recipeKey("crafting/compression_card"));
            ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, MEGAItems.DECOMPRESSION_MODULE)
                    .pattern("IAI")
                    .pattern("C#E")
                    .pattern("ILI")
                    .define('I', ConventionTags.IRON_INGOT)
                    .define('A', MEGAItems.ACCUMULATION_PROCESSOR)
                    .define('C', AEItems.CALCULATION_PROCESSOR)
                    .define('E', AEItems.ENGINEERING_PROCESSOR)
                    .define('L', AEItems.LOGIC_PROCESSOR)
                    .define('#', MEGAItems.COMPRESSION_CARD)
                    .unlockedBy("has_accumulation_processor", has(MEGAItems.ACCUMULATION_PROCESSOR))
                    .unlockedBy("has_compression_card", has(MEGAItems.COMPRESSION_CARD))
                    .save(
                            output,
                            recipeKey("crafting/decompression_module"));

            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, MEGABlocks.MEGA_INTERFACE)
                    .requires(AEBlocks.INTERFACE)
                    .requires(MEGAItems.ACCUMULATION_PROCESSOR)
                    .unlockedBy("has_accumulation_processor", has(MEGAItems.ACCUMULATION_PROCESSOR))
                    .unlockedBy("has_interface", has(ConventionTags.INTERFACE))
                    .save(output, recipeKey("network/mega_interface"));
            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, MEGABlocks.MEGA_PATTERN_PROVIDER)
                    .requires(AEBlocks.PATTERN_PROVIDER)
                    .requires(MEGAItems.ACCUMULATION_PROCESSOR)
                    .unlockedBy("has_accumulation_processor", has(MEGAItems.ACCUMULATION_PROCESSOR))
                    .unlockedBy("has_pattern_provider", has(ConventionTags.PATTERN_PROVIDER))
                    .save(
                            output,
                            recipeKey("network/mega_pattern_provider"));

            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, MEGAItems.MEGA_INTERFACE)
                    .requires(MEGABlocks.MEGA_INTERFACE)
                    .unlockedBy("has_mega_interface", has(MEGABlocks.MEGA_INTERFACE))
                    .save(
                            output,
                            recipeKey("network/mega_interface_part"));
            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, MEGABlocks.MEGA_INTERFACE)
                    .requires(MEGAItems.MEGA_INTERFACE)
                    .unlockedBy("has_cable_mega_interface", has(MEGAItems.MEGA_INTERFACE))
                    .save(
                            output,
                            recipeKey("network/mega_interface_block"));
            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, MEGABlocks.MEGA_MOLECULAR_ASSEMBLER)
                    .requires(AEBlocks.MOLECULAR_ASSEMBLER)
                    .requires(MEGAItems.ACCUMULATION_PROCESSOR)
                    .unlockedBy("has_accumulation_processor", has(MEGAItems.ACCUMULATION_PROCESSOR))
                    .unlockedBy("has_molecular_assembler", has(AEBlocks.MOLECULAR_ASSEMBLER))
                    .save(output, recipeKey("network/mega_molecular_assembler"));

            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, MEGAItems.MEGA_PATTERN_PROVIDER)
                    .requires(MEGABlocks.MEGA_PATTERN_PROVIDER)
                    .unlockedBy("has_mega_pattern_provider", has(MEGABlocks.MEGA_PATTERN_PROVIDER))
                    .save(
                            output,
                            recipeKey("network/mega_pattern_provider_part"));
            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, MEGABlocks.MEGA_PATTERN_PROVIDER)
                    .requires(MEGAItems.MEGA_PATTERN_PROVIDER)
                    .unlockedBy("has_cable_mega_pattern_provider", has(MEGAItems.MEGA_PATTERN_PROVIDER))
                    .save(
                            output,
                            recipeKey("network/mega_pattern_provider_block"));
            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, MEGAItems.MEGA_EMC_INTERFACE)
                    .requires(MEGABlocks.MEGA_EMC_INTERFACE)
                    .unlockedBy("has_mega_emc_interface", has(MEGABlocks.MEGA_EMC_INTERFACE))
                    .save(
                            output,
                            recipeKey("network/mega_emc_interface_part"));
            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, MEGABlocks.MEGA_EMC_INTERFACE)
                    .requires(MEGAItems.MEGA_EMC_INTERFACE)
                    .unlockedBy("has_mega_emc_interface", has(MEGABlocks.MEGA_EMC_INTERFACE))
                    .save(
                            output,
                            recipeKey("network/mega_emc_interface_block"));

            ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, MEGAItems.CELL_DOCK)
                    .pattern("ICI")
                    .pattern(" # ")
                    .define('I', ConventionTags.IRON_INGOT)
                    .define('C', ConventionTags.COPPER_INGOT)
                    .define('#', ConventionTags.GLASS_CABLE)
                    .unlockedBy("has_glass_cable", has(ConventionTags.GLASS_CABLE))
                    .save(output, recipeKey("network/cell_dock"));
            ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, MEGAItems.PORTABLE_CELL_WORKBENCH)
                    .pattern("W")
                    .pattern("S")
                    .pattern("C")
                    .define('W', AEBlocks.CELL_WORKBENCH)
                    .define('S', AEItems.SINGULARITY)
                    .define('C', MEGAItems.MEGA_ITEM_CELL_HOUSING)
                    .unlockedBy("has_cell_workbench", has(AEBlocks.CELL_WORKBENCH))
                    .save(
                            output,
                            recipeKey("network/portable_cell_workbench"));

            // INTEGRATION RECIPES
            ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, MEGAItems.RADIOACTIVE_CHEMICAL_CELL)
                    .pattern("aba")
                    .pattern("bcb")
                    .pattern("ded")
                    .define('a', DummyObjects.REACTOR_GLASS.value())
                    .define('b', AEItems.SKY_DUST)
                    .define('c', MEGAItems.RADIOACTIVE_CELL_COMPONENT)
                    .define('d', DummyObjects.HDPE_SHEET.value())
                    .define('e', DummyObjects.POLONIUM_PELLET.value())
                    .unlockedBy("has_radioactive_cell_component", has(MEGAItems.RADIOACTIVE_CELL_COMPONENT))
                    // Reactor glass comes from Mekanism Generators, a separate mod.
                    .save(
                            conditional(output, Addons.MEKANISM)
                                    .withConditions(new ModLoadedCondition("mekanismgenerators")),
                            recipeKey("cells/standard/radioactive_chemical_cell"));
            ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, MEGAItems.RADIOACTIVE_CELL_COMPONENT)
                    .pattern("aba")
                    .pattern("cdc")
                    .pattern("aea")
                    .define('a', AEItems.SKY_DUST)
                    .define('b', MEGAItems.ACCUMULATION_PROCESSOR)
                    .define('c', DummyObjects.RADIOACTIVE_WASTE_BARREL.value())
                    .define('d', AEBlocks.QUARTZ_VIBRANT_GLASS)
                    .define('e', AEItems.CELL_COMPONENT_256K)
                    .unlockedBy("has_cell_component_256k", has(AEItems.CELL_COMPONENT_256K))
                    .unlockedBy("has_waste_barrel", has(DummyObjects.RADIOACTIVE_WASTE_BARREL.value()))
                    .save(
                            conditional(output, Addons.MEKANISM),
                            recipeKey("crafting/radioactive_cell_component"));

            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, MEGABlocks.MEGA_EMC_INTERFACE)
                    .requires(DummyObjects.EMC_INTERFACE.value())
                    .requires(MEGAItems.ACCUMULATION_PROCESSOR)
                    .unlockedBy("has_emc_interface", has(DummyObjects.EMC_INTERFACE.value()))
                    .unlockedBy("has_accumulation_processor", has(MEGAItems.ACCUMULATION_PROCESSOR))
                    .save(
                            conditional(output, Addons.APPLIEDE),
                            recipeKey("network/mega_emc_interface"));

            megaExtended(output);
            megaAdvanced(output);
            upgrades(output);
        }

        // MEGA Extended: ExtendedAE's extended block plus an accumulation processor, as MEGA's blocks are AE2's plus
        // one; and the parts to blocks and back. ExtendedAE is loaded in data runs, so its items are the real ones.
        private void megaExtended(RecipeOutput output) {
            var conditional = conditional(output, Addons.EXTENDEDAE);
            var exInterface = modItem("extendedae", "ex_interface");
            var oversizeInterface = modItem("extendedae", "oversize_interface");
            var exPatternProvider = modItem("extendedae", "ex_pattern_provider");
            var exAssembler = modItem("extendedae", "ex_molecular_assembler");

            for (var recipe : List.of(
                    Map.entry(MEGABlocks.MEGA_EXTENDED_INTERFACE, exInterface),
                    Map.entry(MEGABlocks.MEGA_OVERSIZE_INTERFACE, oversizeInterface),
                    Map.entry(MEGABlocks.MEGA_EXTENDED_PATTERN_PROVIDER, exPatternProvider),
                    Map.entry(MEGABlocks.MEGA_EXTENDED_MOLECULAR_ASSEMBLER, exAssembler))) {
                var block = recipe.getKey();
                var extended = recipe.getValue();
                ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, block)
                        .requires(extended)
                        .requires(MEGAItems.ACCUMULATION_PROCESSOR)
                        .unlockedBy("has_accumulation_processor", has(MEGAItems.ACCUMULATION_PROCESSOR))
                        .unlockedBy("has_" + BuiltInRegistries.ITEM.getKey(extended).getPath(), has(extended))
                        .save(conditional, recipeKey("network/" + block.id().getPath()));
            }

            // Or in ExtendedAE's crystal assembler: MEGA's machine plus what ExtendedAE's recipe adds to AE2's.
            var concurrentProcessor = modItem("extendedae", "concurrent_processor");
            extendedKit(
                            assemble(MEGABlocks.MEGA_EXTENDED_PATTERN_PROVIDER)
                                    .input(Ingredient.of(MEGABlocks.MEGA_PATTERN_PROVIDER, MEGAItems.MEGA_PATTERN_PROVIDER)),
                            PROVIDER_KIT)
                    .save(conditional, assemblerId(MEGABlocks.MEGA_EXTENDED_PATTERN_PROVIDER));
            extendedKit(
                            assemble(MEGABlocks.MEGA_EXTENDED_INTERFACE)
                                    .input(Ingredient.of(MEGABlocks.MEGA_INTERFACE, MEGAItems.MEGA_INTERFACE)),
                            INTERFACE_KIT)
                    .save(conditional, assemblerId(MEGABlocks.MEGA_EXTENDED_INTERFACE));
            // ExtendedAE's oversize interface is made from its extended one; ours from the MEGA Extended one.
            assemble(MEGABlocks.MEGA_OVERSIZE_INTERFACE)
                    .input(Ingredient.of(MEGABlocks.MEGA_EXTENDED_INTERFACE, MEGAItems.MEGA_EXTENDED_INTERFACE))
                    .input(modItem("extendedae", "ingredient_buffer"))
                    .input(concurrentProcessor, 2)
                    .input(AEItems.ANNIHILATION_CORE, 2)
                    .input(AEItems.FORMATION_CORE, 2)
                    .power(50000)
                    .save(conditional, assemblerId(MEGABlocks.MEGA_OVERSIZE_INTERFACE));
            // ExtendedAE's assembler takes four of AE2's: one of them MEGA's, so that it costs one processor more.
            assemble(MEGABlocks.MEGA_EXTENDED_MOLECULAR_ASSEMBLER)
                    .input(MEGABlocks.MEGA_MOLECULAR_ASSEMBLER)
                    .input(AEBlocks.MOLECULAR_ASSEMBLER, 3)
                    .input(concurrentProcessor, 4)
                    .input(ConventionTags.FLUIX_DUST, 4)
                    .input(AEItems.ENGINEERING_PROCESSOR, 3)
                    .input(AEItems.SPEED_CARD)
                    .power(20000)
                    .save(conditional, assemblerId(MEGABlocks.MEGA_EXTENDED_MOLECULAR_ASSEMBLER));

            // ExtendedAE 1.21.1's own recipe for its Extended Inscriber, and the MEGA one from it like the others.
            assemble(MEGABlocks.EXTENDED_INSCRIBER)
                    .input(AEBlocks.INSCRIBER)
                    .input(AEItems.CAPACITY_CARD, 3)
                    .input(concurrentProcessor)
                    .save(conditional, MEGACells.makeId("network/extended_inscriber"));
            var extendedInscriber = MEGABlocks.EXTENDED_INSCRIBER;
            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, MEGABlocks.MEGA_EXTENDED_INSCRIBER)
                    .requires(extendedInscriber)
                    .requires(MEGAItems.ACCUMULATION_PROCESSOR)
                    .unlockedBy("has_accumulation_processor", has(MEGAItems.ACCUMULATION_PROCESSOR))
                    .unlockedBy("has_extended_inscriber", has(extendedInscriber))
                    .save(conditional, recipeKey("network/mega_extended_inscriber"));
            // Ours: the MEGA Advanced Inscriber extended as the Inscriber is (4 jobs to 16, at its own speed).
            assemble(MEGABlocks.MEGA_ADVANCED_EXTENDED_INSCRIBER)
                    .input(AE2ThingsBlocks.MEGA_ADVANCED_INSCRIBER)
                    .input(AEItems.CAPACITY_CARD, 3)
                    .input(concurrentProcessor)
                    .save(conditional, MEGACells.makeId("network/mega_advanced_extended_inscriber"));

            partAndBlock(conditional, MEGAItems.MEGA_EXTENDED_INTERFACE, MEGABlocks.MEGA_EXTENDED_INTERFACE);
            partAndBlock(conditional, MEGAItems.MEGA_OVERSIZE_INTERFACE, MEGABlocks.MEGA_OVERSIZE_INTERFACE);
            partAndBlock(
                    conditional, MEGAItems.MEGA_EXTENDED_PATTERN_PROVIDER, MEGABlocks.MEGA_EXTENDED_PATTERN_PROVIDER);
        }

        // MEGA Advanced: AdvancedAE's small or large provider plus an accumulation processor, and parts to blocks.
        private void megaAdvanced(RecipeOutput output) {
            var conditional = conditional(output, Addons.ADVANCEDAE);
            for (var recipe : List.of(
                    Map.entry(MEGABlocks.MEGA_ADVANCED_PATTERN_PROVIDER, modItem("advanced_ae", "small_adv_pattern_provider")),
                    Map.entry(
                            MEGABlocks.MEGA_EXTENDED_ADVANCED_PATTERN_PROVIDER,
                            modItem("advanced_ae", "adv_pattern_provider")))) {
                var block = recipe.getKey();
                var advanced = recipe.getValue();
                ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, block)
                        .requires(advanced)
                        .requires(MEGAItems.ACCUMULATION_PROCESSOR)
                        .unlockedBy("has_accumulation_processor", has(MEGAItems.ACCUMULATION_PROCESSOR))
                        .unlockedBy("has_" + BuiltInRegistries.ITEM.getKey(advanced).getPath(), has(advanced))
                        .save(conditional, recipeKey("network/" + block.id().getPath()));
            }
            // Or, with ExtendedAE, the large one from the small one in its crystal assembler, as AdvancedAE's.
            extendedKit(
                            assemble(MEGABlocks.MEGA_EXTENDED_ADVANCED_PATTERN_PROVIDER)
                                    .input(Ingredient.of(
                                            MEGABlocks.MEGA_ADVANCED_PATTERN_PROVIDER,
                                            MEGAItems.MEGA_ADVANCED_PATTERN_PROVIDER)),
                            PROVIDER_KIT)
                    .save(
                            conditional(conditional, Addons.EXTENDEDAE),
                            assemblerId(MEGABlocks.MEGA_EXTENDED_ADVANCED_PATTERN_PROVIDER));
            // Or as AdvancedAE makes its own from AE2's and ExtendedAE's providers: from MEGA's and MEGA Extended's.
            advancedFrom(
                    conditional,
                    MEGABlocks.MEGA_ADVANCED_PATTERN_PROVIDER,
                    Ingredient.of(MEGABlocks.MEGA_PATTERN_PROVIDER, MEGAItems.MEGA_PATTERN_PROVIDER));
            advancedFrom(
                    conditional(conditional, Addons.EXTENDEDAE),
                    MEGABlocks.MEGA_EXTENDED_ADVANCED_PATTERN_PROVIDER,
                    Ingredient.of(MEGABlocks.MEGA_EXTENDED_PATTERN_PROVIDER, MEGAItems.MEGA_EXTENDED_PATTERN_PROVIDER));
            partAndBlock(conditional, MEGAItems.MEGA_ADVANCED_PATTERN_PROVIDER, MEGABlocks.MEGA_ADVANCED_PATTERN_PROVIDER);
            partAndBlock(
                    conditional,
                    MEGAItems.MEGA_EXTENDED_ADVANCED_PATTERN_PROVIDER,
                    MEGABlocks.MEGA_EXTENDED_ADVANCED_PATTERN_PROVIDER);
        }

        // AdvancedAE's recipe for its providers: the provider, redstone, an ender pearl and a logic processor.
        private void advancedFrom(RecipeOutput output, BlockDefinition<?> advanced, Ingredient provider) {
            ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, advanced)
                    .pattern("PR")
                    .pattern("EL")
                    .define('P', provider)
                    .define('R', Items.REDSTONE)
                    .define('E', Items.ENDER_PEARL)
                    .define('L', AEItems.LOGIC_PROCESSOR)
                    .unlockedBy("has_logic_processor", has(AEItems.LOGIC_PROCESSOR))
                    .save(output, recipeKey("network/" + advanced.id().getPath() + "_crafting"));
        }

        // The upgrade items cost only what their machine adds, not a whole machine (ExtendedAE's own take one, and
        // the machine they are used on is lost): else upgrading would cost more than crafting anew.
        private void upgrades(RecipeOutput output) {
            // MEGA's machines are the machine plus an accumulation processor.
            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, MEGAItems.MEGA_UPGRADE)
                    .requires(MEGAItems.ACCUMULATION_PROCESSOR)
                    .requires(Tags.Items.INGOTS)
                    .unlockedBy("has_accumulation_processor", has(MEGAItems.ACCUMULATION_PROCESSOR))
                    .save(output, recipeKey("upgrade/" + MEGAItems.MEGA_UPGRADE.id().getPath()));

            // ExtendedAE's are AE2's plus these, in its crystal assembler. On an accumulation processor, not an
            // ingot: with an ingot the provider's would take what AdvancedAE's capacity upgrade takes.
            var extended = conditional(output, Addons.EXTENDEDAE);
            extendedUpgrade(extended, MEGAItems.MEGA_EXTENDED_PATTERN_PROVIDER_UPGRADE, PROVIDER_KIT);
            extendedUpgrade(extended, MEGAItems.MEGA_EXTENDED_INTERFACE_UPGRADE, INTERFACE_KIT);

            // AdvancedAE's own upgrade items take our providers too (mixins into them): no MEGA copies.
        }

        private void extendedUpgrade(
                RecipeOutput output, ItemDefinition<?> upgrade, UnaryOperator<CrystalAssemblerRecipeBuilder> kit) {
            extendedKit(assemble(upgrade).input(MEGAItems.ACCUMULATION_PROCESSOR), kit)
                    .save(output, MEGACells.makeId("upgrade/" + upgrade.id().getPath()));
        }

        // What ExtendedAE's crystal assembler adds to AE2's pattern provider and interface to make its extended ones:
        // three capacity cards, three of what kit adds (crafting tables, glass), a concurrent processor and six glass
        // cables.
        private static final UnaryOperator<CrystalAssemblerRecipeBuilder> PROVIDER_KIT =
                recipe -> recipe.input(Items.CRAFTING_TABLE, 3);
        private static final UnaryOperator<CrystalAssemblerRecipeBuilder> INTERFACE_KIT =
                recipe -> recipe.input(ConventionTags.GLASS, 3);

        private static CrystalAssemblerRecipeBuilder extendedKit(
                CrystalAssemblerRecipeBuilder recipe, UnaryOperator<CrystalAssemblerRecipeBuilder> kit) {
            return kit.apply(recipe.input(AEItems.CAPACITY_CARD, 3))
                    .input(modItem("extendedae", "concurrent_processor"))
                    .input(ConventionTags.GLASS_CABLE, 6)
                    .power(10000);
        }

        private CrystalAssemblerRecipeBuilder assemble(ItemLike result) {
            return CrystalAssemblerRecipeBuilder.assemble(result, items, null);
        }

        // A crystal assembler recipe making a machine, next to its crafting one: network/<id>_assembler.
        private static Identifier assemblerId(BlockDefinition<?> block) {
            return MEGACells.makeId("network/" + block.id().getPath() + "_assembler");
        }

        // A part from its block and back, under <block id>_part and <block id>_block.
        private void partAndBlock(RecipeOutput output, ItemDefinition<?> part, BlockDefinition<?> block) {
            var id = block.id().getPath();
            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, part)
                    .requires(block)
                    .unlockedBy("has_" + id, has(block))
                    .save(output, recipeKey("network/" + id + "_part"));
            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, block)
                    .requires(part)
                    .unlockedBy("has_" + part.id().getPath(), has(part))
                    .save(output, recipeKey("network/" + id + "_block"));
        }

        // Another mod's item, by id: it must be loaded in data runs.
        private static Item modItem(String namespace, String path) {
            var id = Identifier.fromNamespaceAndPath(namespace, path);
            return BuiltInRegistries.ITEM.getOptional(id)
                    .orElseThrow(() -> new IllegalStateException("Not loaded in data runs: " + id));
        }

        private void component(RecipeOutput output, StorageTier tier, StorageTier preceding, Ingredient binder) {
            var precedingComponent = preceding.componentSupplier().get();
            ShapedRecipeBuilder.shaped(
                            items, RecipeCategory.MISC, tier.componentSupplier().get())
                    .pattern("aba")
                    .pattern("cdc")
                    .pattern("aca")
                    .define('a', binder)
                    .define('b', MEGAItems.ACCUMULATION_PROCESSOR)
                    .define('c', precedingComponent)
                    .define('d', AEBlocks.QUARTZ_VIBRANT_GLASS)
                    .unlockedBy("has_accumulation_processor", has(MEGAItems.ACCUMULATION_PROCESSOR))
                    .unlockedBy(
                            "has_"
                                    + BuiltInRegistries.ITEM
                                            .getKey(precedingComponent)
                                            .getPath(),
                            has(precedingComponent))
                    .save(
                            output,
                            recipeKey("cells/"
                                            + BuiltInRegistries.ITEM
                                                    .getKey(tier.componentSupplier()
                                                            .get())
                                                    .getPath()));
        }

        private void housing(RecipeOutput output, ItemDefinition<?> housing, Ingredient housingMaterial) {
            ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, housing)
                    .pattern("aba")
                    .pattern("b b")
                    .pattern("ddd")
                    .define('a', AEBlocks.QUARTZ_VIBRANT_GLASS)
                    .define('b', AEItems.SKY_DUST)
                    .define('d', housingMaterial)
                    .unlockedBy("has_dusts/sky_stone", has(AEItems.SKY_DUST))
                    .save(
                            output,
                            recipeKey("cells/" + housing.id().getPath()));
        }

        private void cell(
                RecipeOutput output, ItemDefinition<?> cell, ItemDefinition<?> component, ItemDefinition<?> housing) {
            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, cell)
                    .requires(housing)
                    .requires(component)
                    .unlockedBy("has_" + component.id().getPath(), has(component))
                    .unlockedBy("has_" + housing.id().getPath(), has(housing))
                    .save(
                            output,
                            recipeKey(
                                            "cells/standard/" + cell.id().getPath() + "_with_housing"));
            output.accept(
                    recipeKey("cells/standard/" + cell.id().getPath() + "_disassembly"),
                    new StorageCellDisassemblyRecipe(cell.asItem(), List.of(component.template(), housing.template())),
                    null);
        }

        private void cell(
                RecipeOutput output,
                ItemDefinition<?> cell,
                ItemDefinition<?> component,
                ItemDefinition<?> housing,
                Ingredient housingMaterial) {
            ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, cell)
                    .pattern("aba")
                    .pattern("bcb")
                    .pattern("ddd")
                    .define('a', AEBlocks.QUARTZ_VIBRANT_GLASS)
                    .define('b', AEItems.SKY_DUST)
                    .define('c', component)
                    .define('d', housingMaterial)
                    .unlockedBy("has_" + component.id().getPath(), has(component))
                    .save(
                            output,
                            recipeKey(
                                            "cells/standard/" + cell.id().getPath()));
            cell(output, cell, component, housing);
        }

        private void portable(
                RecipeOutput output, ItemDefinition<?> cell, ItemDefinition<?> component, ItemDefinition<?> housing) {
            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, cell)
                    .requires(AEBlocks.ME_CHEST)
                    .requires(component)
                    .requires(AEBlocks.DENSE_ENERGY_CELL)
                    .requires(housing)
                    .unlockedBy("has_" + housing.id().getPath(), has(housing))
                    .unlockedBy("has_" + component.id().getPath(), has(component))
                    .unlockedBy("has_dense_energy_cell", has(AEBlocks.DENSE_ENERGY_CELL))
                    .save(
                            output,
                            recipeKey(
                                            "cells/portable/" + cell.id().getPath()));
            output.accept(
                    recipeKey("cells/portable/" + cell.id().getPath() + "_disassembly"),
                    new StorageCellDisassemblyRecipe(
                            cell.asItem(),
                            List.of(
                                    component.template(),
                                    housing.template(),
                                    AEBlocks.ME_CHEST.item().template(),
                                    AEBlocks.DENSE_ENERGY_CELL.item().template())),
                    null);
        }

        private void craftingBlock(RecipeOutput output, BlockDefinition<?> unit, ItemLike part) {
            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, unit)
                    .requires(MEGABlocks.MEGA_CRAFTING_UNIT)
                    .requires(part)
                    .unlockedBy("has_mega_crafting_unit", has(MEGABlocks.MEGA_CRAFTING_UNIT))
                    .save(
                            output,
                            recipeKey("crafting/" + unit.id().getPath()));
            output.accept(
                    recipeKey("crafting/" + unit.id().getPath() + "_disassembly"),
                    new CraftingUnitTransformRecipe(unit.block(), part.asItem()),
                    null);
        }

        private static RecipeOutput conditional(RecipeOutput output, Addons addon) {
            return output.withConditions(new ModLoadedCondition(addon.getModId()));
        }

        // Registries.RECIPE's Recipe<?> type argument has no nullness annotation, which IntelliJ reports at every
        // ResourceKey.create call; once here instead of once per recipe.
        @SuppressWarnings("NullableProblems")
        private static ResourceKey<Recipe<?>> recipeKey(String path) {
            return ResourceKey.create(Registries.RECIPE, MEGACells.makeId(path));
        }
    }
}
