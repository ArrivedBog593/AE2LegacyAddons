package com.github.arrivedbog593.ae2legacyaddons.client;

import appeng.client.InitScreens;
import com.github.arrivedbog593.ae2legacyaddons.client.render.MultiInscriberRenderer;
import com.github.arrivedbog593.ae2legacyaddons.client.screen.CrystalGrowthChamberScreen;
import com.github.arrivedbog593.ae2legacyaddons.client.screen.MultiInscriberScreen;
import com.github.arrivedbog593.ae2legacyaddons.definition.AE2ThingsBlockEntities;
import com.github.arrivedbog593.ae2legacyaddons.definition.AE2ThingsBlocks;
import com.github.arrivedbog593.ae2legacyaddons.definition.AE2ThingsMenus;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/** Client side of {@link AE2ThingsBlocks}: the machines' screens and the inscribers' insides. */
public final class AE2ThingsClient {
    private AE2ThingsClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(AE2ThingsClient::initScreens);
        modEventBus.addListener(AE2ThingsClient::initBlockEntityRenderers);
    }

    private static void initScreens(RegisterMenuScreensEvent event) {
        InitScreens.register(
                event,
                AE2ThingsMenus.ADVANCED_INSCRIBER.get(),
                MultiInscriberScreen::new,
                "/screens/ae2legacyaddons/advanced_inscriber.json");
        InitScreens.register(
                event,
                AE2ThingsMenus.MEGA_ADVANCED_INSCRIBER.get(),
                MultiInscriberScreen::new,
                "/screens/ae2legacyaddons/mega_advanced_inscriber.json");
        InitScreens.register(
                event,
                AE2ThingsMenus.CRYSTAL_GROWTH_CHAMBER.get(),
                CrystalGrowthChamberScreen::new,
                "/screens/ae2legacyaddons/crystal_growth_chamber.json");
        InitScreens.register(
                event,
                AE2ThingsMenus.MEGA_CRYSTAL_GROWTH_CHAMBER.get(),
                CrystalGrowthChamberScreen::new,
                "/screens/ae2legacyaddons/mega_crystal_growth_chamber.json");
    }

    private static void initBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(AE2ThingsBlockEntities.ADVANCED_INSCRIBER.get(), MultiInscriberRenderer::new);
        event.registerBlockEntityRenderer(
                AE2ThingsBlockEntities.MEGA_ADVANCED_INSCRIBER.get(), MultiInscriberRenderer::new);
    }
}
