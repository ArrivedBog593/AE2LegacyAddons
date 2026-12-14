package com.github.arrivedbog593.ae2legacyaddons.integration.mekanism;

import appeng.api.stacks.AEKey;
import appeng.items.storage.StorageTier;
import appeng.items.tools.powered.PortableCellItem;
import appeng.menu.me.common.MEStorageMenu;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;

/** A 1k-256k portable chemical cell (Applied Mekanistics'): 18 types, no radioactive chemicals. */
public class ChemicalPortableCellItem extends PortableCellItem {
    public ChemicalPortableCellItem(Properties properties, StorageTier tier, MenuType<MEStorageMenu> menu) {
        super(ChemicalKeyType.TYPE, 18, menu, tier, properties.stacksTo(1), 0x80caff);
    }

    @Override
    public boolean isBlackListed(ItemStack cellItem, AEKey requestedAddition) {
        return ChemicalStorageCellItem.isRefused(requestedAddition);
    }

    @Override
    public Identifier getRecipeId() {
        return AE2LegacyAddons.id("appmek/portable/" + Objects.requireNonNull(getRegistryName()).getPath());
    }
}
