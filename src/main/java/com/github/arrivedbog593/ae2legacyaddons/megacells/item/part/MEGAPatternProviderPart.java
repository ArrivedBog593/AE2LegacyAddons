package com.github.arrivedbog593.ae2legacyaddons.megacells.item.part;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import appeng.api.parts.IPartItem;
import appeng.helpers.patternprovider.PatternProviderLogic;
import appeng.menu.ISubMenu;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuHostLocator;
import appeng.parts.crafting.PatternProviderPart;

import com.github.arrivedbog593.ae2legacyaddons.megacells.block.MEGAPatternProviderBlock;
import com.github.arrivedbog593.ae2legacyaddons.megacells.definition.MEGAItems;
import com.github.arrivedbog593.ae2legacyaddons.megacells.definition.MEGAMenus;

public class MEGAPatternProviderPart extends PatternProviderPart {
    public MEGAPatternProviderPart(IPartItem<?> partItem) {
        super(partItem);
    }

    @Override
    public PatternProviderLogic createLogic() {
        return MEGAPatternProviderBlock.createLogic(getMainNode(), this);
    }

    @Override
    public void openMenu(Player player, MenuHostLocator locator) {
        MenuOpener.open(MEGAMenus.MEGA_PATTERN_PROVIDER.get(), player, locator);
    }

    @Override
    public void returnToMainMenu(Player player, ISubMenu subMenu) {
        MenuOpener.returnTo(MEGAMenus.MEGA_PATTERN_PROVIDER.get(), player, subMenu.getLocator());
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return MEGAItems.MEGA_PATTERN_PROVIDER.stack();
    }
}
