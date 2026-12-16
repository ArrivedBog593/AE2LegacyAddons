package com.github.arrivedbog593.ae2legacyaddons.integration.extendedae;

import appeng.menu.ISubMenu;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuHostLocator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The MEGA Oversize Interface block: the MEGA Extended Interface's slots, each holding as much as ExtendedAE's Oversize
 * Interface's (see {@link ExtendedAEIntegration#makeOversize}).
 */
public class MEGAOversizeInterfaceBlockEntity extends MEGAExtendedInterfaceBlockEntity {
    public MEGAOversizeInterfaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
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
