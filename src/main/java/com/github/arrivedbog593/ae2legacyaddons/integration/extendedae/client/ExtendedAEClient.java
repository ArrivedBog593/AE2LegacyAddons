package com.github.arrivedbog593.ae2legacyaddons.integration.extendedae.client;

import appeng.client.InitScreens;
import com.github.arrivedbog593.ae2legacyaddons.client.render.MEGAMolecularAssemblerRenderer;
import com.github.arrivedbog593.ae2legacyaddons.client.render.MultiInscriberRenderer;
import com.github.arrivedbog593.ae2legacyaddons.client.screen.MEGAMolecularAssemblerScreen;
import com.github.arrivedbog593.ae2legacyaddons.client.screen.MultiInscriberScreen;
import com.github.arrivedbog593.ae2legacyaddons.integration.extendedae.ExtendedAEBlockEntities;
import com.github.arrivedbog593.ae2legacyaddons.integration.extendedae.ExtendedAEMenus;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

import java.util.List;

/** Client side of the MEGA Extended blocks. Only with ExtendedAE loaded ({@code Addons.EXTENDEDAE.isLoaded()}). */
public final class ExtendedAEClient {
    private ExtendedAEClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ExtendedAEClient::initScreens);
        modEventBus.addListener(ExtendedAEClient::initBlockEntityRenderers);
    }

    private static void initScreens(RegisterMenuScreensEvent event) {
        InitScreens.register(
                event,
                ExtendedAEMenus.MEGA_EXTENDED_INTERFACE.get(),
                MEGAExtendedInterfaceScreen::new,
                "/screens/ae2legacyaddons/mega_extended_interface.json");
        InitScreens.register(
                event,
                ExtendedAEMenus.MEGA_OVERSIZE_INTERFACE.get(),
                MEGAExtendedInterfaceScreen::new,
                "/screens/ae2legacyaddons/mega_oversize_interface.json");
        InitScreens.register(
                event,
                ExtendedAEMenus.MEGA_EXTENDED_PATTERN_PROVIDER.get(),
                MEGAExtendedPatternProviderScreen::new,
                "/screens/ae2legacyaddons/mega_extended_pattern_provider.json");
        InitScreens.register(
                event,
                ExtendedAEMenus.MEGA_EXTENDED_MOLECULAR_ASSEMBLER.get(),
                MEGAMolecularAssemblerScreen::new,
                "/screens/ae2legacyaddons/mega_extended_molecular_assembler.json");
        InitScreens.register(
                event,
                ExtendedAEMenus.EXTENDED_INSCRIBER.get(),
                MultiInscriberScreen::new,
                "/screens/ae2legacyaddons/extended_inscriber.json");
        InitScreens.register(
                event,
                ExtendedAEMenus.MEGA_EXTENDED_INSCRIBER.get(),
                MultiInscriberScreen::new,
                "/screens/ae2legacyaddons/mega_extended_inscriber.json");
        InitScreens.register(
                event,
                ExtendedAEMenus.MEGA_ADVANCED_EXTENDED_INSCRIBER.get(),
                MultiInscriberScreen::new,
                "/screens/ae2legacyaddons/mega_advanced_extended_inscriber.json");
    }

    private static void initBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
                ExtendedAEBlockEntities.MEGA_EXTENDED_MOLECULAR_ASSEMBLER.get(), MEGAMolecularAssemblerRenderer::new);
        for (var inscriber : List.of(
                ExtendedAEBlockEntities.EXTENDED_INSCRIBER.get(),
                ExtendedAEBlockEntities.MEGA_EXTENDED_INSCRIBER.get(),
                ExtendedAEBlockEntities.MEGA_ADVANCED_EXTENDED_INSCRIBER.get())) {
            event.registerBlockEntityRenderer(inscriber, MultiInscriberRenderer::new);
        }
    }
}
