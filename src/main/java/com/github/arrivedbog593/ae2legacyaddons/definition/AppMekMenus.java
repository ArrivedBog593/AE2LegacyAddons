package com.github.arrivedbog593.ae2legacyaddons.definition;

import appeng.api.implementations.menuobjects.IPortableTerminal;
import appeng.menu.implementations.MenuTypeBuilder;
import appeng.menu.me.common.MEStorageMenu;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The menus of the chemical integration. Registered whether Mekanism is there or not: they refer to no Mekanism class,
 * and the menu registry stays the same for every client.
 */
public final class AppMekMenus {
    public static final DeferredRegister<MenuType<?>> DR =
            DeferredRegister.create(Registries.MENU, AE2LegacyAddons.MOD_ID);

    /**
     * The terminal of the portable chemical cells, ours (1k-256k) and MEGA's (1M-256M). Created up front, as AE2 does
     * for its own portable cells: the cells are built with it while items register, before any menu is.
     */
    public static final MenuType<MEStorageMenu> PORTABLE_CHEMICAL_CELL = MenuTypeBuilder
            .create(MEStorageMenu::new, IPortableTerminal.class)
            .buildUnregistered(AE2LegacyAddons.id("portable_chemical_cell"));

    static {
        DR.register("portable_chemical_cell", () -> PORTABLE_CHEMICAL_CELL);
    }

    private AppMekMenus() {}
}
