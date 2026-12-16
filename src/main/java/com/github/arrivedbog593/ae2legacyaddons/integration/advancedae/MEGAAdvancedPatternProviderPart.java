package com.github.arrivedbog593.ae2legacyaddons.integration.advancedae;

import appeng.api.parts.IPartItem;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.menu.ISubMenu;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuHostLocator;
import com.github.arrivedbog593.ae2legacyaddons.misc.PatternProviderUpgrades;
import com.github.arrivedbog593.ae2legacyaddons.misc.PatternProviderUpgradesHost;
import com.github.arrivedbog593.ae2legacyaddons.misc.UpgradedPart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.pedroksl.advanced_ae.common.parts.AdvPatternProviderPart;
import net.pedroksl.advanced_ae.gui.advpatternprovider.AdvPatternProviderMenu;

import java.util.List;
import java.util.function.Supplier;

/**
 * A MEGA Advanced pattern provider part: AdvancedAE's, with more patterns and a menu of its own (see
 * {@link MEGAAdvancedPatternProviderBlockEntity}), and our Soul Card slot.
 */
public class MEGAAdvancedPatternProviderPart extends AdvPatternProviderPart
        implements PatternProviderUpgradesHost, UpgradedPart {
    private final Supplier<MenuType<AdvPatternProviderMenu>> menu;
    private final IUpgradeInventory upgrades;

    public MEGAAdvancedPatternProviderPart(
            IPartItem<?> partItem, int patternSlots, Supplier<MenuType<AdvPatternProviderMenu>> menu) {
        super(partItem, patternSlots);
        this.menu = menu;
        upgrades = PatternProviderUpgrades.create(partItem, logic, () -> {
            if (getHost() != null) {
                getHost().markForSave();
            }
        });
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

    @Override
    public IUpgradeInventory ae2legacyaddons$getProviderUpgrades() {
        return upgrades;
    }

    // As AdvancedAE's part does once in the world.
    @Override
    public void ae2legacyaddons$afterUpgrade() {
        logic.updatePatterns();
    }

    @Override
    public void readFromNBT(ValueInput input) {
        super.readFromNBT(input);
        upgrades.readFromNBT(input, PatternProviderUpgrades.TAG);
    }

    @Override
    public void writeToNBT(ValueOutput output) {
        super.writeToNBT(output);
        upgrades.writeToNBT(output, PatternProviderUpgrades.TAG);
    }

    @Override
    public void addAdditionalDrops(List<ItemStack> drops, boolean wrenched) {
        super.addAdditionalDrops(drops, wrenched);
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
