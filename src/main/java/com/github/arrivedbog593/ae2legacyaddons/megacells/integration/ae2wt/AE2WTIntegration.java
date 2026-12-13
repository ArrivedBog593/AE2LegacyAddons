package com.github.arrivedbog593.ae2legacyaddons.megacells.integration.ae2wt;

import de.mari_023.ae2wtlib.api.registration.UpgradeHelper;

import com.github.arrivedbog593.ae2legacyaddons.megacells.definition.MEGAItems;
import com.github.arrivedbog593.ae2legacyaddons.megacells.integration.IntegrationHelper;

public class AE2WTIntegration implements IntegrationHelper {
    @Override
    public void initUpgrades() {
        UpgradeHelper.addUpgradeToAllTerminals(MEGAItems.GREATER_ENERGY_CARD, 0);
    }
}
