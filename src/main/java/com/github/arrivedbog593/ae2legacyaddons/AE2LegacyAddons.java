package com.github.arrivedbog593.ae2legacyaddons;

import com.github.arrivedbog593.ae2legacyaddons.definition.AE2LegacyAddonsCreativeTabs;
import com.github.arrivedbog593.ae2legacyaddons.definition.AE2ThingsBlocks;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppBotBlocks;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppBotItems;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppBotMenus;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppMekItems;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppMekMenus;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppSoulBlocks;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppSoulItems;
import com.github.arrivedbog593.ae2legacyaddons.definition.HardDrives;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import com.github.arrivedbog593.ae2legacyaddons.integration.advancedae.AdvancedAEIntegration;
import com.github.arrivedbog593.ae2legacyaddons.integration.extendedae.ExtendedAEIntegration;
import com.github.arrivedbog593.ae2legacyaddons.integration.botania.BotaniaIntegration;
import com.github.arrivedbog593.ae2legacyaddons.integration.mekanism.MekanismIntegration;
import com.github.arrivedbog593.ae2legacyaddons.integration.soul.SoulIntegration;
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

        // Applied Soul's items, the same way: placeholders without the soul mods.
        // The blocks first: their items go into AppSoulItems.DR.
        AppSoulBlocks.DR.register(modEventBus);
        AppBotBlocks.DR.register(modEventBus);
        AppSoulItems.DR.register(modEventBus);
        if (Addons.APPLIEDSOUL.isLoaded()) {
            SoulIntegration.init(modEventBus);
        }

        // Applied Botanics' items and menu, the same way: placeholders without Botania.
        AppBotItems.DR.register(modEventBus);
        AppBotMenus.DR.register(modEventBus);
        if (Addons.BOTANIA.isLoaded()) {
            BotaniaIntegration.init(modEventBus);
        }

        // MEGA Extended: its blocks and parts are in MEGABlocks and MEGAItems (placeholders without ExtendedAE).
        if (Addons.EXTENDEDAE.isLoaded()) {
            ExtendedAEIntegration.init(modEventBus);
        }
        // MEGA Advanced, the same way with AdvancedAE.
        if (Addons.ADVANCEDAE.isLoaded()) {
            AdvancedAEIntegration.init(modEventBus);
        }

        HardDrives.init(modEventBus);
        AE2ThingsBlocks.init(modEventBus);
        AE2LegacyAddonsCreativeTabs.init(modEventBus);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
