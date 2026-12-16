package com.github.arrivedbog593.ae2legacyaddons.misc;

import appeng.api.inventories.InternalInventory;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.upgrades.MachineUpgradesChanged;
import appeng.api.upgrades.UpgradeInventories;
import appeng.api.upgrades.Upgrades;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.filter.IAEItemFilter;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppSoulItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/**
 * The upgrade slots we give pattern providers, parts and blocks alike (see {@link PatternProviderUpgradesHost}): one per
 * Soul Card registered for the provider's item, none without the soul mods (the card is then a placeholder no machine
 * takes).
 * <p>
 * Applied Flux mixes a one-slot upgrade inventory of its own into every pattern provider's logic, for its induction
 * card. The two work as one ({@link LinkedUpgradeInventory}): Applied Flux's counts our cards too, so its induction
 * card works in either slot, and a card put into ours tells Applied Flux as one put into its own does. Each slot takes
 * either card, but not one the other already holds.
 */
public final class PatternProviderUpgrades {
    /** Where they are saved, beside the provider's own data. */
    public static final String TAG = "ae2legacyaddons_upgrades";

    private PatternProviderUpgrades() {}

    // logic: the provider's logic (AE2's or AdvancedAE's), where Applied Flux may have put its own upgrade inventory.
    public static IUpgradeInventory create(ItemLike provider, Object logic, MachineUpgradesChanged changed) {
        var slots = Upgrades.getMaxInstallable(AppSoulItems.SOUL_CARD, provider);
        if (slots <= 0) {
            return UpgradeInventories.empty();
        }

        // Applied Flux's, reached through AE2's own interface (no class of its own needed).
        var theirs = logic instanceof IUpgradeableObject upgradeable ? upgradeable.getUpgrades() : null;
        var ours = UpgradeInventories.forMachine(provider, slots, () -> {
            changed.onUpgradesChanged();
            if (theirs instanceof LinkedUpgradeInventory linked) {
                linked.ae2legacyaddons$notifyChanged();
            }
        });
        if (theirs instanceof LinkedUpgradeInventory linked) {
            linked.ae2legacyaddons$setPartner(ours);
            // Theirs now counts both: a card is installed once, in either slot.
            filter(ours, theirs);
            filter(theirs, theirs);
        } else {
            filter(ours, ours);
        }
        return ours;
    }

    // AE2's own rule, at most as many of a card as the machine takes, counted in both slots.
    private static void filter(IUpgradeInventory upgrades, IUpgradeInventory counter) {
        if (upgrades instanceof AppEngInternalInventory inventory) {
            inventory.setFilter(new IAEItemFilter() {
                @Override
                public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
                    return counter.getInstalledUpgrades(stack.getItem()) < upgrades.getMaxInstalled(stack.getItem());
                }
            });
        }
    }
}
