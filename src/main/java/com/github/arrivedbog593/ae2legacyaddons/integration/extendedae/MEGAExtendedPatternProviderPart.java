package com.github.arrivedbog593.ae2legacyaddons.integration.extendedae;

import appeng.api.parts.IPartItem;
import appeng.helpers.patternprovider.PatternProviderLogic;
import appeng.menu.ISubMenu;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuHostLocator;
import appeng.parts.crafting.PatternProviderPart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The MEGA Extended Pattern Provider part: AE2's with {@link ExtendedAEIntegration#PATTERN_SLOTS} patterns. Being
 * AE2's part, it gets our Soul Card slot from {@code PatternProviderPartMixin}.
 */
public class MEGAExtendedPatternProviderPart extends PatternProviderPart {
    public MEGAExtendedPatternProviderPart(IPartItem<?> partItem) {
        super(partItem);
    }

    @Override
    public PatternProviderLogic createLogic() {
        return new PatternProviderLogic(getMainNode(), this, ExtendedAEIntegration.PATTERN_SLOTS);
    }

    @Override
    public void openMenu(Player player, MenuHostLocator locator) {
        MenuOpener.open(ExtendedAEMenus.MEGA_EXTENDED_PATTERN_PROVIDER.get(), player, locator);
    }

    @Override
    public void returnToMainMenu(Player player, ISubMenu subMenu) {
        MenuOpener.returnTo(ExtendedAEMenus.MEGA_EXTENDED_PATTERN_PROVIDER.get(), player, subMenu.getLocator());
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(getPartItem());
    }
}
