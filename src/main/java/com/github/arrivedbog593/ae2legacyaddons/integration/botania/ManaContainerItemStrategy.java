package com.github.arrivedbog593.ae2legacyaddons.integration.botania;

import appeng.api.behaviors.ContainerItemStrategy;
import appeng.api.config.Actionable;
import appeng.api.stacks.GenericStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import velrondevs.botania.api.BotaniaCapabilities;
import velrondevs.botania.api.mana.ManaItem;
import velrondevs.botania.registry.BotaniaSounds;

/**
 * Botania's mana items (the Mana Tablet, rings, mirrors...) in ME terminals: clicking the mana with one fills it,
 * clicking the terminal with one empties it into the network. Adapted from Applied Botanics'
 * {@code ManaContainerItemStrategy}.
 */
@SuppressWarnings("UnstableApiUsage") // AE2's storage behaviours API is marked experimental
public final class ManaContainerItemStrategy implements ContainerItemStrategy<ManaKey, ItemStack> {
    @Override
    public @Nullable GenericStack getContainedStack(ItemStack stack) {
        var item = manaItem(stack);
        return item == null ? null : new GenericStack(ManaKey.INSTANCE, item.getMana());
    }

    @Override
    public @Nullable ItemStack findCarriedContext(Player player, AbstractContainerMenu menu) {
        var carried = menu.getCarried();
        return manaItem(carried) != null ? carried : null;
    }

    @Override
    public @Nullable ItemStack findPlayerSlotContext(Player player, int slot) {
        var stack = player.getInventory().getItem(slot);
        return manaItem(stack) != null ? stack : null;
    }

    @Override
    public long extract(ItemStack context, ManaKey what, long amount, Actionable mode) {
        var item = manaItem(context);
        if (item == null) {
            return 0;
        }
        var extracted = (int) Math.min(amount, item.getMana());
        if (extracted > 0 && mode == Actionable.MODULATE) {
            item.addMana(-extracted);
        }
        return extracted;
    }

    @Override
    public long insert(ItemStack context, ManaKey what, long amount, Actionable mode) {
        var item = manaItem(context);
        if (item == null) {
            return 0;
        }
        var room = Math.max(0, item.getMaxMana() - item.getMana());
        var inserted = (int) Math.min(amount, room);
        if (inserted > 0 && mode == Actionable.MODULATE) {
            item.addMana(inserted);
        }
        return inserted;
    }

    @Override
    public void playFillSound(Player player, ManaKey what) {
        player.playSound(BotaniaSounds.manaPoolCraft);
    }

    @Override
    public void playEmptySound(Player player, ManaKey what) {
        player.playSound(BotaniaSounds.blackLotus);
    }

    @Override
    public @Nullable GenericStack getExtractableContent(ItemStack context) {
        return getContainedStack(context);
    }

    private static @Nullable ManaItem manaItem(ItemStack stack) {
        return stack.isEmpty() ? null : stack.getCapability(BotaniaCapabilities.MANA_ITEM);
    }
}
