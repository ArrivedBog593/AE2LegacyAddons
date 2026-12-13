package com.github.arrivedbog593.ae2legacyaddons.integration.ae2wt;

import com.github.arrivedbog593.ae2legacyaddons.definition.MEGAItems;
import com.github.arrivedbog593.ae2legacyaddons.integration.IntegrationHelper;
import de.mari_023.ae2wtlib.api.registration.UpgradeHelper;

public class AE2WTIntegration implements IntegrationHelper {
    @Override
    public void initUpgrades() {
        UpgradeHelper.addUpgradeToAllTerminals(MEGAItems.GREATER_ENERGY_CARD, 0);
    }
}
