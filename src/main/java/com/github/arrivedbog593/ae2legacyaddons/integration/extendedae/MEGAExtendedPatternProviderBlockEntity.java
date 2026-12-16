package com.github.arrivedbog593.ae2legacyaddons.integration.extendedae;

import appeng.api.stacks.AEItemKey;
import appeng.helpers.patternprovider.PatternProviderLogic;
import appeng.menu.ISubMenu;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuHostLocator;
import com.github.arrivedbog593.ae2legacyaddons.block.entity.MEGAPatternProviderBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The MEGA Extended Pattern Provider block: MEGA's with {@link ExtendedAEIntegration#PATTERN_SLOTS} patterns. */
public class MEGAExtendedPatternProviderBlockEntity extends MEGAPatternProviderBlockEntity {
    public MEGAExtendedPatternProviderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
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
    public AEItemKey getTerminalIcon() {
        return AEItemKey.of(getItemFromBlockEntity());
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(getItemFromBlockEntity());
    }
}
