package com.github.arrivedbog593.ae2legacyaddons.misc;

import appeng.api.storage.cells.ICellWorkbenchItem;
import net.minecraft.world.item.ItemStack;

public interface CellWorkbenchHost {
    ICellWorkbenchItem getCell();

    ItemStack mega$getContainedStack();

    void saveChanges();
}
