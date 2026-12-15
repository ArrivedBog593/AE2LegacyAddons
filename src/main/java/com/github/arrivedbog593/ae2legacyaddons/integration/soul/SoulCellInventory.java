package com.github.arrivedbog593.ae2legacyaddons.integration.soul;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.cells.CellState;
import appeng.api.storage.cells.ISaveProvider;
import appeng.api.storage.cells.StorageCell;
import appeng.core.definitions.AEItems;
import com.buuz135.soulplied_energistics.applied.SoulKey;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGAComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * What a soul cell holds: one amount of souls, up to its capacity, with no per-type overhead (there is only one kind
 * of soul). Adapted from Applied Soul's {@code SoulCellInventory} (MIT, Y_Xiao233).
 */
public class SoulCellInventory implements StorageCell {
    private final SoulCellItem cell;
    private final ItemStack stack;
    private final @Nullable ISaveProvider container;
    private long souls;
    private boolean persisted = true;

    SoulCellInventory(SoulCellItem cell, ItemStack stack, @Nullable ISaveProvider container) {
        this.cell = cell;
        this.stack = stack;
        this.container = container;
        souls = stack.getOrDefault(MEGAComponents.SOUL_CELL_AMOUNT, 0L);
    }

    public long getSouls() {
        return souls;
    }

    public long getCapacity() {
        return cell.getCapacity();
    }

    public long getUsedBytes() {
        var perByte = SoulKey.INSTANCE.getType().getAmountPerByte();
        return (souls + perByte - 1) / perByte;
    }

    public long getTotalBytes() {
        return getCapacity() / SoulKey.INSTANCE.getType().getAmountPerByte();
    }

    @Override
    public CellState getStatus() {
        if (souls == 0) {
            return CellState.EMPTY;
        }
        if (souls >= getCapacity()) {
            return CellState.FULL;
        }
        if (souls > getCapacity() / 2) {
            return CellState.TYPES_FULL;
        }
        return CellState.NOT_EMPTY;
    }

    @Override
    public double getIdleDrain() {
        return cell.getTier().idleDrain();
    }

    @Override
    public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (amount <= 0 || !(what instanceof SoulKey)) {
            return 0;
        }

        var inserted = Math.clamp(getCapacity() - souls, 0, amount);
        if (mode == Actionable.MODULATE && inserted > 0) {
            souls += inserted;
            saveChanges();
        }
        // A void card swallows what does not fit.
        return cell.getUpgrades(stack).isInstalled(AEItems.VOID_CARD) ? amount : inserted;
    }

    @Override
    public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (amount <= 0 || souls <= 0 || !(what instanceof SoulKey)) {
            return 0;
        }

        var extracted = Math.min(amount, souls);
        if (mode == Actionable.MODULATE) {
            souls -= extracted;
            saveChanges();
        }
        return extracted;
    }

    private void saveChanges() {
        persisted = false;
        if (container != null) {
            container.saveChanges();
        } else {
            persist();
        }
    }

    @Override
    public void persist() {
        if (persisted) {
            return;
        }
        if (souls <= 0) {
            stack.remove(MEGAComponents.SOUL_CELL_AMOUNT);
        } else {
            stack.set(MEGAComponents.SOUL_CELL_AMOUNT, souls);
        }
        persisted = true;
    }

    @Override
    public void getAvailableStacks(KeyCounter out) {
        if (souls > 0) {
            out.add(SoulKey.INSTANCE, souls);
        }
    }

    @Override
    public boolean canFitInsideCell() {
        return souls == 0;
    }

    @Override
    public Component getDescription() {
        return stack.getHoverName();
    }
}
