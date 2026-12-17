package com.github.arrivedbog593.ae2legacyaddons.integration.botania;

import appeng.items.storage.StorageTier;
import appeng.items.tools.powered.PortableCellItem;
import appeng.menu.me.common.MEStorageMenu;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;
import java.util.function.Consumer;

/**
 * A 1k-256k portable mana cell (Applied Botanics'): one type, and to Botania a mana item
 * ({@link PortableCellManaItem}).
 */
public class ManaPortableCellItem extends PortableCellItem {
    /** Applied Botanics' blue for the portable cells' bar. */
    public static final int COLOR = 0x67b9ee;

    public ManaPortableCellItem(Properties properties, StorageTier tier, MenuType<MEStorageMenu> menu) {
        super(ManaKeyType.TYPE, 1, menu, tier, properties.stacksTo(1), COLOR);
    }

    @Override
    public Identifier getRecipeId() {
        return AE2LegacyAddons.id("appbot/portable/" + Objects.requireNonNull(getRegistryName()).getPath());
    }

    @Override
    public int getBytesPerType(ItemStack cellItem) {
        return ManaStorageCellItem.BYTES_PER_TYPE;
    }

    // Only the bytes: mana has no types to count (see ManaCellTooltips).
    @Override
    public void addCellInformationToTooltip(ItemStack stack, Consumer<Component> lines) {
        ManaCellTooltips.addBytesUsed(stack, lines);
    }
}
