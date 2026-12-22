package com.github.arrivedbog593.ae2legacyaddons.definition;

import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.recipe.CrystalGrowthRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The recipe types of AE2 Things' machines: the Crystal Growth Chamber's. */
public final class AE2ThingsRecipes {
    static final DeferredRegister<RecipeType<?>> TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, AE2LegacyAddons.MOD_ID);
    static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, AE2LegacyAddons.MOD_ID);

    public static final RecipeType<CrystalGrowthRecipe> CRYSTAL_GROWTH = RecipeType.simple(
            AE2LegacyAddons.id("crystal_growth"));

    static {
        TYPES.register("crystal_growth", () -> CRYSTAL_GROWTH);
        SERIALIZERS.register("crystal_growth", () -> CrystalGrowthRecipe.SERIALIZER);
    }

    private AE2ThingsRecipes() {}
}
