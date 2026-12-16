package com.github.arrivedbog593.ae2legacyaddons.integration.extendedae;

import appeng.api.parts.IPartItem;
import appeng.menu.ISubMenu;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuHostLocator;
import net.minecraft.world.entity.player.Player;

/**
 * The MEGA Oversize Interface part: the MEGA Extended Interface's slots, each holding as much as ExtendedAE's Oversize
 * Interface's (see {@link ExtendedAEIntegration#makeOversize}).
 */
public class MEGAOversizeInterfacePart extends MEGAExtendedInterfacePart {
    public MEGAOversizeInterfacePart(IPartItem<?> partItem) {
        super(partItem);
        ExtendedAEIntegration.makeOversize(getInterfaceLogic());
    }

    @Override
    public void openMenu(Player player, MenuHostLocator locator) {
        MenuOpener.open(ExtendedAEMenus.MEGA_OVERSIZE_INTERFACE.get(), player, locator);
    }

    @Override
    public void returnToMainMenu(Player player, ISubMenu subMenu) {
        MenuOpener.returnTo(ExtendedAEMenus.MEGA_OVERSIZE_INTERFACE.get(), player, subMenu.getLocator());
    }
}
