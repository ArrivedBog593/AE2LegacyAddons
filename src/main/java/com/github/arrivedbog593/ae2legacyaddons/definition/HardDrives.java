package com.github.arrivedbog593.ae2legacyaddons.definition;

import appeng.api.stacks.AEKeyType;
import appeng.api.storage.StorageCells;
import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.ItemDefinition;
import appeng.items.storage.StorageTier;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.command.HardDriveCommand;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import com.github.arrivedbog593.ae2legacyaddons.integration.DummyIntegrationItem;
import com.github.arrivedbog593.ae2legacyaddons.integration.mekanism.MekanismIntegration;
import com.github.arrivedbog593.ae2legacyaddons.item.cell.HardDriveItem;
import com.github.arrivedbog593.ae2legacyaddons.storage.HardDriveCellHandler;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * The Hard Drives (the counterpart of AE2 Things' DISKs and AE2 MEGA Things' MEGA DISKs): one drive per key type and
 * tier, each with the housing it is built from. Chemical drives need Mekanism: without it, they and their housings are
 * inert placeholders ({@link DummyIntegrationItem}), so that drives and their ids survive until Mekanism is back.
 */
public final class HardDrives {
    public static final DeferredRegister.Items DR = DeferredRegister.createItems(AE2LegacyAddons.MOD_ID);

    private static final List<ItemDefinition<?>> HOUSINGS = new ArrayList<>();
    private static final List<Definition> DRIVES = new ArrayList<>();

    public static final ItemDefinition<?> ITEM_HOUSING = housing("ME Item Hard Drive Housing", "item", null);
    public static final ItemDefinition<?> FLUID_HOUSING = housing("ME Fluid Hard Drive Housing", "fluid", null);
    public static final ItemDefinition<?> CHEMICAL_HOUSING =
            housing("ME Chemical Hard Drive Housing", "chemical", Addons.MEKANISM);
    public static final ItemDefinition<?> MEGA_ITEM_HOUSING =
            housing("MEGA Item Hard Drive Housing", "mega_item", null);
    public static final ItemDefinition<?> MEGA_FLUID_HOUSING =
            housing("MEGA Fluid Hard Drive Housing", "mega_fluid", null);
    public static final ItemDefinition<?> MEGA_CHEMICAL_HOUSING =
            housing("MEGA Chemical Hard Drive Housing", "mega_chemical", Addons.MEKANISM);

    private static final List<StorageTier> ME_TIERS = List.of(
            StorageTier.SIZE_1K, StorageTier.SIZE_4K, StorageTier.SIZE_16K, StorageTier.SIZE_64K, StorageTier.SIZE_256K);
    private static final List<StorageTier> MEGA_TIERS = List.of(
            MEGAItems.TIER_1M, MEGAItems.TIER_4M, MEGAItems.TIER_16M, MEGAItems.TIER_64M, MEGAItems.TIER_256M);

    static {
        for (var tier : ME_TIERS) {
            drive("item", tier, "ME", ITEM_HOUSING, null, () -> p -> new HardDriveItem(p, AEKeyType.items(), tier));
        }
        for (var tier : ME_TIERS) {
            drive("fluid", tier, "ME", FLUID_HOUSING, null, () -> p -> new HardDriveItem(p, AEKeyType.fluids(), tier));
        }
        for (var tier : ME_TIERS) {
            drive("chemical", tier, "ME", CHEMICAL_HOUSING, Addons.MEKANISM, () -> MekanismIntegration.hardDrive(tier));
        }
        for (var tier : MEGA_TIERS) {
            drive("item", tier, "MEGA", MEGA_ITEM_HOUSING, null,
                    () -> p -> new HardDriveItem(p, AEKeyType.items(), tier));
        }
        for (var tier : MEGA_TIERS) {
            drive("fluid", tier, "MEGA", MEGA_FLUID_HOUSING, null,
                    () -> p -> new HardDriveItem(p, AEKeyType.fluids(), tier));
        }
        for (var tier : MEGA_TIERS) {
            drive("chemical", tier, "MEGA", MEGA_CHEMICAL_HOUSING, Addons.MEKANISM,
                    () -> MekanismIntegration.hardDrive(tier));
        }
    }

    /**
     * One Hard Drive: its item, what it stores, its tier (and so its capacity and storage component), the housing it
     * is built from, and the integration it needs (null for none).
     */
    public record Definition(
            ItemDefinition<?> item,
            String keyTypeName,
            StorageTier tier,
            ItemDefinition<?> housing,
            @Nullable Addons addon)
            implements ItemLike {
        @Override
        public @NonNull Item asItem() {
            return item.asItem();
        }
    }

    private HardDrives() {}

    public static void init(IEventBus modEventBus) {
        DR.register(modEventBus);
        HardDriveComponents.DR.register(modEventBus);
        modEventBus.addListener(HardDrives::commonSetup);
        NeoForge.EVENT_BUS.addListener(HardDriveCommand::register);
    }

    public static List<ItemDefinition<?>> getHousings() {
        return Collections.unmodifiableList(HOUSINGS);
    }

    public static List<Definition> getDrives() {
        return Collections.unmodifiableList(DRIVES);
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        StorageCells.addCellHandler(HardDriveCellHandler.INSTANCE);

        event.enqueueWork(() -> {
            var group = HardDriveTexts.UpgradeGroup.getTranslationKey();
            for (var drive : DRIVES) {
                if (!(drive.asItem() instanceof HardDriveItem item)) {
                    continue;
                }
                Upgrades.add(AEItems.INVERTER_CARD, drive, 1, group);
                Upgrades.add(AEItems.VOID_CARD, drive, 1, group);
                if (item.getKeyType().supportsFuzzyRangeSearch()) {
                    Upgrades.add(AEItems.FUZZY_CARD, drive, 1, group);
                }
            }
        });
    }

    private static ItemDefinition<?> housing(String englishName, String typePrefix, @Nullable Addons addon) {
        var id = typePrefix + "_hard_drive_housing";
        var definition = new ItemDefinition<>(
                englishName,
                addon == null
                        ? DR.registerSimpleItem(id)
                        : DR.registerItem(
                                id, p -> addon.isLoaded() ? new Item(p) : new DummyIntegrationItem(p, addon)));
        HOUSINGS.add(definition);
        return definition;
    }

    // The factory is only asked for when the drive's integration is loaded: until then no class of it is touched.
    private static void drive(
            String keyTypeName,
            StorageTier tier,
            String series,
            ItemDefinition<?> housing,
            @Nullable Addons addon,
            Supplier<Function<Item.Properties, Item>> factory) {
        var id = keyTypeName + "_hard_drive_" + tier.namePrefix();
        var englishName = tier.namePrefix().toUpperCase(Locale.ROOT) + " " + series + " "
                + Character.toUpperCase(keyTypeName.charAt(0)) + keyTypeName.substring(1) + " Hard Drive";
        var item = new ItemDefinition<>(
                englishName,
                DR.registerItem(
                        id,
                        p -> addon == null || addon.isLoaded()
                                ? factory.get().apply(p)
                                : new DummyIntegrationItem(p, addon)));
        DRIVES.add(new Definition(item, keyTypeName, tier, housing, addon));
    }
}
