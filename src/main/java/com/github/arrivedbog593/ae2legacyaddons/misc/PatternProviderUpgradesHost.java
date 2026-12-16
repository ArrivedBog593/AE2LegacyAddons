package com.github.arrivedbog593.ae2legacyaddons.misc;

import appeng.api.upgrades.IUpgradeInventory;
import net.minecraft.core.Direction;

import java.util.EnumSet;

/**
 * A pattern provider with the upgrade slots we give it (see {@link PatternProviderUpgrades}): AE2's part and block,
 * through our mixins, and our MEGA Advanced providers on AdvancedAE's logic. AE2's provider has none: it gets one for
 * each card registered for its item, so with none registered it stays as it was.
 */
public interface PatternProviderUpgradesHost {
    IUpgradeInventory ae2legacyaddons$getProviderUpgrades();

    /** The sides the provider pushes to (AE2's and AdvancedAE's providers already have this method). */
    EnumSet<Direction> getTargets();
}
