package com.github.arrivedbog593.ae2legacyaddons.client;

import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import com.github.arrivedbog593.ae2legacyaddons.integration.advancedae.client.AdvancedAEClient;
import com.github.arrivedbog593.ae2legacyaddons.integration.extendedae.client.ExtendedAEClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

// Never loaded on a dedicated server: client-only code is safe here.
@Mod(value = AE2LegacyAddons.MOD_ID, dist = Dist.CLIENT)
public final class AE2LegacyAddonsClient {
    public AE2LegacyAddonsClient(IEventBus modEventBus) {
        MEGACellsClient.init(modEventBus);
        HardDrivesClient.init(modEventBus);
        AE2ThingsClient.init(modEventBus);
        AppMekClient.init(modEventBus);
        AppSoulClient.init(modEventBus);
        AppBotClient.init(modEventBus);
        if (Addons.EXTENDEDAE.isLoaded()) {
            ExtendedAEClient.init(modEventBus);
        }
        if (Addons.ADVANCEDAE.isLoaded()) {
            AdvancedAEClient.init(modEventBus);
        }
    }
}
