package com.github.arrivedbog593.ae2legacyaddons.mixin;

import appeng.blockentity.misc.InscriberRecipes;
import appeng.recipes.handlers.InscriberRecipe;
import com.github.arrivedbog593.ae2legacyaddons.recipe.UniversalPress;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/**
 * The Universal Inscriber Press in AE2's inscriber recipe lookup: where a recipe's press slot is tested, it also
 * passes for the press slots it stands in for ({@link UniversalPress#standsIn}). That covers finding the recipe and
 * which presses the top and bottom slots accept, in AE2's inscriber and in ours.
 */
@Mixin(InscriberRecipes.class)
public abstract class InscriberRecipesMixin {
    // spotless:off
    @SuppressWarnings("OptionalUsedAsFieldOrParameterType") // The wrapped method's own
    @WrapOperation(
            method = {"findRecipe", "isValidOptionalIngredientCombination", "isValidOptionalIngredient"},
            at = @At(
                    value = "INVOKE",
                    target = "Lappeng/blockentity/misc/InscriberRecipes;testIngredient(Ljava/util/Optional;Lnet/minecraft/world/item/ItemStack;)Z"))
    // spotless:on
    private static boolean universalPress(
            Optional<Ingredient> ingredient,
            ItemStack stack,
            Operation<Boolean> original,
            @Local(name = "recipe") InscriberRecipe recipe) {
        return original.call(ingredient, stack)
                || UniversalPress.is(stack)
                        && ingredient.isPresent()
                        && UniversalPress.standsIn(recipe, ingredient.get());
    }
}
