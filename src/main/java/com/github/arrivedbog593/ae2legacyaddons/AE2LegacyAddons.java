package com.github.arrivedbog593.ae2legacyaddons;

import com.github.arrivedbog593.ae2legacyaddons.definition.AE2LegacyAddonsCreativeTabs;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppMekItems;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppMekMenus;
import com.github.arrivedbog593.ae2legacyaddons.definition.HardDrives;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import com.github.arrivedbog593.ae2legacyaddons.integration.mekanism.MekanismIntegration;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(AE2LegacyAddons.MOD_ID)
public final class AE2LegacyAddons {
    public static final String MOD_ID = "ae2legacyaddons";

    public AE2LegacyAddons(IEventBus modEventBus, ModContainer container) {
        MEGACells.init(modEventBus, container);

        // Applied Mekanistics' items and menu are registered either way (as placeholders without Mekanism), so that
        // they survive in worlds and the registries match between client and server.
        AppMekItems.DR.register(modEventBus);
        AppMekMenus.DR.register(modEventBus);
        if (Addons.MEKANISM.isLoaded()) {
            MekanismIntegration.init(modEventBus);
        }

        HardDrives.init(modEventBus);
        AE2LegacyAddonsCreativeTabs.init(modEventBus);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
