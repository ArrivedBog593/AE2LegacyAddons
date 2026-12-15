package com.github.arrivedbog593.ae2legacyaddons.definition;

import appeng.helpers.InterfaceLogicHost;
import appeng.helpers.patternprovider.PatternProviderLogicHost;
import appeng.menu.AEBaseMenu;
import appeng.menu.implementations.InterfaceMenu;
import appeng.menu.implementations.MenuTypeBuilder;
import appeng.menu.implementations.PatternProviderMenu;
import com.github.arrivedbog593.ae2legacyaddons.MEGACells;
import com.github.arrivedbog593.ae2legacyaddons.block.entity.MEGAMolecularAssemblerBlockEntity;
import com.github.arrivedbog593.ae2legacyaddons.item.cell.PortableCellWorkbenchMenuHost;
import com.github.arrivedbog593.ae2legacyaddons.item.part.CellDockPart;
import com.github.arrivedbog593.ae2legacyaddons.menu.CellDockMenu;
import com.github.arrivedbog593.ae2legacyaddons.menu.MEGAMolecularAssemblerMenu;
import com.github.arrivedbog593.ae2legacyaddons.menu.PortableCellWorkbenchMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class MEGAMenus {
    public static final DeferredRegister<MenuType<?>> DR = DeferredRegister.create(Registries.MENU, MEGACells.MODID);

    public static final Supplier<MenuType<InterfaceMenu>> MEGA_INTERFACE =
            createTyped("mega_interface", InterfaceMenu::new, InterfaceLogicHost.class);
    public static final Supplier<MenuType<PatternProviderMenu>> MEGA_PATTERN_PROVIDER =
            createTyped("mega_pattern_provider", PatternProviderMenu::new, PatternProviderLogicHost.class);
    public static final Supplier<MenuType<MEGAMolecularAssemblerMenu>> MEGA_MOLECULAR_ASSEMBLER = create(
            "mega_molecular_assembler", MEGAMolecularAssemblerMenu::new, MEGAMolecularAssemblerBlockEntity.class);
    public static final Supplier<MenuType<CellDockMenu>> CELL_DOCK =
            create("cell_dock", CellDockMenu::new, CellDockPart.class);
    public static final Supplier<MenuType<PortableCellWorkbenchMenu>> PORTABLE_CELL_WORKBENCH =
            create("portable_cell_workbench", PortableCellWorkbenchMenu::new, PortableCellWorkbenchMenuHost.class);

    // AppliedE crashes the whole mod at runtime if loaded (see build.gradle.kts/Addons.java), so
    // this stays commented out until it ships a real 26.1 build.
    // static {
    //     if (Addons.APPLIEDE.isLoaded()) {
    //         AppliedEIntegration.MEGA_EMC_INTERFACE_MENU = createTyped(
    //                 "mega_emc_interface",
    //                 gripe._90.appliede.menu.EMCInterfaceMenu::new,
    //                 gripe._90.appliede.me.misc.EMCInterfaceLogicHost.class);
    //     }
    // }

    private static <M extends AEBaseMenu, H> Supplier<MenuType<M>> create(
            String id, MenuTypeBuilder.MenuFactory<M, H> factory, Class<H> host) {
        return DR.register(id, () -> MenuTypeBuilder.create(factory, host).buildUnregistered(MEGACells.makeId(id)));
    }

    private static <M extends AEBaseMenu, H> Supplier<MenuType<M>> createTyped(
            String id, MenuTypeBuilder.TypedMenuFactory<M, H> factory, Class<H> host) {
        return DR.register(id, () -> MenuTypeBuilder.create(factory, host).buildUnregistered(MEGACells.makeId(id)));
    }
}
