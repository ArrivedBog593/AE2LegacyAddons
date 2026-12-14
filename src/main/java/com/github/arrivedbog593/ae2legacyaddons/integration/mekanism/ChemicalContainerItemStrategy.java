package com.github.arrivedbog593.ae2legacyaddons.integration.mekanism;

import appeng.api.behaviors.ContainerItemStrategy;
import appeng.api.config.Actionable;
import appeng.api.stacks.GenericStack;
import mekanism.api.Action;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Chemical containers (Mekanism's tanks, canisters...) in ME terminals: clicking a chemical with one fills it, clicking
 * the terminal with one empties it into the network.
 */
@SuppressWarnings("UnstableApiUsage") // AE2's storage behaviours API is marked experimental
public final class ChemicalContainerItemStrategy implements ContainerItemStrategy<ChemicalKey, ItemStack> {
    @Nullable
    @Override
    public GenericStack getContainedStack(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }

        var handler = stack.getCapability(ChemicalCapabilities.ITEM);
        if (handler == null) {
            return null;
        }

        var chemical = handler.extractChemical(Long.MAX_VALUE, Action.SIMULATE);
        var key = ChemicalKey.of(chemical);
        return key == null ? null : new GenericStack(key, chemical.getAmount());
    }

    @Nullable
    @Override
    public ItemStack findCarriedContext(Player player, AbstractContainerMenu menu) {
        var carried = menu.getCarried();
        return carried.getCapability(ChemicalCapabilities.ITEM) != null ? carried : null;
    }

    @Nullable
    @Override
    public ItemStack findPlayerSlotContext(Player player, int slot) {
        var stack = player.getInventory().getItem(slot);
        return stack.getCapability(ChemicalCapabilities.ITEM) != null ? stack : null;
    }

    @Override
    public long extract(ItemStack context, ChemicalKey what, long amount, Actionable mode) {
        var handler = context.getCapability(ChemicalCapabilities.ITEM);
        if (handler == null) {
            return 0;
        }
        return handler.extractChemical(what.toStack(amount), ChemicalHandlerFacade.action(mode)).getAmount();
    }

    @Override
    public long insert(ItemStack context, ChemicalKey what, long amount, Actionable mode) {
        var handler = context.getCapability(ChemicalCapabilities.ITEM);
        if (handler == null) {
            return 0;
        }
        return amount - handler.insertChemical(what.toStack(amount), ChemicalHandlerFacade.action(mode)).getAmount();
    }

    @Override
    public void playFillSound(Player player, ChemicalKey what) {
        player.playSound(SoundEvents.BUCKET_FILL);
    }

    @Override
    public void playEmptySound(Player player, ChemicalKey what) {
        player.playSound(SoundEvents.BUCKET_EMPTY);
    }

    @Nullable
    @Override
    public GenericStack getExtractableContent(ItemStack context) {
        return getContainedStack(context);
    }
}
