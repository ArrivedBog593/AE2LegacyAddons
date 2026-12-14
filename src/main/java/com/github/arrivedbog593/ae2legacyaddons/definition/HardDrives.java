package com.github.arrivedbog593.ae2legacyaddons.definition;

import appeng.api.stacks.AEKeyType;
import appeng.api.storage.StorageCells;
import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.ItemDefinition;
import appeng.items.storage.StorageTier;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.command.HardDriveCommand;
import com.github.arrivedbog593.ae2legacyaddons.item.cell.HardDriveItem;
import com.github.arrivedbog593.ae2legacyaddons.storage.HardDriveCellHandler;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * The Hard Drives (the counterpart of AE2 Things' DISKs and AE2 MEGA Things' MEGA DISKs): one drive per key type and
 * tier, each with the housing it is built from.
 */
public final class HardDrives {
    public static final DeferredRegister.Items DR = DeferredRegister.createItems(AE2LegacyAddons.MOD_ID);

    private static final List<ItemDefinition<?>> HOUSINGS = new ArrayList<>();
    private static final List<Definition> DRIVES = new ArrayList<>();

    public static final ItemDefinition<Item> ITEM_HOUSING = housing("ME Item Hard Drive Housing", "item");
    public static final ItemDefinition<Item> FLUID_HOUSING = housing("ME Fluid Hard Drive Housing", "fluid");
    public static final ItemDefinition<Item> MEGA_ITEM_HOUSING = housing("MEGA Item Hard Drive Housing", "mega_item");
    public static final ItemDefinition<Item> MEGA_FLUID_HOUSING = housing("MEGA Fluid Hard Drive Housing", "mega_fluid");

    private static final List<StorageTier> ME_TIERS = List.of(
            StorageTier.SIZE_1K, StorageTier.SIZE_4K, StorageTier.SIZE_16K, StorageTier.SIZE_64K, StorageTier.SIZE_256K);
    private static final List<StorageTier> MEGA_TIERS = List.of(
            MEGAItems.TIER_1M, MEGAItems.TIER_4M, MEGAItems.TIER_16M, MEGAItems.TIER_64M, MEGAItems.TIER_256M);

    static {
        for (var tier : ME_TIERS) {
            drive("item", AEKeyType.items(), tier, "ME", ITEM_HOUSING);
        }
        for (var tier : ME_TIERS) {
            drive("fluid", AEKeyType.fluids(), tier, "ME", FLUID_HOUSING);
        }
        for (var tier : MEGA_TIERS) {
            drive("item", AEKeyType.items(), tier, "MEGA", MEGA_ITEM_HOUSING);
        }
        for (var tier : MEGA_TIERS) {
            drive("fluid", AEKeyType.fluids(), tier, "MEGA", MEGA_FLUID_HOUSING);
        }
    }

    /**
     * One Hard Drive: its item, what it stores, its tier (and so its capacity and storage component), and the housing
     * it is built from.
     */
    public record Definition(
            ItemDefinition<HardDriveItem> item, String keyTypeName, StorageTier tier, ItemDefinition<?> housing)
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
                Upgrades.add(AEItems.INVERTER_CARD, drive, 1, group);
                Upgrades.add(AEItems.VOID_CARD, drive, 1, group);
                if (drive.item().asItem().getKeyType().supportsFuzzyRangeSearch()) {
                    Upgrades.add(AEItems.FUZZY_CARD, drive, 1, group);
                }
            }
        });
    }

    private static ItemDefinition<Item> housing(String englishName, String typePrefix) {
        var definition = new ItemDefinition<>(englishName, DR.registerSimpleItem(typePrefix + "_hard_drive_housing"));
        HOUSINGS.add(definition);
        return definition;
    }

    private static void drive(
            String keyTypeName, AEKeyType keyType, StorageTier tier, String series, ItemDefinition<?> housing) {
        var id = keyTypeName + "_hard_drive_" + tier.namePrefix();
        var englishName = tier.namePrefix().toUpperCase(Locale.ROOT) + " " + series + " "
                + Character.toUpperCase(keyTypeName.charAt(0)) + keyTypeName.substring(1) + " Hard Drive";
        var item = new ItemDefinition<>(englishName, DR.registerItem(id, p -> new HardDriveItem(p, keyType, tier)));
        DRIVES.add(new Definition(item, keyTypeName, tier, housing));
    }
}
