package com.github.arrivedbog593.ae2legacyaddons.integration.advancedae;

import appeng.api.parts.IPartItem;
import appeng.menu.ISubMenu;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuHostLocator;
import com.github.arrivedbog593.ae2legacyaddons.misc.PatternProviderUpgradesHost;
import com.github.arrivedbog593.ae2legacyaddons.misc.UpgradedPart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.pedroksl.advanced_ae.common.parts.AdvPatternProviderPart;
import net.pedroksl.advanced_ae.gui.advpatternprovider.AdvPatternProviderMenu;

import java.util.function.Supplier;

/**
 * A MEGA Advanced pattern provider part: AdvancedAE's, with more patterns and a menu of its own (see
 * {@link MEGAAdvancedPatternProviderBlockEntity}). Its Soul Card slot comes from AdvancedAE's part (see
 * {@link com.github.arrivedbog593.ae2legacyaddons.mixin.AdvPatternProviderPartMixin}).
 */
public class MEGAAdvancedPatternProviderPart extends AdvPatternProviderPart implements UpgradedPart {
    private final Supplier<MenuType<AdvPatternProviderMenu>> menu;

    public MEGAAdvancedPatternProviderPart(
            IPartItem<?> partItem, int patternSlots, Supplier<MenuType<AdvPatternProviderMenu>> menu) {
        super(partItem, patternSlots);
        this.menu = menu;
    }

    @Override
    public void openMenu(Player player, MenuHostLocator locator) {
        MenuOpener.open(menu.get(), player, locator);
    }

    @Override
    public void returnToMainMenu(Player player, ISubMenu subMenu) {
        MenuOpener.returnTo(menu.get(), player, subMenu.getLocator());
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(getPartItem());
    }

    // As AdvancedAE's part does once in the world.
    @Override
    public void ae2legacyaddons$afterUpgrade() {
        logic.updatePatterns();
    }

    @Override
    public void clearContent() {
        super.clearContent();
        // AdvancedAE 26.1.7's part has no clearContent of its own for the mixin to empty our slot in.
        ((PatternProviderUpgradesHost) this).ae2legacyaddons$getProviderUpgrades().clear();
    }
}
