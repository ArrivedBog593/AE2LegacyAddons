package com.github.arrivedbog593.ae2legacyaddons.client;

import appeng.api.client.StorageCellModels;
import appeng.client.InitScreens;
import appeng.client.api.renderer.parts.RegisterPartRendererEvent;
import appeng.client.gui.implementations.PatternProviderScreen;
import appeng.client.renderer.blockentity.CraftingMonitorRenderer;
import appeng.menu.implementations.PatternProviderMenu;
import com.github.arrivedbog593.ae2legacyaddons.MEGACells;
import com.github.arrivedbog593.ae2legacyaddons.client.render.CellDockPartRenderer;
import com.github.arrivedbog593.ae2legacyaddons.client.render.MEGACraftingUnitModelProvider;
import com.github.arrivedbog593.ae2legacyaddons.client.render.MEGAMolecularAssemblerRenderer;
import com.github.arrivedbog593.ae2legacyaddons.client.render.PortableCellWorkbenchClientTooltipComponent;
import com.github.arrivedbog593.ae2legacyaddons.client.screen.CellDockScreen;
import com.github.arrivedbog593.ae2legacyaddons.client.screen.MEGAInterfaceScreen;
import com.github.arrivedbog593.ae2legacyaddons.client.screen.MEGAMolecularAssemblerScreen;
import com.github.arrivedbog593.ae2legacyaddons.client.screen.PortableCellWorkbenchScreen;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGABlockEntities;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGAItems;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGAMenus;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGATranslations;
import com.github.arrivedbog593.ae2legacyaddons.item.cell.PortableCellWorkbenchTooltipComponent;
import com.github.arrivedbog593.ae2legacyaddons.item.part.CellDockPart;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InitializeClientRegistriesEvent;
import net.neoforged.neoforge.client.event.RegisterBlockStateModels;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;

/**
 * Client side of {@link MEGACells}, initialized by
 * {@link com.github.arrivedbog593.ae2legacyaddons.client.AE2LegacyAddonsClient}.
 */
public final class MEGACellsClient {
    private MEGACellsClient() {}

    public static void init(IEventBus eventBus) {
        eventBus.addListener(MEGACellsClient::initScreens);
        eventBus.addListener(MEGACellsClient::registerBlockStateModels);
        eventBus.addListener(MEGACellsClient::initBlockEntityRenderers);
        eventBus.addListener(MEGACellsClient::initPartRenderers);
        eventBus.addListener(MEGACellsClient::initStorageCellModels);
        eventBus.addListener(MEGACellsClient::initTooltipComponents);
        eventBus.addListener(MEGACellsClient::initResourcePackFinder);
    }

    private static void initPartRenderers(RegisterPartRendererEvent event) {
        event.register(CellDockPart.class, new CellDockPartRenderer());
    }

    private static void registerBlockStateModels(RegisterBlockStateModels event) {
        event.registerModel(MEGACraftingUnitModelProvider.Unbaked.ID, MEGACraftingUnitModelProvider.Unbaked.MAP_CODEC);
    }

    private static void initScreens(RegisterMenuScreensEvent event) {
        InitScreens.register(
                event,
                MEGAMenus.MEGA_INTERFACE.get(),
                MEGAInterfaceScreen::new,
                "/screens/megacells/mega_interface.json");
        InitScreens.register(
                event,
                MEGAMenus.MEGA_PATTERN_PROVIDER.get(),
                PatternProviderScreen<PatternProviderMenu>::new,
                "/screens/megacells/mega_pattern_provider.json");
        InitScreens.register(
                event,
                MEGAMenus.MEGA_MOLECULAR_ASSEMBLER.get(),
                MEGAMolecularAssemblerScreen::new,
                "/screens/megacells/mega_molecular_assembler.json");
        InitScreens.register(
                event, MEGAMenus.CELL_DOCK.get(), CellDockScreen::new, "/screens/megacells/cell_dock.json");
        InitScreens.register(
                event,
                MEGAMenus.PORTABLE_CELL_WORKBENCH.get(),
                PortableCellWorkbenchScreen::new,
                "/screens/megacells/portable_cell_workbench.json");
    }

    private static void initBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(MEGABlockEntities.MEGA_CRAFTING_MONITOR.get(), CraftingMonitorRenderer::new);
        event.registerBlockEntityRenderer(
                MEGABlockEntities.MEGA_MOLECULAR_ASSEMBLER.get(), MEGAMolecularAssemblerRenderer::new);
    }

    private static void initStorageCellModels(InitializeClientRegistriesEvent event) {
        var modelPrefix = "block/drive/cells/";

        for (var cell : MEGAItems.getTieredCells()) {
            StorageCellModels.registerModel(
                    cell.item(),
                    MEGACells.makeId(modelPrefix + cell.tier().namePrefix() + "_" + cell.keyType() + "_cell"));
        }

        StorageCellModels.registerModel(
                MEGAItems.BULK_ITEM_CELL,
                MEGACells.makeId(modelPrefix + MEGAItems.BULK_ITEM_CELL.id().getPath()));

        StorageCellModels.registerModel(
                MEGAItems.RADIOACTIVE_CHEMICAL_CELL,
                MEGACells.makeId(
                        modelPrefix + MEGAItems.RADIOACTIVE_CHEMICAL_CELL.id().getPath()));
    }

    private static void initTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(PortableCellWorkbenchTooltipComponent.class, PortableCellWorkbenchClientTooltipComponent::new);
    }

    private static void initResourcePackFinder(AddPackFindersEvent event) {
        if (event.getPackType() == PackType.CLIENT_RESOURCES) {
            event.addPackFinders(
                    MEGACells.makeId("optional_cell_colours"),
                    PackType.CLIENT_RESOURCES,
                    MEGATranslations.ClassicCellColours.text(),
                    PackSource.BUILT_IN,
                    false,
                    Pack.Position.TOP);
        }
    }
}
