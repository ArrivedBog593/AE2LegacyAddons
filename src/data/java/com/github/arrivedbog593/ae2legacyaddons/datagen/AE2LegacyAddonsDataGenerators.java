package com.github.arrivedbog593.ae2legacyaddons.datagen;

import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.loading.DatagenModLoader;

/** Data generators of the mod's own content. MEGA Cells has its own (MEGADataGenerators). */
@Mod(value = AE2LegacyAddons.MOD_ID, dist = Dist.CLIENT)
public final class AE2LegacyAddonsDataGenerators {
    public AE2LegacyAddonsDataGenerators(IEventBus modEventBus) {
        if (DatagenModLoader.isRunningDataGen()) {
            modEventBus.addListener(AE2LegacyAddonsDataGenerators::gatherData);
        }
    }

    private static void gatherData(GatherDataEvent.Client event) {
        var output = event.getGenerator().getPackOutput();
        event.addProvider(new HardDriveModelProvider(output));
        event.addProvider(new HardDriveRecipeProvider(output, event.getLookupProvider()));
        event.addProvider(new AE2ThingsModelProvider(output));
        event.addProvider(new AE2ThingsRecipeProvider(output, event.getLookupProvider()));
        event.addProvider(new AppMekModelProvider(output));
        event.addProvider(new AppMekRecipeProvider(output, event.getLookupProvider()));
        event.addProvider(new AppBotModelProvider(output));
        event.addProvider(new AppBotRecipeProvider(output, event.getLookupProvider()));
        event.addProvider(new AppSoulModelProvider(output));
        event.addProvider(new AppSoulRecipeProvider(output, event.getLookupProvider()));
    }
}
