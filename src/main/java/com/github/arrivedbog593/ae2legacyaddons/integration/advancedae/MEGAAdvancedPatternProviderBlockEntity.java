package com.github.arrivedbog593.ae2legacyaddons.integration.advancedae;

import appeng.api.stacks.AEItemKey;
import appeng.menu.ISubMenu;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuHostLocator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.pedroksl.advanced_ae.common.entities.AdvPatternProviderEntity;
import net.pedroksl.advanced_ae.gui.advpatternprovider.AdvPatternProviderMenu;

import java.util.function.Supplier;

/**
 * A MEGA Advanced pattern provider block: AdvancedAE's, with more patterns and a menu of its own. AdvancedAE opens its
 * menus by the number of patterns (36 or not), which ours do not follow. Its Soul Card slot comes from AdvancedAE's
 * block entity (see {@link com.github.arrivedbog593.ae2legacyaddons.mixin.AdvPatternProviderEntityMixin}).
 */
public class MEGAAdvancedPatternProviderBlockEntity extends AdvPatternProviderEntity {
    private final Supplier<MenuType<AdvPatternProviderMenu>> menu;

    public MEGAAdvancedPatternProviderBlockEntity(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            int patternSlots,
            Supplier<MenuType<AdvPatternProviderMenu>> menu) {
        super(type, pos, state, patternSlots);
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

    // Also read by Applied Flux while the logic is built, before this class's fields are set: from the type alone.
    @Override
    public AEItemKey getTerminalIcon() {
        return AEItemKey.of(getItemFromBlockEntity());
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(getItemFromBlockEntity());
    }
}
