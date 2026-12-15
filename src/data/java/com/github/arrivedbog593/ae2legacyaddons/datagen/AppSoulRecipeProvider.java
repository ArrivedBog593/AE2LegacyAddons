package com.github.arrivedbog593.ae2legacyaddons.datagen;

import appeng.core.ConventionTags;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.ItemDefinition;
import appeng.recipes.game.StorageCellDisassemblyRecipe;
import appeng.recipes.game.StorageCellUpgradeRecipe;
import appeng.recipes.handlers.InscriberProcessType;
import appeng.recipes.handlers.InscriberRecipeBuilder;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppSoulBlocks;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppSoulItems;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Applied Soul's recipes, as it had them: the housing and the cells from quartz glass, echo shards, plastic and a pink
 * slime ingot (Industrial Foregoing's), cells also from the housing and an AE2 storage component, plus (like AE2's
 * cells) upgrades to a higher tier and the disassembly that shift-use takes a cell apart with. All of them only load
 * with the soul mods. Industrial Foregoing's items are named by tag: the data runs go without it.
 */
public class AppSoulRecipeProvider extends RecipeProvider.Runner {
    public AppSoulRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @NotNull
    @Override
    protected RecipeProvider createRecipeProvider(
            @NotNull HolderLookup.Provider registries, @NotNull RecipeOutput output) {
        return new Provider(
                registries, output.withConditions(new ModLoadedCondition(Addons.APPLIEDSOUL.getModId())));
    }

    @NotNull
    @Override
    public String getName() {
        return "Applied Soul Recipes";
    }

    private static class Provider extends RecipeProvider {
        private static final Map<String, ItemDefinition<?>> COMPONENTS = Map.of(
                "1k", AEItems.CELL_COMPONENT_1K,
                "4k", AEItems.CELL_COMPONENT_4K,
                "16k", AEItems.CELL_COMPONENT_16K,
                "64k", AEItems.CELL_COMPONENT_64K,
                "256k", AEItems.CELL_COMPONENT_256K);
        private static final List<String> TIERS = List.of("1k", "4k", "16k", "64k", "256k");

        private static final TagKey<Item> PLASTICS = tag("plastics");
        private static final TagKey<Item> PINK_SLIME_INGOTS = tag("ingots/pink_slime");

        protected Provider(HolderLookup.Provider registries, RecipeOutput output) {
            super(registries, output);
        }

        @Override
        protected void buildRecipes() {
            var housing = AppSoulItems.SOUL_CELL_HOUSING;
            ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, housing)
                    .pattern("qeq")
                    .pattern("e e")
                    .pattern("psp")
                    .define('q', AEBlocks.QUARTZ_GLASS)
                    .define('e', Items.ECHO_SHARD)
                    .define('p', PLASTICS)
                    .define('s', PINK_SLIME_INGOTS)
                    .unlockedBy("has_echo_shard", has(Items.ECHO_SHARD))
                    .save(output, recipeKey("appsoul/" + housing.id().getPath()));

            var cells = AppSoulItems.getCells();
            for (var i = 0; i < cells.size(); i++) {
                var cell = cells.get(i);
                var id = cell.id().getPath();
                var component = COMPONENTS.get(TIERS.get(i));

                ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, cell)
                        .pattern("qeq")
                        .pattern("ece")
                        .pattern("psp")
                        .define('q', AEBlocks.QUARTZ_GLASS)
                        .define('e', Items.ECHO_SHARD)
                        .define('c', component)
                        .define('p', PLASTICS)
                        .define('s', PINK_SLIME_INGOTS)
                        .unlockedBy("has_" + component.id().getPath(), has(component))
                        .save(output, recipeKey("appsoul/cells/" + id));

                ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, cell)
                        .requires(housing)
                        .requires(component)
                        .unlockedBy("has_" + component.id().getPath(), has(component))
                        .unlockedBy("has_" + housing.id().getPath(), has(housing))
                        .save(output, recipeKey("appsoul/cells/" + id + "_with_housing"));

