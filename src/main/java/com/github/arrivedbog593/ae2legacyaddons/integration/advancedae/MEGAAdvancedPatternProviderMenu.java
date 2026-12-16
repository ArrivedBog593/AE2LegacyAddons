package com.github.arrivedbog593.ae2legacyaddons.integration.advancedae;

import com.github.arrivedbog593.ae2legacyaddons.misc.PatternProviderUpgradesHost;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.pedroksl.advanced_ae.common.logic.AdvPatternProviderLogicHost;
import net.pedroksl.advanced_ae.gui.advpatternprovider.AdvPatternProviderMenu;

/**
 * The MEGA Advanced pattern providers' menu: AdvancedAE's, under a type of our own (for the screen's layout), with our
 * Soul Card slot beside Applied Flux's.
 */
public class MEGAAdvancedPatternProviderMenu extends AdvPatternProviderMenu {
    public MEGAAdvancedPatternProviderMenu(
            MenuType<? extends AdvPatternProviderMenu> menuType,
            int id,
            Inventory playerInventory,
            AdvPatternProviderLogicHost host) {
        super(menuType, id, playerInventory, host);
        if (host instanceof PatternProviderUpgradesHost upgradesHost) {
            setupUpgrades(upgradesHost.ae2legacyaddons$getProviderUpgrades());
        }
    }
}
