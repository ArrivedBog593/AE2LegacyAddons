package com.github.arrivedbog593.ae2legacyaddons.definition;

import appeng.block.AEBaseBlock;
import appeng.block.AEBaseBlockItem;
import appeng.core.definitions.ItemDefinition;
import appeng.items.AEBaseItem;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

/**
 * The mod's creative tabs, one per part of it, side by side:
 * <ul>
 * <li>"MEGA Cells": MEGA's own content (item and fluid cells, crafting, interface...).</li>
 * <li>"AE2 Things": AE2 Things' machines and the Hard Drives (the counterpart of AE2 Things and AE2 MEGA Things).</li>
 * <li>One tab per integration with items (Applied Mekanistics for Mekanism, Applied Experienced...), only while the
 * mod it needs is installed: without it, its items are inert placeholders.</li>
 * <li>"MEGA Advanced Extended": the MEGA Extended and MEGA Advanced blocks, parts and upgrades together (ExtendedAE's
 * and AdvancedAE's), while either mod is installed.</li>
 * </ul>
 */
public final class AE2LegacyAddonsCreativeTabs {
    private static final DeferredRegister<CreativeModeTab> DR =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AE2LegacyAddons.MOD_ID);

    /** The integrations whose items go into the one "MEGA Advanced Extended" tab. */
    private static final Set<Addons> ADVANCED_EXTENDED = EnumSet.of(Addons.EXTENDEDAE, Addons.ADVANCEDAE);

    private AE2LegacyAddonsCreativeTabs() {}

    public static void init(IEventBus modEventBus) {
        var previous = register(
                "mega_cells",
                Component.translatable("itemGroup.ae2legacyaddons.mega_cells"),
                MEGAItems.ITEM_CELL_256M::stack,
                null,
                AE2LegacyAddonsCreativeTabs::megaCells);

        previous = register(
                "ae2_things",
                Component.translatable("itemGroup.ae2legacyaddons.ae2_things"),
                // The largest item drive: always there, whichever mods are installed.
                () -> HardDrives.getDrives().stream()
                        .filter(drive -> drive.keyTypeName().equals("item"))
                        .toList()
                        .getLast()
                        .item()
                        .stack(),
                previous,
                AE2LegacyAddonsCreativeTabs::hardDrives);

        // ExtendedAE's and AdvancedAE's blocks share one tab, "MEGA Advanced Extended", after the others.
        var advancedExtended = new ArrayList<ItemLike>();
        for (var addon : integrationsWithItems()) {
            if (!addon.isLoaded()) {
                continue;
            }
            var items = integrationItems(addon);
            if (ADVANCED_EXTENDED.contains(addon)) {
                advancedExtended.addAll(items);
                continue;
            }
            previous = register(
                    addon.getModId(),
                    Component.translatable("itemGroup.ae2legacyaddons.integration", addon.getFeatureName()),
                    () -> items.getFirst().asItem().getDefaultInstance(),
                    previous,
                    (params, output) -> accept(output, params, items));
        }
        if (!advancedExtended.isEmpty()) {
            register(
                    "mega_advanced_extended",
                    Component.translatable("itemGroup.ae2legacyaddons.mega_advanced_extended"),
                    () -> advancedExtended.getFirst().asItem().getDefaultInstance(),
                    previous,
                    (params, output) -> accept(output, params, advancedExtended));
        }

        DR.register(modEventBus);
    }

    private static ResourceKey<CreativeModeTab> register(
            String id,
            Component title,
            Supplier<ItemStack> icon,
            @Nullable ResourceKey<CreativeModeTab> after,
            CreativeModeTab.DisplayItemsGenerator items) {
        var holder = DR.register(id, () -> {
            var builder = CreativeModeTab.builder().title(title).icon(icon).displayItems(items);
            // Keep the mod's tabs together, in this order.
            if (after != null) {
                builder.withTabsBefore(after);
            }
            return builder.build();
        });
        return Objects.requireNonNull(holder.getKey());
    }

    private static void megaCells(CreativeModeTab.ItemDisplayParameters params, CreativeModeTab.Output output) {
        var items = new ArrayList<ItemLike>();
        for (var item : MEGAItems.getItems()) {
            if (MEGAItems.getAddon(item) == null) {
                items.add(item);
            }
        }
        for (var block : MEGABlocks.getBlocks()) {
            if (MEGABlocks.getAddon(block) == null) {
                items.add(block.item());
            }
        }
        accept(output, params, items);
    }

    private static void hardDrives(CreativeModeTab.ItemDisplayParameters params, CreativeModeTab.Output output) {
        var items = new ArrayList<ItemLike>();
        for (var block : AE2ThingsBlocks.getBlocks()) {
            items.add(block.item());
        }
        items.add(AE2ThingsBlocks.UNIVERSAL_PRESS);
        items.addAll(HardDrives.getHousings());
        items.addAll(HardDrives.getDrives());
        accept(output, params, items);
    }

    // The add-ons that MEGA adds items for, in the order of Addons.
    private static EnumSet<Addons> integrationsWithItems() {
        var addons = EnumSet.noneOf(Addons.class);
        for (var item : MEGAItems.getItems()) {
            var addon = MEGAItems.getAddon(item);
            if (addon != null) {
                addons.add(addon);
            }
        }
        for (var block : MEGABlocks.getBlocks()) {
            var addon = MEGABlocks.getAddon(block);
            if (addon != null) {
                addons.add(addon);
            }
        }
        return addons;
    }

    private static List<ItemLike> integrationItems(Addons addon) {
        var items = new ArrayList<ItemLike>();
        // The add-on's own items first (Applied Mekanistics', Applied Soul's), then MEGA's for the same add-on.
        if (addon == Addons.MEKANISM) {
            items.addAll(AppMekItems.getItems());
        }
        if (addon == Addons.BOTANIA) {
            items.addAll(AppBotItems.getItems());
            for (var block : AppBotBlocks.getBlocks()) {
                items.add(block.item());
            }
        }
        if (addon == Addons.APPLIEDSOUL) {
            items.addAll(AppSoulItems.getItems());
            for (var block : AppSoulBlocks.getBlocks()) {
                items.add(block.item());
            }
        }
        for (var block : MEGABlocks.getBlocks()) {
            if (MEGABlocks.getAddon(block) == addon) {
                items.add(block.item());
            }
        }
        for (var item : MEGAItems.getItems()) {
            if (MEGAItems.getAddon(item) == addon) {
                items.add(item);
            }
        }
        return items;
    }

    private static void accept(
            CreativeModeTab.Output output, CreativeModeTab.ItemDisplayParameters params, List<? extends ItemLike> items) {
        for (var entry : items) {
            var item = entry.asItem();
            // AE2's own items and blocks decide how they show up (a charged energy cell next to an empty one...).
            if (item instanceof AEBaseBlockItem blockItem && blockItem.getBlock() instanceof AEBaseBlock block) {
                block.addToMainCreativeTab(params, output);
            } else if (item instanceof AEBaseItem baseItem) {
                baseItem.addToMainCreativeTab(params, output);
            } else if (entry instanceof ItemDefinition<?> definition) {
                output.accept(definition);
            } else {
                output.accept(item);
            }
        }
    }
}
