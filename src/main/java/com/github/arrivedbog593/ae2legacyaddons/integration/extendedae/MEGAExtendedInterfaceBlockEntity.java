package com.github.arrivedbog593.ae2legacyaddons.integration.extendedae;

import appeng.helpers.InterfaceLogic;
import appeng.menu.ISubMenu;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuHostLocator;
import com.github.arrivedbog593.ae2legacyaddons.block.entity.MEGAInterfaceBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The MEGA Extended Interface block: MEGA's with {@link ExtendedAEIntegration#INTERFACE_SLOTS} slots. */
public class MEGAExtendedInterfaceBlockEntity extends MEGAInterfaceBlockEntity {
    public MEGAExtendedInterfaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected InterfaceLogic createLogic() {
        return new InterfaceLogic(
                getMainNode(), this, getItemFromBlockEntity().asItem(), ExtendedAEIntegration.INTERFACE_SLOTS);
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
        return new ItemStack(getItemFromBlockEntity());
    }
}
