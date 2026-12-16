package com.github.arrivedbog593.ae2legacyaddons.integration.botania;

import appeng.core.localization.Tooltips;
import appeng.me.cells.BasicCellHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

/**
 * The tooltip line of a mana cell: the bytes used. AE2's cells also show types and partitioning, which mean nothing for
 * mana, a single kind (Applied Botanics' cells showed only the bytes too).
 */
final class ManaCellTooltips {
    private ManaCellTooltips() {}

    static void addBytesUsed(ItemStack stack, Consumer<Component> lines) {
        var inventory = BasicCellHandler.INSTANCE.getCellInventory(stack, null);
        if (inventory != null) {
            lines.accept(Tooltips.bytesUsed(inventory.getUsedBytes(), inventory.getTotalBytes()));
        }
    }
}
