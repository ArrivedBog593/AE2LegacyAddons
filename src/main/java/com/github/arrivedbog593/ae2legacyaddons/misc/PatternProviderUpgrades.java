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
 * card, and that card works only there. So the two are kept apart: ours takes only the Soul Card, and theirs anything but
 * it, so a Soul Card put in first cannot leave the induction card without a slot.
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

        var upgrades = UpgradeInventories.forMachine(provider, slots, changed);
        filter(upgrades, true);
        // Applied Flux's, reached through AE2's own interface (no class of its own needed).
        if (logic instanceof IUpgradeableObject upgradeable) {
            filter(upgradeable.getUpgrades(), false);
        }
        return upgrades;
    }

    // Keeps AE2's own rule (at most as many of a card as the machine takes), plus: only the Soul Card, or anything but.
    private static void filter(IUpgradeInventory upgrades, boolean soulCardOnly) {
        if (upgrades instanceof AppEngInternalInventory inventory) {
            inventory.setFilter(new IAEItemFilter() {
                @Override
                public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
                    return stack.is(AppSoulItems.SOUL_CARD.asItem()) == soulCardOnly
                            && upgrades.getInstalledUpgrades(stack.getItem())
                                    < upgrades.getMaxInstalled(stack.getItem());
                }
            });
        }
    }
}
