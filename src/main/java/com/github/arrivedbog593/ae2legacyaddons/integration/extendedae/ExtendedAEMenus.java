package com.github.arrivedbog593.ae2legacyaddons.integration.extendedae;

import appeng.helpers.InterfaceLogicHost;
import appeng.helpers.patternprovider.PatternProviderLogicHost;
import appeng.menu.implementations.InterfaceMenu;
import appeng.menu.implementations.MenuTypeBuilder;
import appeng.menu.implementations.PatternProviderMenu;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.definition.AE2ThingsMenus;
import com.github.arrivedbog593.ae2legacyaddons.menu.MEGAMolecularAssemblerMenu;
import com.github.arrivedbog593.ae2legacyaddons.menu.MultiInscriberMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/**
 * The MEGA Extended blocks' menus: AE2's and MEGA's, under types of their own so that their screens can lay out more
 * slots. Registered only with ExtendedAE loaded (see {@link ExtendedAEIntegration#init}).
 */
public final class ExtendedAEMenus {
    static final DeferredRegister<MenuType<?>> DR = DeferredRegister.create(Registries.MENU, AE2LegacyAddons.MOD_ID);

    public static final Supplier<MenuType<InterfaceMenu>> MEGA_EXTENDED_INTERFACE = DR.register(
            "mega_extended_interface",
            () -> MenuTypeBuilder.create(InterfaceMenu::new, InterfaceLogicHost.class)
                    .buildUnregistered(AE2LegacyAddons.id("mega_extended_interface")));

    public static final Supplier<MenuType<InterfaceMenu>> MEGA_OVERSIZE_INTERFACE = DR.register(
            "mega_oversize_interface",
            () -> MenuTypeBuilder.create(InterfaceMenu::new, InterfaceLogicHost.class)
                    .buildUnregistered(AE2LegacyAddons.id("mega_oversize_interface")));

    public static final Supplier<MenuType<PatternProviderMenu>> MEGA_EXTENDED_PATTERN_PROVIDER = DR.register(
            "mega_extended_pattern_provider",
            () -> MenuTypeBuilder.create(PatternProviderMenu::new, PatternProviderLogicHost.class)
                    .buildUnregistered(AE2LegacyAddons.id("mega_extended_pattern_provider")));

    public static final Supplier<MenuType<MEGAMolecularAssemblerMenu>> MEGA_EXTENDED_MOLECULAR_ASSEMBLER = DR.register(
            "mega_extended_molecular_assembler",
            () -> MenuTypeBuilder.<MEGAMolecularAssemblerMenu, MEGAExtendedMolecularAssemblerBlockEntity>create(
                            (type, id, inventory, host) -> new MEGAMolecularAssemblerMenu(type, id, inventory, host),
                            MEGAExtendedMolecularAssemblerBlockEntity.class)
                    .buildUnregistered(AE2LegacyAddons.id("mega_extended_molecular_assembler")));

    // The Extended Inscribers and the MEGA Advanced Extended one: the inscriber family's menu (see AE2ThingsMenus).
    public static final Supplier<MenuType<MultiInscriberMenu>> EXTENDED_INSCRIBER =
            DR.register("extended_inscriber", () -> AE2ThingsMenus.inscriberType("extended_inscriber"));
    public static final Supplier<MenuType<MultiInscriberMenu>> MEGA_EXTENDED_INSCRIBER =
            DR.register("mega_extended_inscriber", () -> AE2ThingsMenus.inscriberType("mega_extended_inscriber"));
    public static final Supplier<MenuType<MultiInscriberMenu>> MEGA_ADVANCED_EXTENDED_INSCRIBER = DR.register(
            "mega_advanced_extended_inscriber",
            () -> AE2ThingsMenus.inscriberType("mega_advanced_extended_inscriber"));

    private ExtendedAEMenus() {}
}
