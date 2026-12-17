package com.github.arrivedbog593.ae2legacyaddons.integration.botania;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.cells.CellState;
import appeng.api.storage.cells.ICellHandler;
import appeng.api.storage.cells.ISaveProvider;
import appeng.api.storage.cells.StorageCell;
import appeng.items.AEBaseItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import org.jspecify.annotations.Nullable;

/**
 * Ours: a creative cell of endless mana, ready to use (AE2's creative cell gives it too, once mana is set in its
 * configuration). In a drive it gives the network as much mana as is asked for, and takes and voids any mana sent to
 * it, as AE2's creative cell does with each of its items: a crafting CPU must be able to return the mana a job did not
 * use. It never asks to be preferred, so the network keeps its mana in the cells that already hold mana first.
 * Only in creative: it has no recipe.
 */
public final class CreativeManaCellItem extends AEBaseItem {
    public static final ICellHandler HANDLER = new Handler();

    public CreativeManaCellItem(Properties properties) {
        super(properties.stacksTo(1).rarity(Rarity.EPIC));
    }

    private static final class Handler implements ICellHandler {
        @Override
        public boolean isCell(ItemStack stack) {
            return stack.getItem() instanceof CreativeManaCellItem;
        }

        @Override
        public @Nullable StorageCell getCellInventory(ItemStack stack, @Nullable ISaveProvider host) {
            return isCell(stack) ? new Inventory(stack) : null;
        }
    }

    private record Inventory(ItemStack stack) implements StorageCell {
        // As much as AE2's creative cell shows of each of its items.
        private static final int SHOWN = Integer.MAX_VALUE;

        @Override
        public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
            return what instanceof ManaKey ? amount : 0;
        }

        @Override
        public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
            return what instanceof ManaKey ? amount : 0;
        }

        @Override
        public void getAvailableStacks(KeyCounter out) {
            out.add(ManaKey.INSTANCE, SHOWN);
        }

        @Override
        public CellState getStatus() {
            return CellState.TYPES_FULL; // As AE2's creative cell.
        }

        @Override
        public double getIdleDrain() {
            return 0;
        }

        @Override
        public void persist() {}

        @Override
        public Component getDescription() {
            return stack.getHoverName();
        }
    }
}
