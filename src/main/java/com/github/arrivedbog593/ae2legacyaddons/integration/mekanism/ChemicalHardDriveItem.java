package com.github.arrivedbog593.ae2legacyaddons.integration.mekanism;

import appeng.api.stacks.AEKey;
import appeng.items.storage.StorageTier;
import com.github.arrivedbog593.ae2legacyaddons.item.cell.HardDriveItem;

/** A chemical Hard Drive: like the chemical cells, it refuses radioactive chemicals. */
public class ChemicalHardDriveItem extends HardDriveItem {
    public ChemicalHardDriveItem(Properties properties, StorageTier tier) {
        super(properties, ChemicalKeyType.TYPE, tier);
    }

    @Override
    public boolean isBlackListed(AEKey what) {
        return ChemicalStorageCellItem.isRefused(what);
    }
}
