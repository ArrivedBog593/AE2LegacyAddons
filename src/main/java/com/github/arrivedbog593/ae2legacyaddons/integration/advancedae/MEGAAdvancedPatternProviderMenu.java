package com.github.arrivedbog593.ae2legacyaddons.integration.advancedae;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.pedroksl.advanced_ae.common.logic.AdvPatternProviderLogicHost;
import net.pedroksl.advanced_ae.gui.advpatternprovider.AdvPatternProviderMenu;

/**
 * The MEGA Advanced pattern providers' menu: AdvancedAE's, under a type of our own (for the screen's layout). Its
 * Soul Card slot comes from AdvancedAE's menu (see
 * {@link com.github.arrivedbog593.ae2legacyaddons.mixin.AdvPatternProviderMenuMixin}).
 */
public class MEGAAdvancedPatternProviderMenu extends AdvPatternProviderMenu {
    public MEGAAdvancedPatternProviderMenu(
            MenuType<? extends AdvPatternProviderMenu> menuType,
            int id,
            Inventory playerInventory,
            AdvPatternProviderLogicHost host) {
        super(menuType, id, playerInventory, host);
    }
}
