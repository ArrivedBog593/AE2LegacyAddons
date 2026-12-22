package com.github.arrivedbog593.ae2legacyaddons.client.jei;

import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import com.github.arrivedbog593.ae2legacyaddons.integration.botania.client.ManaJei;
import com.github.arrivedbog593.ae2legacyaddons.integration.botania.client.ManaPatternTransfer;
import com.github.arrivedbog593.ae2legacyaddons.integration.botania.client.ManaRecipeUses;
import com.github.arrivedbog593.ae2legacyaddons.integration.soul.client.SoulJei;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IAdvancedRegistration;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IModIngredientRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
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
    public void registerCategories(IRecipeCategoryRegistration registration) {
        AE2ThingsJei.registerCategories(registration);
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        AE2ThingsJei.registerRecipes(registration);
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        AE2ThingsJei.registerGuiHandlers(registration);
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
    public void registerAdvanced(IAdvancedRegistration registration) {
        if (Addons.BOTANIA.isLoaded()) {
            ManaRecipeUses.register(registration);
        }
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        if (Addons.BOTANIA.isLoaded()) {
            ManaRecipeUses.setRuntime(jeiRuntime);
        }
    }

    @Override
    public void onRuntimeUnavailable() {
        if (Addons.BOTANIA.isLoaded()) {
            ManaRecipeUses.setRuntime(null);
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        AE2ThingsJei.registerCatalysts(registration);
        if (Addons.BOTANIA.isLoaded()) {
            ManaJei.registerCatalysts(registration);
        }
    }
}
