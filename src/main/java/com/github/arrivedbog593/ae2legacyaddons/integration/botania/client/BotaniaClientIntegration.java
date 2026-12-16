package com.github.arrivedbog593.ae2legacyaddons.integration.botania.client;

import appeng.client.api.AEKeyRendering;
import com.github.arrivedbog593.ae2legacyaddons.integration.botania.ManaKey;
import com.github.arrivedbog593.ae2legacyaddons.integration.botania.ManaKeyType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/** Client side of the mana integration: only set up with Botania loaded. */
public final class BotaniaClientIntegration {
    private BotaniaClientIntegration() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(BotaniaClientIntegration::clientSetup);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> AEKeyRendering.register(ManaKeyType.TYPE, ManaKey.class, new ManaKeyRenderer()));
    }
}
