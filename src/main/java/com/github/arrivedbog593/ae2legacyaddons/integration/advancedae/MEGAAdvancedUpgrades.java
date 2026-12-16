package com.github.arrivedbog593.ae2legacyaddons.integration.advancedae;

import com.github.arrivedbog593.ae2legacyaddons.item.MachineUpgrade;

import java.util.Map;

import static com.github.arrivedbog593.ae2legacyaddons.item.MachineUpgrade.ours;
import static com.github.arrivedbog593.ae2legacyaddons.item.MachineUpgrade.upgrades;

/**
 * What AdvancedAE's own upgrade items do to our providers, through mixins into them (AdvancedAE's items only take
 * AE2's and ExtendedAE's providers, by exact class): no MEGA copies of them, which cost the same.
 */
public final class MEGAAdvancedUpgrades {
    /** AdvancedAE's Advanced Pattern Provider Upgrade: MEGA's providers to MEGA Advanced ones. */
    public static final MachineUpgrade ADVANCED = new MachineUpgrade(
            upgrades(
                    ours("mega_pattern_provider"), ours("mega_advanced_pattern_provider"),
                    ours("mega_extended_pattern_provider"), ours("mega_extended_advanced_pattern_provider")),
            Map.of(
                    ours("cable_mega_pattern_provider"), ours("cable_mega_advanced_pattern_provider"),
                    ours("cable_mega_extended_pattern_provider"), ours("cable_mega_extended_advanced_pattern_provider")));

    /** AdvancedAE's capacity upgrade: the MEGA Advanced provider to the MEGA Extended Advanced one. */
    public static final MachineUpgrade CAPACITY = new MachineUpgrade(
            upgrades(ours("mega_advanced_pattern_provider"), ours("mega_extended_advanced_pattern_provider")),
            Map.of(ours("cable_mega_advanced_pattern_provider"), ours("cable_mega_extended_advanced_pattern_provider")));

    private MEGAAdvancedUpgrades() {}
}
