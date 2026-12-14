package com.github.arrivedbog593.ae2legacyaddons.integration.mekanism;

import appeng.api.stacks.AEKey;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;

/**
 * Entry points for the mixins into AE2, which load whether Mekanism is installed or not. Refers to no Mekanism class:
 * it only reaches {@link MekanismIntegration} once a supported Mekanism is known to be loaded.
 */
public final class ChemicalHooks {
    private ChemicalHooks() {}

    /** Whether the key is a radioactive chemical, which AE2 must never void: Mekanism makes it pollute instead. */
    public static boolean isRadioactive(AEKey key) {
        return Addons.MEKANISM.isLoaded() && MekanismIntegration.isRadioactive(key);
    }
}
