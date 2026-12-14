package com.github.arrivedbog593.ae2legacyaddons.integration.mekanism.client;

import appeng.api.stacks.GenericStack;
import appeng.client.api.integrations.jei.IngredientConverter;
import com.github.arrivedbog593.ae2legacyaddons.integration.mekanism.ChemicalKey;
import mekanism.api.IMekanismAccess;
import mekanism.api.chemical.ChemicalStack;
import mezz.jei.api.ingredients.IIngredientType;
import org.jetbrains.annotations.Nullable;

/**
 * Lets AE2's JEI plugin handle Mekanism's chemical ingredients: R/U on chemicals in ME terminals, dragging chemicals
 * from JEI into pattern and interface slots, recipe transfers with chemical inputs. Only loaded with JEI installed.
 */
public final class ChemicalIngredientConverter implements IngredientConverter<ChemicalStack> {
    private final IIngredientType<ChemicalStack> ingredientType =
            IMekanismAccess.INSTANCE.jeiHelper().getChemicalStackHelper().getIngredientType();

    @Override
    public IIngredientType<ChemicalStack> getIngredientType() {
        return ingredientType;
    }

    @Nullable
    @Override
    public ChemicalStack getIngredientFromStack(GenericStack stack) {
        return stack.what() instanceof ChemicalKey key ? key.toStack(Math.max(1, stack.amount())) : null;
    }

    @Nullable
    @Override
    public GenericStack getStackFromIngredient(ChemicalStack ingredient) {
        var key = ChemicalKey.of(ingredient);
        return key == null ? null : new GenericStack(key, ingredient.getAmount());
    }
}
