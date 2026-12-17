package com.github.arrivedbog593.ae2legacyaddons.client.jei;

import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import com.github.arrivedbog593.ae2legacyaddons.integration.botania.client.ManaJei;
import com.github.arrivedbog593.ae2legacyaddons.integration.botania.client.ManaPatternTransfer;
import com.github.arrivedbog593.ae2legacyaddons.integration.soul.client.SoulJei;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IModIngredientRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.resources.Identifier;

/**
 * Our JEI plugin, found by JEI when it is installed. It names the classes of an integration only once its mods are
 * known to be loaded, so it loads without them.
 */
@JeiPlugin
@SuppressWarnings("unused") // Found and created by JEI, through its annotation
public final class AE2LegacyAddonsJeiPlugin implements IModPlugin {
    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(AE2LegacyAddons.MOD_ID, "jei");
    }

    @Override
    public void registerIngredients(IModIngredientRegistration registration) {
        if (Addons.APPLIEDSOUL.isLoaded()) {
            SoulJei.registerIngredients(registration);
        }
        if (Addons.BOTANIA.isLoaded()) {
            ManaJei.registerIngredients(registration);
        }
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        if (Addons.BOTANIA.isLoaded()) {
            ManaPatternTransfer.register(registration);
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        if (Addons.BOTANIA.isLoaded()) {
            ManaJei.registerCatalysts(registration);
        }
    }
}
