package com.github.arrivedbog593.ae2legacyaddons.integration.mekanism.client;

import appeng.client.api.AEKeyRendering;
import appeng.client.api.integrations.jei.IngredientConverters;
import com.github.arrivedbog593.ae2legacyaddons.integration.mekanism.ChemicalKey;
import com.github.arrivedbog593.ae2legacyaddons.integration.mekanism.ChemicalKeyType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/** Client side of the chemical integration: only set up with a supported Mekanism loaded. */
public final class MekanismClientIntegration {
    private MekanismClientIntegration() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(MekanismClientIntegration::clientSetup);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            AEKeyRendering.register(ChemicalKeyType.TYPE, ChemicalKey.class, new ChemicalKeyRenderer());
            if (ModList.get().isLoaded("jei")) {
                IngredientConverters.register(new ChemicalIngredientConverter());
            }
        });
    }
}
