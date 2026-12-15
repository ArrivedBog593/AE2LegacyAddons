package com.github.arrivedbog593.ae2legacyaddons.misc;

import appeng.api.upgrades.IUpgradeInventory;

/**
 * A pattern provider part with the upgrade slots we give it (see the PatternProviderPart mixin). AE2's provider has
 * none: it gets one for each card registered for its part item, so with none registered it stays as it was.
 */
public interface PatternProviderUpgradesHost {
    IUpgradeInventory ae2legacyaddons$getProviderUpgrades();
}
