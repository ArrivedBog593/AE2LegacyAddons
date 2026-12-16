package com.github.arrivedbog593.ae2legacyaddons.integration.extendedae;

import appeng.api.parts.IPartItem;
import appeng.helpers.InterfaceLogic;
import appeng.menu.ISubMenu;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuHostLocator;
import appeng.parts.misc.InterfacePart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** The MEGA Extended Interface part: AE2's with {@link ExtendedAEIntegration#INTERFACE_SLOTS} slots. */
public class MEGAExtendedInterfacePart extends InterfacePart {
    public MEGAExtendedInterfacePart(IPartItem<?> partItem) {
        super(partItem);
    }

    @Override
    protected InterfaceLogic createLogic() {
        return new InterfaceLogic(
                getMainNode(), this, getPartItem().asItem(), ExtendedAEIntegration.INTERFACE_SLOTS);
    }

    @Override
    public void openMenu(Player player, MenuHostLocator locator) {
        MenuOpener.open(ExtendedAEMenus.MEGA_EXTENDED_INTERFACE.get(), player, locator);
    }

    @Override
    public void returnToMainMenu(Player player, ISubMenu subMenu) {
        MenuOpener.returnTo(ExtendedAEMenus.MEGA_EXTENDED_INTERFACE.get(), player, subMenu.getLocator());
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(getPartItem());
    }
}
