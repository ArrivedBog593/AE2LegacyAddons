package com.github.arrivedbog593.ae2legacyaddons.integration.botania;

import appeng.items.storage.BasicStorageCell;
import appeng.items.storage.StorageTier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

/**
 * A mana storage cell: the 1k-256k ME cells (Applied Botanics') and MEGA's 1M-256M ones. Mana is one kind, so the
 * cell holds one type, at 500 mana per byte (a 1k cell holds about half a Mana Pool). An AE2 cell, unlike Applied
 * Botanics' own: the Cell Workbench and AE2's cell cards work on it.
 */
public class ManaStorageCellItem extends BasicStorageCell {
    /**
     * The bytes the one type takes: 1, not AE2's 1/128 of the cell, so the bytes used are the mana's alone and all
     * of the cell holds mana, as soul and experience cells do. Portable mana cells use it too.
     */
    public static final int BYTES_PER_TYPE = 1;

    public ManaStorageCellItem(Properties properties, StorageTier tier) {
        super(properties.stacksTo(1), tier.idleDrain(), tier.bytes() / 1024, BYTES_PER_TYPE, 1, ManaKeyType.TYPE);
    }

    // Only the bytes: mana has no types to count (see ManaCellTooltips).
    @Override
    public void addCellInformationToTooltip(ItemStack stack, Consumer<Component> lines) {
        ManaCellTooltips.addBytesUsed(stack, lines);
    }
}
