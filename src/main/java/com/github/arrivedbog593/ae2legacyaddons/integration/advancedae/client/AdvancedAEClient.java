package com.github.arrivedbog593.ae2legacyaddons.integration.advancedae.client;

import appeng.client.InitScreens;
import com.github.arrivedbog593.ae2legacyaddons.integration.advancedae.AdvancedAEMenus;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/** Client side of the MEGA Advanced pattern providers. Only with AdvancedAE loaded ({@code Addons.ADVANCEDAE}). */
public final class AdvancedAEClient {
    private AdvancedAEClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(AdvancedAEClient::initScreens);
    }

    private static void initScreens(RegisterMenuScreensEvent event) {
        InitScreens.register(
                event,
                AdvancedAEMenus.MEGA_ADVANCED_PATTERN_PROVIDER.get(),
                MEGAAdvancedPatternProviderScreen::new,
                "/screens/ae2legacyaddons/mega_advanced_pattern_provider.json");
        InitScreens.register(
                event,
                AdvancedAEMenus.MEGA_EXTENDED_ADVANCED_PATTERN_PROVIDER.get(),
                MEGAAdvancedPatternProviderScreen::new,
                "/screens/ae2legacyaddons/mega_extended_advanced_pattern_provider.json");
    }
}
