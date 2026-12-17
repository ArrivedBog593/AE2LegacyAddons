package com.github.arrivedbog593.ae2legacyaddons.datagen;

import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.ItemDefinition;
import appeng.recipes.game.StorageCellDisassemblyRecipe;
import appeng.recipes.game.StorageCellUpgradeRecipe;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppBotBlocks;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppBotItems;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Applied Botanics' recipes, as it had them: the housing from Gaia Spirits and manasteel, cells and portable cells from
 * the housing and an AE2 storage component, upgrades to a higher tier, the disassembly that shift-use takes a cell
 * apart with, and the Fluix Mana Pool from a Fabulous Mana Pool and an ME Interface. All of them only load with
 * Botania.
 */
public class AppBotRecipeProvider extends RecipeProvider.Runner {
    public AppBotRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @NotNull
    @Override
    protected RecipeProvider createRecipeProvider(
            @NotNull HolderLookup.Provider registries, @NotNull RecipeOutput output) {
        return new Provider(registries, output.withConditions(new ModLoadedCondition(Addons.BOTANIA.getModId())));
    }

    @NotNull
    @Override
    public String getName() {
        return "Applied Botanics Recipes";
    }

    private static class Provider extends RecipeProvider {
        private static final Map<String, ItemDefinition<?>> COMPONENTS = Map.of(
                "1k", AEItems.CELL_COMPONENT_1K,
                "4k", AEItems.CELL_COMPONENT_4K,
                "16k", AEItems.CELL_COMPONENT_16K,
                "64k", AEItems.CELL_COMPONENT_64K,
                "256k", AEItems.CELL_COMPONENT_256K);

        protected Provider(HolderLookup.Provider registries, RecipeOutput output) {
            super(registries, output);
        }

        @Override
        protected void buildRecipes() {
            var housing = AppBotItems.MANA_CELL_HOUSING;
            var gaiaSpirit = botania("life_essence");

            ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, housing)
                    .pattern("qsq")
                    .pattern("s s")
                    .pattern("mmm")
                    .define('q', AEBlocks.QUARTZ_GLASS)
                    .define('s', gaiaSpirit)
                    .define('m', botania("manasteel_ingot"))
                    .unlockedBy("has_gaia_spirit", has(gaiaSpirit))
                    .save(output, recipeKey("appbot/" + housing.id().getPath()));

            // As in Applied Botanics: a Fabulous Mana Pool and an ME Interface.
            var fluixPool = AppBotBlocks.FLUIX_MANA_POOL;
            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, fluixPool)
                    .requires(botania("fabulous_pool"))
                    .requires(AEBlocks.INTERFACE)
                    .unlockedBy("has_interface", has(AEBlocks.INTERFACE))
                    .save(output, recipeKey("appbot/" + fluixPool.id().getPath()));

            var cells = new ArrayList<AppBotItems.Cell>();
            var portables = new ArrayList<AppBotItems.Cell>();
            for (var cell : AppBotItems.getCells()) {
                (cell.portable() ? portables : cells).add(cell);
            }

            for (var cell : cells) {
                var id = cell.item().id().getPath();
                var component = component(cell);
                ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, cell.item())
                        .requires(housing)
                        .requires(component)
                        .unlockedBy("has_" + component.id().getPath(), has(component))
                        .unlockedBy("has_" + housing.id().getPath(), has(housing))
                        .save(output, recipeKey("appbot/cells/" + id));
                disassembly(cell, List.of(housing.template(), component.template()));
            }
            upgrades(cells);

            for (var cell : portables) {
                var id = cell.item().id().getPath();
                var component = component(cell);
                ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, cell.item())
                        .requires(AEBlocks.ME_CHEST)
                        .requires(component)
                        .requires(AEBlocks.ENERGY_CELL)
                        .requires(housing)
                        .unlockedBy("has_" + housing.id().getPath(), has(housing))
                        .unlockedBy("has_energy_cell", has(AEBlocks.ENERGY_CELL))
                        .save(output, recipeKey("appbot/portable/" + id));
                disassembly(
                        cell,
                        List.of(
                                AEBlocks.ME_CHEST.item().template(),
                                AEBlocks.ENERGY_CELL.item().template(),
                                housing.template(),
                                component.template()));
            }
            upgrades(portables);
        }

        // Botania's item, by id: Botania is loaded in data runs.
        private static Item botania(String path) {
            var id = Identifier.fromNamespaceAndPath("botania", path);
            return BuiltInRegistries.ITEM.getOptional(id)
                    .orElseThrow(() -> new IllegalStateException("Not loaded in data runs: " + id));
        }

        private static ItemDefinition<?> component(AppBotItems.Cell cell) {
            return COMPONENTS.get(cell.tier().namePrefix());
        }

        private void disassembly(AppBotItems.Cell cell, List<ItemStackTemplate> parts) {
            output.accept(
                    recipeKey("appbot/disassembly/" + cell.item().id().getPath()),
                    new StorageCellDisassemblyRecipe(cell.item().asItem(), parts),
                    null);
        }

        // As AE2 does for its cells: a cell goes straight to any higher tier with that tier's component, and gives
        // back its own.
        private void upgrades(List<AppBotItems.Cell> tiers) {
            for (var i = 0; i < tiers.size(); i++) {
                var from = tiers.get(i);
                for (var j = i + 1; j < tiers.size(); j++) {
                    var to = tiers.get(j);
                    output.accept(
                            recipeKey("appbot/upgrade/" + from.item().id().getPath() + "_to_"
                                    + to.tier().namePrefix()),
                            new StorageCellUpgradeRecipe(
                                    from.item().asItem(),
                                    component(to).asItem(),
                                    to.item().asItem(),
                                    component(from).asItem()),
                            null);
                }
            }
        }

        @SuppressWarnings("NullableProblems") // Same as in MEGARecipeProvider#recipeKey
        private static ResourceKey<Recipe<?>> recipeKey(String path) {
            return ResourceKey.create(Registries.RECIPE, AE2LegacyAddons.id(path));
        }
    }
}
