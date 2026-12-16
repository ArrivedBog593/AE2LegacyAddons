package com.github.arrivedbog593.ae2legacyaddons.misc;

/**
 * A part that a {@link com.github.arrivedbog593.ae2legacyaddons.item.MachineUpgradeItem} can put in place of another:
 * after the old part's data is loaded into it, it does what it would do on being added to the world, past making its
 * grid node (already made). AE2's pattern providers need no such hook: the upgrade item knows them.
 */
public interface UpgradedPart {
    void ae2legacyaddons$afterUpgrade();
}
