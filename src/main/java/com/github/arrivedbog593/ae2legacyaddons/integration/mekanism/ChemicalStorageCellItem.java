package com.github.arrivedbog593.ae2legacyaddons.integration.mekanism;

import appeng.api.stacks.AEKey;
import appeng.items.storage.BasicStorageCell;
import appeng.items.storage.StorageTier;
import mekanism.api.chemical.attribute.ChemicalAttributeValidator;
import net.minecraft.world.item.ItemStack;

/**
 * A chemical storage cell: the 1k-256k ME cells (Applied Mekanistics') and MEGA's 1M-256M ones. Like those, it holds
 * 5 types and refuses radioactive chemicals, which need MEGA's radioactive cell.
 */
public class ChemicalStorageCellItem extends BasicStorageCell {
    public ChemicalStorageCellItem(Properties properties, StorageTier tier) {
        super(properties.stacksTo(1), tier.idleDrain(), tier.bytes() / 1024, tier.bytes() / 128, 5,
                ChemicalKeyType.TYPE);
    }

    @Override
    public boolean isBlackListed(ItemStack cellItem, AEKey requestedAddition) {
        return isRefused(requestedAddition);
    }

    /** Whether ordinary cells refuse a key: anything but a chemical, and radioactive chemicals. */
    public static boolean isRefused(AEKey key) {
        return !(key instanceof ChemicalKey chemical)
                || !ChemicalAttributeValidator.DEFAULT.process(chemical.getChemicalHolder());
    }
}
