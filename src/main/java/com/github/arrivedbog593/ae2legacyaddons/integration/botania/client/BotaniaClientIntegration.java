package com.github.arrivedbog593.ae2legacyaddons.integration.botania.client;

import appeng.client.api.AEKeyRendering;
import com.github.arrivedbog593.ae2legacyaddons.integration.botania.AppBotBlockEntities;
import com.github.arrivedbog593.ae2legacyaddons.integration.botania.ManaKey;
import com.github.arrivedbog593.ae2legacyaddons.integration.botania.ManaKeyType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import velrondevs.botania.api.BotaniaClientCapabilities;
import velrondevs.botania.client.render.block_entity.ManaPoolBlockEntityRenderer;
import velrondevs.botania.common.block.block_entity.mana.ManaPoolBlockEntity;

/** Client side of the mana integration: only set up with Botania loaded. */
public final class BotaniaClientIntegration {
    private BotaniaClientIntegration() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(BotaniaClientIntegration::clientSetup);
        modEventBus.addListener(BotaniaClientIntegration::registerRenderers);
        modEventBus.addListener(BotaniaClientIntegration::registerWandHud);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> AEKeyRendering.register(ManaKeyType.TYPE, ManaKey.class, new ManaKeyRenderer()));
    }

    // The Fluix Mana Pool's mana is drawn as a pool's, by Botania's renderer.
    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(AppBotBlockEntities.FLUIX_MANA_POOL.get(), ManaPoolBlockEntityRenderer::new);
    }

    // Looked at with a Wand of the Forest, the Fluix Mana Pool shows a pool's HUD: its mana and its mode.
    private static void registerWandHud(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(BotaniaClientCapabilities.WAND_HUD, AppBotBlockEntities.FLUIX_MANA_POOL.get(),
                (pool, _) -> new ManaPoolBlockEntity.WandHud(pool));
    }
}
