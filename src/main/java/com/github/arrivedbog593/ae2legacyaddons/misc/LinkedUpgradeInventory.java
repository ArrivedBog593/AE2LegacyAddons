package com.github.arrivedbog593.ae2legacyaddons.misc;

import appeng.api.upgrades.IUpgradeInventory;

/**
 * What our mixins add to AE2's upgrade inventories, so that Applied Flux's slot in a pattern provider and ours work as
 * one (see {@link PatternProviderUpgrades}): Applied Flux asks only its own inventory whether the induction card is
 * installed, and is told only of its own changes.
 */
public interface LinkedUpgradeInventory {
    /** Counts the partner's cards as installed here too. Only one way: the partner must not count these back. */
    void ae2legacyaddons$setPartner(IUpgradeInventory partner);

    /** Tells whoever listens to this inventory's changes (the machine) that its cards changed. */
    default void ae2legacyaddons$notifyChanged() {}
}
