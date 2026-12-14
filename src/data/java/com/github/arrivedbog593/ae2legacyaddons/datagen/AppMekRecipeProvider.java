package com.github.arrivedbog593.ae2legacyaddons.datagen;

import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.ItemDefinition;
import appeng.recipes.game.StorageCellDisassemblyRecipe;
import appeng.recipes.game.StorageCellUpgradeRecipe;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppMekItems;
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
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Applied Mekanistics' recipes, as it had them: the housing from osmium, cells and portable cells from the housing and
 * an AE2 storage component, upgrades to a higher tier, and the disassembly that shift-use takes a cell apart with. All
 * of them only load with Mekanism.
 */
public class AppMekRecipeProvider extends RecipeProvider.Runner {
    public AppMekRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @NotNull
    @Override
    protected RecipeProvider createRecipeProvider(
            @NotNull HolderLookup.Provider registries, @NotNull RecipeOutput output) {
        return new Provider(registries, output.withConditions(new ModLoadedCondition(Addons.MEKANISM.getModId())));
    }

    @NotNull
    @Override
    public String getName() {
        return "Applied Mekanistics Recipes";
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
            var housing = AppMekItems.CHEMICAL_CELL_HOUSING;
            var osmium = ItemTags.create(Identifier.fromNamespaceAndPath("c", "ingots/osmium"));

            ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, housing)
                    .pattern("qrq")
                    .pattern("r r")
                    .pattern("ooo")
                    .define('q', AEBlocks.QUARTZ_GLASS)
                    .define('r', Tags.Items.DUSTS_REDSTONE)
                    .define('o', osmium)
                    .unlockedBy("has_redstone", has(Tags.Items.DUSTS_REDSTONE))
                    .save(output, recipeKey("appmek/" + housing.id().getPath()));

            var cells = new ArrayList<AppMekItems.Cell>();
            var portables = new ArrayList<AppMekItems.Cell>();
            for (var cell : AppMekItems.getCells()) {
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
                        .save(output, recipeKey("appmek/cells/" + id));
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
                        .save(output, recipeKey("appmek/portable/" + id));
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

        private static ItemDefinition<?> component(AppMekItems.Cell cell) {
            return COMPONENTS.get(cell.tier().namePrefix());
        }

        private void disassembly(AppMekItems.Cell cell, List<ItemStackTemplate> parts) {
            output.accept(
                    recipeKey("appmek/disassembly/" + cell.item().id().getPath()),
                    new StorageCellDisassemblyRecipe(cell.item().asItem(), parts),
                    null);
        }

        // As AE2 does for its cells: a cell goes straight to any higher tier with that tier's component, and gives
        // back its own.
        private void upgrades(List<AppMekItems.Cell> tiers) {
            for (var i = 0; i < tiers.size(); i++) {
                var from = tiers.get(i);
                for (var j = i + 1; j < tiers.size(); j++) {
                    var to = tiers.get(j);
                    output.accept(
                            recipeKey("appmek/upgrade/" + from.item().id().getPath() + "_to_"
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
