package com.github.arrivedbog593.ae2legacyaddons.integration.botania.client;

import appeng.api.stacks.GenericStack;
import appeng.client.integrations.jei.GenericEntryStackHelper;
import appeng.client.integrations.jei.transfer.EncodePatternTransferHandler;
import appeng.integration.modules.itemlists.EncodingHelper;
import appeng.menu.me.items.PatternEncodingTermMenu;
import com.github.arrivedbog593.ae2legacyaddons.integration.botania.ManaKey;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import org.jspecify.annotations.Nullable;
import velrondevs.botania.api.recipe.ManaInfusionRecipe;
import velrondevs.botania.api.recipe.RunicAltarRecipe;
import velrondevs.botania.api.recipe.TerrestrialAgglomerationRecipe;
import velrondevs.botania.client.integration.jei.ManaPoolRecipeCategory;
import velrondevs.botania.client.integration.jei.RunicAltarRecipeCategory;
import velrondevs.botania.client.integration.jei.TerrestrialAgglomerationRecipeCategory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.ToIntFunction;

/**
 * Ours: JEI's "+" on a Terrestrial Agglomeration Plate, Runic Altar or Mana Infusion recipe, in AE2's pattern
 * encoding terminal, encodes the recipe's mana as well as its items. Botania draws the mana as a bar, not as an
 * ingredient, so AE2's own transfer left it out, and a pattern sent to the plate or the altar
 * ({@code ManaCraftingTarget}) needs it. A pool has mana of its own, but with it in the pattern AE2 checks there is
 * enough before it starts (a pool fed by spreaders can have it taken out of the pattern).
 * Anything but the encoding itself (the highlight of craftable slots) is AE2's.
 */
public final class ManaPatternTransfer<R> implements IRecipeTransferHandler<PatternEncodingTermMenu, R> {
    private final IRecipeType<R> recipeType;
    private final ToIntFunction<R> mana;
    private final EncodePatternTransferHandler<PatternEncodingTermMenu> ae2;

    private ManaPatternTransfer(
            IRecipeType<R> recipeType,
            ToIntFunction<R> mana,
            EncodePatternTransferHandler<PatternEncodingTermMenu> ae2) {
        this.recipeType = recipeType;
        this.mana = mana;
        this.ae2 = ae2;
    }

    /** For the plate, the altar and the pool, ahead of AE2's handler for every other recipe. */
    public static void register(IRecipeTransferRegistration registration) {
        var ae2 = new EncodePatternTransferHandler<>(
                PatternEncodingTermMenu.TYPE, PatternEncodingTermMenu.class, registration.getTransferHelper());
        registration.addRecipeTransferHandler(
                new ManaPatternTransfer<>(
                        TerrestrialAgglomerationRecipeCategory.TYPE, TerrestrialAgglomerationRecipe::getMana, ae2),
                TerrestrialAgglomerationRecipeCategory.TYPE);
        registration.addRecipeTransferHandler(
                new ManaPatternTransfer<>(RunicAltarRecipeCategory.TYPE, RunicAltarRecipe::getManaUsage, ae2),
                RunicAltarRecipeCategory.TYPE);
        registration.addRecipeTransferHandler(
                new ManaPatternTransfer<>(ManaPoolRecipeCategory.TYPE, ManaInfusionRecipe::getManaToConsume, ae2),
                ManaPoolRecipeCategory.TYPE);
    }

    // Still the method JEI 29 requires (its replacement calls it by default), as AE2's own handler does.
    @SuppressWarnings("removal")
    @Override
    public @Nullable IRecipeTransferError transferRecipe(
            PatternEncodingTermMenu menu,
            R recipe,
            IRecipeSlotsView slots,
            Player player,
            boolean maxTransfer,
            boolean doTransfer) {
        if (!doTransfer) {
            return ae2.transferRecipe(menu, recipe, slots, player, maxTransfer, false);
        }
        var inputs = new ArrayList<>(GenericEntryStackHelper.ofInputs(slots));
        var recipeMana = mana.applyAsInt(recipe);
        if (recipeMana > 0) {
            inputs.add(List.of(new GenericStack(ManaKey.INSTANCE, recipeMana)));
        }
        EncodingHelper.encodeProcessingRecipe(menu, inputs, GenericEntryStackHelper.ofOutputs(slots));
        return null;
    }

    @Override
    public Class<? extends PatternEncodingTermMenu> getContainerClass() {
        return PatternEncodingTermMenu.class;
    }

    @Override
    public Optional<MenuType<PatternEncodingTermMenu>> getMenuType() {
        return Optional.of(PatternEncodingTermMenu.TYPE);
    }

    @Override
    public IRecipeType<R> getRecipeType() {
        return recipeType;
    }
}
