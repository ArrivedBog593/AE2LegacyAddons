package com.github.arrivedbog593.ae2legacyaddons.integration.advancedae;

import appeng.menu.implementations.MenuTypeBuilder;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.pedroksl.advanced_ae.common.logic.AdvPatternProviderLogicHost;
import net.pedroksl.advanced_ae.gui.advpatternprovider.AdvPatternProviderMenu;

import java.util.function.Supplier;

/** The MEGA Advanced pattern providers' menus. Registered only with AdvancedAE loaded (see AdvancedAEIntegration#init). */
public final class AdvancedAEMenus {
    static final DeferredRegister<MenuType<?>> DR = DeferredRegister.create(Registries.MENU, AE2LegacyAddons.MOD_ID);

    public static final Supplier<MenuType<AdvPatternProviderMenu>> MEGA_ADVANCED_PATTERN_PROVIDER =
            create("mega_advanced_pattern_provider");
    public static final Supplier<MenuType<AdvPatternProviderMenu>> MEGA_EXTENDED_ADVANCED_PATTERN_PROVIDER =
            create("mega_extended_advanced_pattern_provider");

    private AdvancedAEMenus() {}

    // Typed as AdvancedAE's menu, so that its screen takes ours.
    private static Supplier<MenuType<AdvPatternProviderMenu>> create(String id) {
        return DR.register(
                id,
                () -> MenuTypeBuilder.<AdvPatternProviderMenu, AdvPatternProviderLogicHost>create(
                                (type, containerId, inventory, host) ->
                                        new MEGAAdvancedPatternProviderMenu(type, containerId, inventory, host),
                                AdvPatternProviderLogicHost.class)
                        .buildUnregistered(AE2LegacyAddons.id(id)));
    }
}