                output.accept(
                        recipeKey("appsoul/disassembly/" + id),
                        new StorageCellDisassemblyRecipe(
                                cell.asItem(), List.of(housing.template(), component.template())),
                        null);
            }
            upgrades(cells);

            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, AppSoulItems.RANGE_CARD)
                    .requires(AEItems.ADVANCED_CARD)
                    .requires(ConventionTags.ENDER_PEARL_DUST)
                    .unlockedBy("has_advanced_card", has(AEItems.ADVANCED_CARD))
                    .save(output, recipeKey("appsoul/" + AppSoulItems.RANGE_CARD.id().getPath()));

            InscriberRecipeBuilder.inscribe(Items.NETHER_STAR, AppSoulItems.ENDER_STAR, 1)
                    .setTop(Ingredient.of(AEItems.SINGULARITY))
                    .setBottom(Ingredient.of(items.getOrThrow(Tags.Items.ENDER_PEARLS)))
                    .setMode(InscriberProcessType.PRESS)
                    .save(output, AE2LegacyAddons.id("appsoul/" + AppSoulItems.ENDER_STAR.id().getPath()));

            ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, AppSoulBlocks.SOUL_COLLECTOR)
                    .pattern("ses")
                    .pattern("eie")
                    .pattern("ses")
                    .define('s', AppSoulItems.ENDER_STAR)
                    .define('e', Items.ECHO_SHARD)
                    .define('i', AEBlocks.INTERFACE)
                    .unlockedBy("has_ender_star", has(AppSoulItems.ENDER_STAR))
                    .save(output, recipeKey("appsoul/" + AppSoulBlocks.SOUL_COLLECTOR.id().getPath()));

            ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, AppSoulBlocks.SOUL_BROADCAST)
                    .pattern("ese")
                    .pattern("sis")
                    .pattern("ese")
                    .define('s', AppSoulItems.ENDER_STAR)
                    .define('e', Items.ECHO_SHARD)
                    .define('i', AEBlocks.INTERFACE)
                    .unlockedBy("has_ender_star", has(AppSoulItems.ENDER_STAR))
                    .save(output, recipeKey("appsoul/" + AppSoulBlocks.SOUL_BROADCAST.id().getPath()));

            ShapedRecipeBuilder.shaped(items, RecipeCategory.TOOLS, AppSoulItems.BROADCAST_CONNECT_TOOL)
                    .pattern("w")
                    .pattern("s")
                    .pattern("e")
                    .define('w', AEItems.WIRELESS_RECEIVER)
                    .define('s', AppSoulItems.ENDER_STAR)
                    .define('e', Items.ECHO_SHARD)
                    .unlockedBy("has_ender_star", has(AppSoulItems.ENDER_STAR))
                    .save(output, recipeKey("appsoul/" + AppSoulItems.BROADCAST_CONNECT_TOOL.id().getPath()));

            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, AppSoulItems.SOUL_CARD)
                    .requires(AEItems.ADVANCED_CARD)
                    .requires(Items.ECHO_SHARD)
                    .requires(Items.ECHO_SHARD)
                    .unlockedBy("has_advanced_card", has(AEItems.ADVANCED_CARD))
                    .save(output, recipeKey("appsoul/" + AppSoulItems.SOUL_CARD.id().getPath()));
        }

        // As AE2 does for its cells: a cell goes straight to any higher tier with that tier's component, and gives
        // back its own.
        private void upgrades(List<ItemDefinition<?>> cells) {
            for (var i = 0; i < cells.size(); i++) {
                var from = cells.get(i);
                for (var j = i + 1; j < cells.size(); j++) {
                    var to = cells.get(j);
                    output.accept(
                            recipeKey("appsoul/upgrade/" + from.id().getPath() + "_to_" + TIERS.get(j)),
                            new StorageCellUpgradeRecipe(
                                    from.asItem(),
                                    COMPONENTS.get(TIERS.get(j)).asItem(),
                                    to.asItem(),
                                    COMPONENTS.get(TIERS.get(i)).asItem()),
                            null);
                }
            }
        }

        private static TagKey<Item> tag(String path) {
            return ItemTags.create(Identifier.fromNamespaceAndPath("c", path));
        }

        @SuppressWarnings("NullableProblems") // Same as in MEGARecipeProvider#recipeKey
        private static ResourceKey<Recipe<?>> recipeKey(String path) {
            return ResourceKey.create(Registries.RECIPE, AE2LegacyAddons.id(path));
        }
    }
}
