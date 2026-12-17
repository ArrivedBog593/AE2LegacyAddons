package com.github.arrivedbog593.ae2legacyaddons.integration.botania.client;

import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.advanced.ISimpleRecipeManagerPlugin;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IAdvancedRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import org.jspecify.annotations.Nullable;
import velrondevs.botania.client.integration.jei.BreweryRecipeCategory;
import velrondevs.botania.client.integration.jei.ManaPoolRecipeCategory;
import velrondevs.botania.client.integration.jei.RunicAltarRecipeCategory;
import velrondevs.botania.client.integration.jei.TerrestrialAgglomerationRecipeCategory;

import java.util.List;

/**
 * Ours: JEI's uses of mana (U on it, in JEI or in a terminal) list Botania's recipes that spend mana: mana infusion,
 * the Terrestrial Agglomeration Plate, the Runic Altar and the Botanical Brewery. Botania draws their mana as a bar,
 * not as an ingredient, so JEI found no use for it. Each of those categories lists all its recipes for it; the recipes
 * themselves come from JEI, once it runs.
 */
public final class ManaRecipeUses<T> implements ISimpleRecipeManagerPlugin<T> {
    private static @Nullable IJeiRuntime runtime;

    private final IRecipeType<T> recipeType;

    private ManaRecipeUses(IRecipeType<T> recipeType) {
        this.recipeType = recipeType;
    }

    public static void register(IAdvancedRegistration registration) {
        add(registration, ManaPoolRecipeCategory.TYPE);
        add(registration, TerrestrialAgglomerationRecipeCategory.TYPE);
        add(registration, RunicAltarRecipeCategory.TYPE);
        add(registration, BreweryRecipeCategory.TYPE);
    }

    private static <T> void add(IAdvancedRegistration registration, IRecipeType<T> recipeType) {
        registration.addSimpleRecipeManagerPlugin(recipeType, new ManaRecipeUses<>(recipeType));
    }

    public static void setRuntime(@Nullable IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
    }

    @Override
    public boolean isHandledInput(ITypedIngredient<?> input) {
        return input.getType() == ManaJei.MANA;
    }

    @Override
    public boolean isHandledOutput(ITypedIngredient<?> output) {
        return false;
    }

    // Every recipe of the category: all of them spend mana. Asked without a focus, the lookup reaches only
    // getAllRecipes, which adds nothing, so it never comes back here.
    @Override
    public List<T> getRecipesForInput(ITypedIngredient<?> input) {
        var jei = runtime;
        if (jei == null || !isHandledInput(input)) {
            return List.of();
        }
        return jei.getRecipeManager().createRecipeLookup(recipeType).get().toList();
    }

    @Override
    public List<T> getRecipesForOutput(ITypedIngredient<?> output) {
        return List.of();
    }

    // The category's own recipes are listed by Botania.
    @Override
    public List<T> getAllRecipes() {
        return List.of();
    }
}
