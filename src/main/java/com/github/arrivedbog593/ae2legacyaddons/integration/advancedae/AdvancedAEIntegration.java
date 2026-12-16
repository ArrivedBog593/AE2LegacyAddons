package com.github.arrivedbog593.ae2legacyaddons.integration.advancedae;

import appeng.api.AECapabilities;
import appeng.api.parts.RegisterPartCapabilitiesEvent;
import appeng.items.parts.PartItem;
import com.github.arrivedbog593.ae2legacyaddons.integration.IntegrationHelper;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.pedroksl.advanced_ae.common.blocks.AdvPatternProviderBlock;
import net.pedroksl.advanced_ae.gui.advpatternprovider.AdvPatternProviderMenu;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * MEGA Advanced: AdvancedAE's pattern providers with MEGA's multiplier on top (x2), on AdvancedAE's own provider logic:
 * the MEGA Advanced Pattern Provider (its small one, 9 x2 = {@value #MEGA_PATTERN_SLOTS} patterns) and the MEGA
 * Extended Advanced Pattern Provider (its large one, 36 x2 = {@value #EXTENDED_PATTERN_SLOTS}), blocks and parts. Only
 * touched with AdvancedAE loaded ({@code Addons.ADVANCEDAE.isLoaded()}).
 */
@SuppressWarnings("UnstableApiUsage") // AE2's part capability API is marked experimental
public final class AdvancedAEIntegration implements IntegrationHelper {
    public static final int MEGA_PATTERN_SLOTS = 18;
    public static final int EXTENDED_PATTERN_SLOTS = 72;

    public static void init(IEventBus modEventBus) {
        AdvancedAEBlockEntities.DR.register(modEventBus);
        AdvancedAEMenus.DR.register(modEventBus);
        modEventBus.addListener(AdvancedAEIntegration::registerCapabilities);
        modEventBus.addListener(AdvancedAEIntegration::registerPartCapabilities);
    }

    // Block and item factories, for the definitions (which must not refer to AdvancedAE's classes themselves).

    public static Block providerBlock(BlockBehaviour.Properties properties) {
        return new AdvPatternProviderBlock(properties);
    }

    public static Function<Item.Properties, Item> megaProviderPart() {
        return part(MEGA_PATTERN_SLOTS, AdvancedAEMenus.MEGA_ADVANCED_PATTERN_PROVIDER);
    }

    public static Function<Item.Properties, Item> extendedProviderPart() {
        return part(EXTENDED_PATTERN_SLOTS, AdvancedAEMenus.MEGA_EXTENDED_ADVANCED_PATTERN_PROVIDER);
    }

    private static Function<Item.Properties, Item> part(
            int patternSlots, Supplier<MenuType<AdvPatternProviderMenu>> menu) {
        return p -> new PartItem<>(
                p,
                MEGAAdvancedPatternProviderPart.class,
                item -> new MEGAAdvancedPatternProviderPart(item, patternSlots, menu));
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        registerProvider(event, AdvancedAEBlockEntities.MEGA_ADVANCED_PATTERN_PROVIDER.get());
        registerProvider(event, AdvancedAEBlockEntities.MEGA_EXTENDED_ADVANCED_PATTERN_PROVIDER.get());
    }

    private static void registerProvider(
            RegisterCapabilitiesEvent event, BlockEntityType<MEGAAdvancedPatternProviderBlockEntity> type) {
        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST, type, (be, _) -> be);
        event.registerBlockEntity(AECapabilities.GENERIC_INTERNAL_INV, type, (be, _) -> be.getLogic().getReturnInv());
    }

    private static void registerPartCapabilities(RegisterPartCapabilitiesEvent event) {
        event.register(
                AECapabilities.GENERIC_INTERNAL_INV,
                (part, _) -> part.getLogic().getReturnInv(),
                MEGAAdvancedPatternProviderPart.class);
    }
}
