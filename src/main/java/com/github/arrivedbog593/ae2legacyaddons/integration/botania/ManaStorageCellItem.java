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
    public ManaStorageCellItem(Properties properties, StorageTier tier) {
        super(properties.stacksTo(1), tier.idleDrain(), tier.bytes() / 1024, tier.bytes() / 128, 1, ManaKeyType.TYPE);
    }

    // Only the bytes: mana has no types to count (see ManaCellTooltips).
    @Override
    public void addCellInformationToTooltip(ItemStack stack, Consumer<Component> lines) {
        ManaCellTooltips.addBytesUsed(stack, lines);
    }
}
