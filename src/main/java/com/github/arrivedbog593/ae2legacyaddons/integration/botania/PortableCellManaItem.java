package com.github.arrivedbog593.ae2legacyaddons.integration.botania;

import appeng.api.config.Actionable;
import appeng.api.networking.energy.IEnergySource;
import appeng.api.networking.security.IActionSource;
import appeng.api.storage.MEStorage;
import appeng.api.storage.StorageCells;
import appeng.api.storage.StorageHelper;
import appeng.items.tools.powered.AbstractPortableCell;
import com.google.common.primitives.Ints;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;
import velrondevs.botania.api.mana.ManaItem;

/**
 * A portable mana cell as Botania's mana items are: it fills from and drains into Mana Pools, and Botania's tools draw
 * mana from it as from a Mana Tablet, each move paid for with the cell's own power. Adapted from Applied Botanics'
 * {@code MEStorageManaItem}.
 */
public final class PortableCellManaItem implements ManaItem {
    private final MEStorage storage;
    private final IEnergySource energy;

    private PortableCellManaItem(MEStorage storage, IEnergySource energy) {
        this.storage = storage;
        this.energy = energy;
    }

    public static @Nullable ManaItem of(ItemStack stack) {
        if (!(stack.getItem() instanceof AbstractPortableCell cell)) {
            return null;
        }
        var storage = StorageCells.getCellInventory(stack, null);
        if (storage == null) {
            return null;
        }
        return new PortableCellManaItem(storage, (amount, mode, multiplier) -> {
            var power = multiplier.multiply(amount);
            return multiplier.divide(mode == Actionable.SIMULATE
                    ? Math.min(power, cell.getAECurrentPower(stack))
                    : cell.extractAEPower(stack, power, Actionable.MODULATE));
        });
    }

    @Override
    public int getMana() {
        return (int) StorageHelper.poweredExtraction(
                energy, storage, ManaKey.INSTANCE, Integer.MAX_VALUE, IActionSource.empty(), Actionable.SIMULATE);
    }

    @Override
    public int getMaxMana() {
        var room = StorageHelper.poweredInsert(
                energy, storage, ManaKey.INSTANCE, Integer.MAX_VALUE, IActionSource.empty(), Actionable.SIMULATE);
        return Ints.saturatedCast(getMana() + room);
    }

    @Override
    public void addMana(int mana) {
        if (mana > 0) {
            StorageHelper.poweredInsert(energy, storage, ManaKey.INSTANCE, mana, IActionSource.empty());
        } else if (mana < 0) {
            StorageHelper.poweredExtraction(energy, storage, ManaKey.INSTANCE, -mana, IActionSource.empty());
        }
    }

    @Override
    public boolean canReceiveManaFromPool(BlockEntity pool) {
        return true;
    }

    @Override
    public boolean canReceiveManaFromItem(ItemStack otherStack) {
        return true;
    }

    @Override
    public boolean canExportManaToPool(BlockEntity pool) {
        return true;
    }

    @Override
    public boolean canExportManaToItem(ItemStack otherStack) {
        return true;
    }

    @Override
    public boolean isNoExport() {
        return false;
    }
}
