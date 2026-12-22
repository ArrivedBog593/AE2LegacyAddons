package com.github.arrivedbog593.ae2legacyaddons.recipe;

import appeng.blockentity.misc.InscriberRecipes;
import appeng.core.definitions.AEItems;
import appeng.recipes.handlers.InscriberProcessType;
import appeng.recipes.handlers.InscriberRecipe;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.definition.AE2ThingsBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The Universal Inscriber Press (ours; the idea of AE2 Universal Press, which lists its recipes one by one): it stands
 * in for the press of any inscribing recipe, whichever mod adds it, without recipes of its own. Inscribing recipes
 * never use up their presses, so whatever they take in a press slot is a press: add-ons' presses are not in
 * {@code ae2:inscriber_presses} (only AE2's are, and that tag fills meteorites). Not in pressing recipes (processors,
 * which take printed circuits), not with the Name Press, and not where the result is the press itself (copying a
 * press with an iron block would not say which); its own copy is a recipe of ours. Applied in AE2's
 * {@link InscriberRecipes}, so in every machine that looks recipes up there (AE2's inscriber and ours), and in AE2's
 * inscriber's inventory filter, which has a test of its own.
 */
public final class UniversalPress {
    private UniversalPress() {}

    public static boolean is(ItemStack stack) {
        return AE2ThingsBlocks.UNIVERSAL_PRESS.is(stack);
    }

    /** Whether the press can take the place of this press slot's ingredient in the recipe. */
    public static boolean standsIn(InscriberRecipe recipe, Ingredient press) {
        if (recipe.getProcessType() != InscriberProcessType.INSCRIBE) {
            return false;
        }
        return !press.test(recipe.result().create()) && !press.test(AEItems.NAME_PRESS.stack());
    }

    /**
     * For recipe viewers: each recipe the press works in, with the press in place of the ones it stands in for (under
     * ids of ours made from the original's, so they stay apart from it; the recipes are not registered).
     */
    public static List<RecipeHolder<InscriberRecipe>> recipes(Level level) {
        var press = Optional.of(Ingredient.of(AE2ThingsBlocks.UNIVERSAL_PRESS));
        var recipes = new ArrayList<RecipeHolder<InscriberRecipe>>();
        for (var holder : InscriberRecipes.getRecipes(level)) {
            var recipe = holder.value();
            boolean top = recipe.getTopOptional()
                    .filter(ingredient -> standsIn(recipe, ingredient))
                    .isPresent();
            boolean bottom = recipe.getBottomOptional()
                    .filter(ingredient -> standsIn(recipe, ingredient))
                    .isPresent();
            if (top || bottom) {
                recipes.add(new RecipeHolder<>(
                        recipeKey(holder.id().identifier()),
                        new InscriberRecipe(
                                recipe.getMiddleInput(),
                                recipe.result(),
                                top ? press : recipe.getTopOptional(),
                                bottom ? press : recipe.getBottomOptional(),
                                recipe.getProcessType())));
            }
        }
        return recipes;
    }

    // Registries.RECIPE's Recipe<?> type argument has no nullness annotation, which IntelliJ reports.
    @SuppressWarnings("NullableProblems")
    private static ResourceKey<Recipe<?>> recipeKey(Identifier original) {
        return ResourceKey.create(
                Registries.RECIPE,
                AE2LegacyAddons.id("universal_press/" + original.getNamespace() + "/" + original.getPath()));
    }
}
