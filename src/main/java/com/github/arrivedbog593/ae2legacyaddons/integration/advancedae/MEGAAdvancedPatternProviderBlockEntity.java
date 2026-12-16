package com.github.arrivedbog593.ae2legacyaddons.integration.advancedae;

import appeng.api.stacks.AEItemKey;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.menu.ISubMenu;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuHostLocator;
import com.github.arrivedbog593.ae2legacyaddons.misc.PatternProviderUpgrades;
import com.github.arrivedbog593.ae2legacyaddons.misc.PatternProviderUpgradesHost;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.pedroksl.advanced_ae.common.entities.AdvPatternProviderEntity;
import net.pedroksl.advanced_ae.gui.advpatternprovider.AdvPatternProviderMenu;

import java.util.List;
import java.util.function.Supplier;

/**
 * A MEGA Advanced pattern provider block: AdvancedAE's, with more patterns and a menu of its own. AdvancedAE opens its
 * menus by the number of patterns (36 or not), which ours do not follow. Gets our Soul Card slot
 * ({@link PatternProviderUpgradesHost}) itself, as AdvancedAE's provider is not AE2's.
 */
public class MEGAAdvancedPatternProviderBlockEntity extends AdvPatternProviderEntity
        implements PatternProviderUpgradesHost {
    private final Supplier<MenuType<AdvPatternProviderMenu>> menu;
    private final IUpgradeInventory upgrades;

    public MEGAAdvancedPatternProviderBlockEntity(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            int patternSlots,
            Supplier<MenuType<AdvPatternProviderMenu>> menu) {
        super(type, pos, state, patternSlots);
        this.menu = menu;
        upgrades = PatternProviderUpgrades.create(state.getBlock(), logic, this::saveChanges);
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

    @Override
    public IUpgradeInventory ae2legacyaddons$getProviderUpgrades() {
        return upgrades;
    }

    @Override
    public void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        upgrades.writeToNBT(output, PatternProviderUpgrades.TAG);
    }

    @Override
    public void loadTag(ValueInput input) {
        super.loadTag(input);
        upgrades.readFromNBT(input, PatternProviderUpgrades.TAG);
    }

    @Override
    public void addAdditionalDrops(Level level, BlockPos pos, List<ItemStack> drops) {
        super.addAdditionalDrops(level, pos, drops);
        for (var stack : upgrades) {
            if (!stack.isEmpty()) {
                drops.add(stack);
            }
        }
    }

    @Override
    public void clearContent() {
        super.clearContent();
        upgrades.clear();
    }
}
