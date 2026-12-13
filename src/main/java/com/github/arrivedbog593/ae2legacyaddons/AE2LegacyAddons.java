package com.github.arrivedbog593.ae2legacyaddons;

import com.github.arrivedbog593.ae2legacyaddons.megacells.MEGACells;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod(AE2LegacyAddons.MOD_ID)
public final class AE2LegacyAddons {
    public static final String MOD_ID = "ae2legacyaddons";

    public AE2LegacyAddons(IEventBus modEventBus, ModContainer container) {
        MEGACells.init(modEventBus, container);
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
