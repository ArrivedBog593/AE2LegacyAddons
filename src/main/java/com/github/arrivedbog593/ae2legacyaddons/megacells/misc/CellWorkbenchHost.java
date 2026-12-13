package com.github.arrivedbog593.ae2legacyaddons.megacells.misc;

import net.minecraft.world.item.ItemStack;

import appeng.api.storage.cells.ICellWorkbenchItem;

public interface CellWorkbenchHost {
    ICellWorkbenchItem getCell();

    ItemStack mega$getContainedStack();

    void saveChanges();
}
