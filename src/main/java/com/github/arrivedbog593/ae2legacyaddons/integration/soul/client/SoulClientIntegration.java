package com.github.arrivedbog593.ae2legacyaddons.integration.soul.client;

import appeng.client.InitScreens;
import com.github.arrivedbog593.ae2legacyaddons.integration.soul.SoulMenus;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Client side of the soul integration that refers to its classes: only set up with the soul mods loaded. */
public final class SoulClientIntegration {
    private SoulClientIntegration() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(SoulClientIntegration::initScreens);
        NeoForge.EVENT_BUS.register(new BroadcastHighlightRenderer());
    }

    private static void initScreens(RegisterMenuScreensEvent event) {
        InitScreens.register(
                event,
                SoulMenus.SOUL_COLLECTOR.get(),
                SoulCollectorScreen::new,
                "/screens/ae2legacyaddons/soul_collector.json");
        InitScreens.register(
                event,
                SoulMenus.SOUL_BROADCAST.get(),
                SoulBroadcastScreen::new,
                "/screens/ae2legacyaddons/soul_broadcast.json");
    }
}
