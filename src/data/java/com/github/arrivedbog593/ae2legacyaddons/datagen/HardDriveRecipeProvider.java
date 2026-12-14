package com.github.arrivedbog593.ae2legacyaddons.datagen;

import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.ItemDefinition;
import appeng.recipes.game.StorageCellDisassemblyRecipe;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppMekItems;
import com.github.arrivedbog593.ae2legacyaddons.definition.HardDrives;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGAItems;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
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
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Hard Drive recipes, in the scheme AE2 MEGA Things used for its DISKs: a housing is the matching AE2/MEGA cell housing
 * wrapped in vibrant quartz glass, redstone and netherite; a drive is the same around a storage component, or a
 * housing plus a component. Each drive also gets the disassembly recipe that shift-use takes it apart with. Chemical
 * drives and their housings only load with Mekanism.
 */
public class HardDriveRecipeProvider extends RecipeProvider.Runner {
    public HardDriveRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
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
        return "Hard Drive Recipes";
    }

    private static class Provider extends RecipeProvider {
        protected Provider(HolderLookup.Provider registries, RecipeOutput output) {
            super(registries, output);
        }

        // Each Hard Drive housing wraps the matching AE2/MEGA cell housing.
        private static final Map<ItemDefinition<?>, ItemLike> CELL_HOUSINGS = Map.of(
                HardDrives.ITEM_HOUSING, AEItems.ITEM_CELL_HOUSING,
                HardDrives.FLUID_HOUSING, AEItems.FLUID_CELL_HOUSING,
                HardDrives.CHEMICAL_HOUSING, AppMekItems.CHEMICAL_CELL_HOUSING,
                HardDrives.MEGA_ITEM_HOUSING, MEGAItems.MEGA_ITEM_CELL_HOUSING,
                HardDrives.MEGA_FLUID_HOUSING, MEGAItems.MEGA_FLUID_CELL_HOUSING,
                HardDrives.MEGA_CHEMICAL_HOUSING, MEGAItems.MEGA_CHEMICAL_CELL_HOUSING);

        // The integration each housing needs: its recipe only loads with that mod.
        private static final Map<ItemDefinition<?>, Addons> HOUSING_ADDONS = Map.of(
                HardDrives.CHEMICAL_HOUSING, Addons.MEKANISM,
                HardDrives.MEGA_CHEMICAL_HOUSING, Addons.MEKANISM);

        @Override
        protected void buildRecipes() {
            for (var housing : HardDrives.getHousings()) {
                housing(housing);
            }
            for (var drive : HardDrives.getDrives()) {
                drive(drive);
            }
        }

        private void housing(ItemDefinition<?> housing) {
            var output = outputFor(HOUSING_ADDONS.get(housing));
            ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, housing)
                    .pattern("qrq")
                    .pattern("r r")
                    .pattern("nhn")
                    .define('q', AEBlocks.QUARTZ_VIBRANT_GLASS)
                    .define('r', Tags.Items.DUSTS_REDSTONE)
                    .define('n', Tags.Items.INGOTS_NETHERITE)
                    .define('h', CELL_HOUSINGS.get(housing))
                    .unlockedBy("has_netherite_ingot", has(Tags.Items.INGOTS_NETHERITE))
                    .save(output, recipeKey("hard_drives/" + housing.id().getPath()));
        }

        private void drive(HardDrives.Definition drive) {
            var output = outputFor(drive.addon());
            var id = drive.item().id().getPath();
            var component = drive.tier().componentSupplier().get();
            var housing = drive.housing();

            ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, drive)
                    .pattern("qrq")
                    .pattern("rcr")
                    .pattern("nhn")
                    .define('q', AEBlocks.QUARTZ_VIBRANT_GLASS)
                    .define('r', Tags.Items.DUSTS_REDSTONE)
                    .define('n', Tags.Items.INGOTS_NETHERITE)
                    .define('c', component)
                    .define('h', CELL_HOUSINGS.get(housing))
                    .unlockedBy("has_component", has(component))
                    .save(output, recipeKey("hard_drives/" + id));

            ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, drive)
                    .requires(housing)
                    .requires(component)
                    .unlockedBy("has_housing", has(housing))
                    .save(output, recipeKey("hard_drives/" + id + "_with_housing"));

            output.accept(
                    recipeKey("hard_drives/" + id + "_disassembly"),
                    new StorageCellDisassemblyRecipe(
                            drive.asItem(), List.of(housing.template(), new ItemStackTemplate(component))),
                    null);
        }

        private RecipeOutput outputFor(@Nullable Addons addon) {
            return addon == null ? output : output.withConditions(new ModLoadedCondition(addon.getModId()));
        }

        @SuppressWarnings("NullableProblems") // Same as in MEGARecipeProvider#recipeKey
        private static ResourceKey<Recipe<?>> recipeKey(String path) {
            return ResourceKey.create(Registries.RECIPE, AE2LegacyAddons.id(path));
        }
    }
}
