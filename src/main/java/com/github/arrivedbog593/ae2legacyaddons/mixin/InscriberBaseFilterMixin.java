package com.github.arrivedbog593.ae2legacyaddons.mixin;

import appeng.blockentity.misc.InscriberBlockEntity;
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
 * The Universal Inscriber Press in AE2's inscriber's own inventory filter, which tests a recipe's press slots with a
 * copy of {@code InscriberRecipes#testIngredient} of its own: without this, AE2's inscriber turns the press away
 * (see {@link InscriberRecipesMixin} for the lookup itself).
 */
@Mixin(InscriberBlockEntity.BaseFilter.class)
public abstract class InscriberBaseFilterMixin {
    // spotless:off
    @SuppressWarnings("OptionalUsedAsFieldOrParameterType") // The wrapped method's own
    @WrapOperation(
            method = "allowInsert",
            at = @At(
                    value = "INVOKE",
                    target = "Lappeng/blockentity/misc/InscriberBlockEntity;testIngredient(Ljava/util/Optional;Lnet/minecraft/world/item/ItemStack;)Z"))
    // spotless:on
    private boolean universalPress(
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
