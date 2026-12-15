package com.github.arrivedbog593.ae2legacyaddons.client;

import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

// Never loaded on a dedicated server: client-only code is safe here.
@Mod(value = AE2LegacyAddons.MOD_ID, dist = Dist.CLIENT)
public final class AE2LegacyAddonsClient {
    public AE2LegacyAddonsClient(IEventBus modEventBus) {
        MEGACellsClient.init(modEventBus);
        HardDrivesClient.init(modEventBus);
        AppMekClient.init(modEventBus);
        AppSoulClient.init(modEventBus);
    }
}
