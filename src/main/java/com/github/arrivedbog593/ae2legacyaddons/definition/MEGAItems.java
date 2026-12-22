package com.github.arrivedbog593.ae2legacyaddons.definition;

import appeng.api.parts.IPart;
import appeng.api.parts.IPartItem;
import appeng.api.stacks.AEKeyType;
import appeng.core.definitions.ItemDefinition;
import appeng.items.materials.EnergyCardItem;
import appeng.items.materials.MaterialItem;
import appeng.items.materials.StorageComponentItem;
import appeng.items.materials.UpgradeCardItem;
import appeng.items.parts.PartItem;
import appeng.items.storage.BasicStorageCell;
import appeng.items.storage.StorageTier;
import appeng.menu.me.common.MEStorageMenu;
import com.github.arrivedbog593.ae2legacyaddons.MEGACells;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import com.github.arrivedbog593.ae2legacyaddons.integration.DummyIntegrationItem;
import com.github.arrivedbog593.ae2legacyaddons.integration.advancedae.AdvancedAEIntegration;
import com.github.arrivedbog593.ae2legacyaddons.integration.extendedae.MEGAExtendedInterfacePart;
import com.github.arrivedbog593.ae2legacyaddons.integration.extendedae.MEGAExtendedPatternProviderPart;
import com.github.arrivedbog593.ae2legacyaddons.integration.extendedae.MEGAOversizeInterfacePart;
import com.github.arrivedbog593.ae2legacyaddons.integration.mekanism.MekanismIntegration;
import com.github.arrivedbog593.ae2legacyaddons.item.MachineUpgrade;
import com.github.arrivedbog593.ae2legacyaddons.item.MachineUpgradeItem;
import com.github.arrivedbog593.ae2legacyaddons.item.cell.BulkCellItem;
import com.github.arrivedbog593.ae2legacyaddons.item.cell.MEGAPortableCell;
import com.github.arrivedbog593.ae2legacyaddons.item.cell.PortableCellWorkbenchItem;
import com.github.arrivedbog593.ae2legacyaddons.item.part.CellDockPart;
import com.github.arrivedbog593.ae2legacyaddons.item.part.DecompressionModulePart;
import com.github.arrivedbog593.ae2legacyaddons.item.part.MEGAInterfacePart;
import com.github.arrivedbog593.ae2legacyaddons.item.part.MEGAPatternProviderPart;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

public final class MEGAItems {
    public static final DeferredRegister.Items DR = DeferredRegister.createItems(MEGACells.MODID);

    private static final List<ItemDefinition<?>> ITEMS = new ArrayList<>();
    private static final List<CellDefinition> CELLS = new ArrayList<>();
    // The add-on each integration item belongs to (for the creative tabs).
    private static final Map<ItemDefinition<?>, Addons> ITEM_ADDONS = new HashMap<>();

    public static List<ItemDefinition<?>> getItems() {
        return Collections.unmodifiableList(ITEMS);
    }

    /** The add-on an integration item belongs to, or null for MEGA's own items. */
    @Nullable
    public static Addons getAddon(ItemDefinition<?> item) {
        return ITEM_ADDONS.get(item);
    }

    public static List<CellDefinition> getTieredCells() {
        return Collections.unmodifiableList(CELLS);
    }

    // spotless:off
    public static final ItemDefinition<MaterialItem> SKY_STEEL_INGOT = item("Sky Steel Ingot", "sky_steel_ingot", p -> new MaterialItem(p.fireResistant()));
    public static final ItemDefinition<MaterialItem> SKY_BRONZE_INGOT = item("Sky Bronze Ingot", "sky_bronze_ingot", p -> new MaterialItem(p.fireResistant()));

    public static final ItemDefinition<MaterialItem> ACCUMULATION_PROCESSOR_PRESS = item("Inscriber Accumulation Press", "accumulation_processor_press", MaterialItem::new);
    public static final ItemDefinition<MaterialItem> ACCUMULATION_PROCESSOR_PRINT = item("Printed Accumulation Circuit", "printed_accumulation_processor", MaterialItem::new);
    public static final ItemDefinition<MaterialItem> ACCUMULATION_PROCESSOR = item("Accumulation Processor", "accumulation_processor", MaterialItem::new);

    public static final ItemDefinition<MaterialItem> MEGA_ITEM_CELL_HOUSING = item("MEGA Item Cell Housing", "mega_item_cell_housing", MaterialItem::new);
    public static final ItemDefinition<MaterialItem> MEGA_FLUID_CELL_HOUSING = item("MEGA Fluid Cell Housing", "mega_fluid_cell_housing", MaterialItem::new);

    public static final ItemDefinition<StorageComponentItem> CELL_COMPONENT_1M = component(1);
    public static final ItemDefinition<StorageComponentItem> CELL_COMPONENT_4M = component(4);
    public static final ItemDefinition<StorageComponentItem> CELL_COMPONENT_16M = component(16);
    public static final ItemDefinition<StorageComponentItem> CELL_COMPONENT_64M = component(64);
    public static final ItemDefinition<StorageComponentItem> CELL_COMPONENT_256M = component(256);

    public static final StorageTier TIER_1M = tier(6, CELL_COMPONENT_1M);
    public static final StorageTier TIER_4M = tier(7, CELL_COMPONENT_4M);
    public static final StorageTier TIER_16M = tier(8, CELL_COMPONENT_16M);
    public static final StorageTier TIER_64M = tier(9, CELL_COMPONENT_64M);
    public static final StorageTier TIER_256M = tier(10, CELL_COMPONENT_256M);

    public static final ItemDefinition<BasicStorageCell> ITEM_CELL_1M = itemCell(TIER_1M);
    public static final ItemDefinition<BasicStorageCell> ITEM_CELL_4M = itemCell(TIER_4M);
    public static final ItemDefinition<BasicStorageCell> ITEM_CELL_16M = itemCell(TIER_16M);
    public static final ItemDefinition<BasicStorageCell> ITEM_CELL_64M = itemCell(TIER_64M);
    public static final ItemDefinition<BasicStorageCell> ITEM_CELL_256M = itemCell(TIER_256M);

    public static final ItemDefinition<BasicStorageCell> FLUID_CELL_1M = fluidCell(TIER_1M);
    public static final ItemDefinition<BasicStorageCell> FLUID_CELL_4M = fluidCell(TIER_4M);
    public static final ItemDefinition<BasicStorageCell> FLUID_CELL_16M = fluidCell(TIER_16M);
    public static final ItemDefinition<BasicStorageCell> FLUID_CELL_64M = fluidCell(TIER_64M);
    public static final ItemDefinition<BasicStorageCell> FLUID_CELL_256M = fluidCell(TIER_256M);

    public static final ItemDefinition<MEGAPortableCell> PORTABLE_ITEM_CELL_1M = itemPortable(TIER_1M);
    public static final ItemDefinition<MEGAPortableCell> PORTABLE_ITEM_CELL_4M = itemPortable(TIER_4M);
    public static final ItemDefinition<MEGAPortableCell> PORTABLE_ITEM_CELL_16M = itemPortable(TIER_16M);
    public static final ItemDefinition<MEGAPortableCell> PORTABLE_ITEM_CELL_64M = itemPortable(TIER_64M);
    public static final ItemDefinition<MEGAPortableCell> PORTABLE_ITEM_CELL_256M = itemPortable(TIER_256M);

    public static final ItemDefinition<MEGAPortableCell> PORTABLE_FLUID_CELL_1M = fluidPortable(TIER_1M);
    public static final ItemDefinition<MEGAPortableCell> PORTABLE_FLUID_CELL_4M = fluidPortable(TIER_4M);
    public static final ItemDefinition<MEGAPortableCell> PORTABLE_FLUID_CELL_16M = fluidPortable(TIER_16M);
    public static final ItemDefinition<MEGAPortableCell> PORTABLE_FLUID_CELL_64M = fluidPortable(TIER_64M);
    public static final ItemDefinition<MEGAPortableCell> PORTABLE_FLUID_CELL_256M = fluidPortable(TIER_256M);

    public static final ItemDefinition<EnergyCardItem> GREATER_ENERGY_CARD = item("Greater Energy Card", "greater_energy_card", p -> new EnergyCardItem(p, 8));

    public static final ItemDefinition<MaterialItem> BULK_CELL_COMPONENT = item("MEGA Bulk Storage Component", "bulk_cell_component", MaterialItem::new);
    public static final ItemDefinition<BulkCellItem> BULK_ITEM_CELL = item("MEGA Bulk Item Storage Cell", "bulk_item_cell", BulkCellItem::new);
    public static final ItemDefinition<UpgradeCardItem> COMPRESSION_CARD = item("Compression Card", "compression_card", UpgradeCardItem::new);
    public static final ItemDefinition<PartItem<DecompressionModulePart>> DECOMPRESSION_MODULE = part("MEGA Decompression Module", "decompression_module", DecompressionModulePart.class, DecompressionModulePart::new);
    public static final ItemDefinition<PartItem<MEGAInterfacePart>> MEGA_INTERFACE = part("MEGA Interface", "cable_mega_interface", MEGAInterfacePart.class, MEGAInterfacePart::new);
    public static final ItemDefinition<PartItem<MEGAPatternProviderPart>> MEGA_PATTERN_PROVIDER = part("MEGA Pattern Provider", "cable_mega_pattern_provider", MEGAPatternProviderPart.class, MEGAPatternProviderPart::new);

    public static final ItemDefinition<PartItem<CellDockPart>> CELL_DOCK = part("ME Cell Dock", "cell_dock", CellDockPart.class, CellDockPart::new);
    public static final ItemDefinition<PortableCellWorkbenchItem> PORTABLE_CELL_WORKBENCH = item("Portable Cell Workbench", "portable_cell_workbench", PortableCellWorkbenchItem::new);

    public static final ItemDefinition<?> MEGA_EXTENDED_INTERFACE = integrationItem("MEGA Extended Interface", "cable_mega_extended_interface", () -> p -> new PartItem<>(p, MEGAExtendedInterfacePart.class, MEGAExtendedInterfacePart::new), Addons.EXTENDEDAE);
    public static final ItemDefinition<?> MEGA_OVERSIZE_INTERFACE = integrationItem("MEGA Oversize Interface", "cable_mega_oversize_interface", () -> p -> new PartItem<>(p, MEGAOversizeInterfacePart.class, MEGAOversizeInterfacePart::new), Addons.EXTENDEDAE);
    public static final ItemDefinition<?> MEGA_EXTENDED_PATTERN_PROVIDER = integrationItem("MEGA Extended Pattern Provider", "cable_mega_extended_pattern_provider", () -> p -> new PartItem<>(p, MEGAExtendedPatternProviderPart.class, MEGAExtendedPatternProviderPart::new), Addons.EXTENDEDAE);

    @SuppressWarnings("Convert2MethodRef") // A method reference would load AdvancedAEIntegration without AdvancedAE
    public static final ItemDefinition<?> MEGA_ADVANCED_PATTERN_PROVIDER = integrationItem("MEGA Advanced Pattern Provider", "cable_mega_advanced_pattern_provider", () -> AdvancedAEIntegration.megaProviderPart(), Addons.ADVANCEDAE);
    @SuppressWarnings("Convert2MethodRef") // A method reference would load AdvancedAEIntegration without AdvancedAE
    public static final ItemDefinition<?> MEGA_EXTENDED_ADVANCED_PATTERN_PROVIDER = integrationItem("MEGA Extended Advanced Pattern Provider", "cable_mega_extended_advanced_pattern_provider", () -> AdvancedAEIntegration.extendedProviderPart(), Addons.ADVANCEDAE);

    // Upgrades: turn a placed machine into a bigger one, keeping what it holds (see MachineUpgradeItem). Each costs
    // only what its machine adds, so that the machine it is used on is not lost.

    // MEGA's: AE2's, ExtendedAE's, AdvancedAE's and AE2 Things' machines to their MEGA ones, which all add an
    // accumulation processor. Machines of mods not installed are not registered, so never matched.
    public static final ItemDefinition<MachineUpgradeItem> MEGA_UPGRADE = item("MEGA Upgrade", "mega_upgrade", p -> new MachineUpgradeItem(p,
            upgrades(id("ae2", "pattern_provider"), ours("mega_pattern_provider"),
                    id("ae2", "interface"), ours("mega_interface"),
                    id("ae2", "molecular_assembler"), ours("mega_molecular_assembler"),
                    id("extendedae", "ex_pattern_provider"), ours("mega_extended_pattern_provider"),
                    id("extendedae", "ex_interface"), ours("mega_extended_interface"),
                    id("extendedae", "oversize_interface"), ours("mega_oversize_interface"),
                    id("extendedae", "ex_molecular_assembler"), ours("mega_extended_molecular_assembler"),
                    id("advanced_ae", "small_adv_pattern_provider"), ours("mega_advanced_pattern_provider"),
                    id("advanced_ae", "adv_pattern_provider"), ours("mega_extended_advanced_pattern_provider"),
                    ours("advanced_inscriber"), ours("mega_advanced_inscriber"),
                    ours("extended_inscriber"), ours("mega_extended_inscriber"),
                    ours("crystal_growth_chamber"), ours("mega_crystal_growth_chamber")),
            Map.of(id("ae2", "cable_pattern_provider"), ours("cable_mega_pattern_provider"),
                    id("ae2", "cable_interface"), ours("cable_mega_interface"),
                    id("extendedae", "ex_pattern_provider_part"), ours("cable_mega_extended_pattern_provider"),
                    id("extendedae", "ex_interface_part"), ours("cable_mega_extended_interface"),
                    id("extendedae", "oversize_interface_part"), ours("cable_mega_oversize_interface"),
                    id("advanced_ae", "small_adv_pattern_provider_part"), ours("cable_mega_advanced_pattern_provider"),
                    id("advanced_ae", "adv_pattern_provider_part"), ours("cable_mega_extended_advanced_pattern_provider"))));

    // MEGA Extended's: MEGA's machines to MEGA Extended ones, as ExtendedAE's crystal assembler recipes extend AE2's.
    public static final ItemDefinition<?> MEGA_EXTENDED_PATTERN_PROVIDER_UPGRADE = integrationItem("MEGA Extended Pattern Provider Upgrade", "mega_extended_pattern_provider_upgrade", () -> p -> new MachineUpgradeItem(p,
            upgrades(ours("mega_pattern_provider"), ours("mega_extended_pattern_provider")),
            Map.of(ours("cable_mega_pattern_provider"), ours("cable_mega_extended_pattern_provider"))), Addons.EXTENDEDAE);
    public static final ItemDefinition<?> MEGA_EXTENDED_INTERFACE_UPGRADE = integrationItem("MEGA Extended Interface Upgrade", "mega_extended_interface_upgrade", () -> p -> new MachineUpgradeItem(p,
            upgrades(ours("mega_interface"), ours("mega_extended_interface")),
            Map.of(ours("cable_mega_interface"), ours("cable_mega_extended_interface"))), Addons.EXTENDEDAE);

    public static final ItemDefinition<?> SKY_OSMIUM_INGOT = integrationItem("Sky Osmium Ingot", "sky_osmium_ingot", () -> MaterialItem::new, Item.Properties::fireResistant, Addons.MEKANISM);
    public static final ItemDefinition<?> MEGA_CHEMICAL_CELL_HOUSING = integrationItem("MEGA Chemical Cell Housing", "mega_chemical_cell_housing", () -> MaterialItem::new, Addons.MEKANISM);

    public static final ItemDefinition<?> CHEMICAL_CELL_1M = integrationCell(TIER_1M, "Chemical", Addons.MEKANISM);
    public static final ItemDefinition<?> CHEMICAL_CELL_4M = integrationCell(TIER_4M, "Chemical", Addons.MEKANISM);
    public static final ItemDefinition<?> CHEMICAL_CELL_16M = integrationCell(TIER_16M, "Chemical", Addons.MEKANISM);
    public static final ItemDefinition<?> CHEMICAL_CELL_64M = integrationCell(TIER_64M, "Chemical", Addons.MEKANISM);
    public static final ItemDefinition<?> CHEMICAL_CELL_256M = integrationCell(TIER_256M, "Chemical", Addons.MEKANISM);

    public static final ItemDefinition<?> PORTABLE_CHEMICAL_CELL_1M = integrationPortable(TIER_1M, "Chemical", Addons.MEKANISM);
    public static final ItemDefinition<?> PORTABLE_CHEMICAL_CELL_4M = integrationPortable(TIER_4M, "Chemical", Addons.MEKANISM);
    public static final ItemDefinition<?> PORTABLE_CHEMICAL_CELL_16M = integrationPortable(TIER_16M, "Chemical", Addons.MEKANISM);
    public static final ItemDefinition<?> PORTABLE_CHEMICAL_CELL_64M = integrationPortable(TIER_64M, "Chemical", Addons.MEKANISM);
    public static final ItemDefinition<?> PORTABLE_CHEMICAL_CELL_256M = integrationPortable(TIER_256M, "Chemical", Addons.MEKANISM);

    public static final ItemDefinition<?> RADIOACTIVE_CELL_COMPONENT = integrationItem("MEGA Radioactive Storage Component", "radioactive_cell_component", () -> MaterialItem::new, Addons.MEKANISM);
    @SuppressWarnings("Convert2MethodRef") // A method reference would load MekanismIntegration without Mekanism
    public static final ItemDefinition<?> RADIOACTIVE_CHEMICAL_CELL = integrationItem("MEGA Radioactive Chemical Storage Cell", "radioactive_chemical_cell", () -> MekanismIntegration.radioactiveCell(), Addons.MEKANISM);

    public static final ItemDefinition<?> MEGA_MANA_CELL_HOUSING = integrationItem("MEGA Mana Cell Housing", "mega_mana_cell_housing", () -> MaterialItem::new, Addons.BOTANIA);

    public static final ItemDefinition<?> MANA_CELL_1M = integrationCell(TIER_1M, "Mana", Addons.BOTANIA);
    public static final ItemDefinition<?> MANA_CELL_4M = integrationCell(TIER_4M, "Mana", Addons.BOTANIA);
    public static final ItemDefinition<?> MANA_CELL_16M = integrationCell(TIER_16M, "Mana", Addons.BOTANIA);
    public static final ItemDefinition<?> MANA_CELL_64M = integrationCell(TIER_64M, "Mana", Addons.BOTANIA);
    public static final ItemDefinition<?> MANA_CELL_256M = integrationCell(TIER_256M, "Mana", Addons.BOTANIA);

    public static final ItemDefinition<?> PORTABLE_MANA_CELL_1M = integrationPortable(TIER_1M, "Mana", Addons.BOTANIA);
    public static final ItemDefinition<?> PORTABLE_MANA_CELL_4M = integrationPortable(TIER_4M, "Mana", Addons.BOTANIA);
    public static final ItemDefinition<?> PORTABLE_MANA_CELL_16M = integrationPortable(TIER_16M, "Mana", Addons.BOTANIA);
    public static final ItemDefinition<?> PORTABLE_MANA_CELL_64M = integrationPortable(TIER_64M, "Mana", Addons.BOTANIA);
    public static final ItemDefinition<?> PORTABLE_MANA_CELL_256M = integrationPortable(TIER_256M, "Mana", Addons.BOTANIA);

    public static final ItemDefinition<?> MEGA_SOURCE_CELL_HOUSING = integrationItem("MEGA Source Cell Housing", "mega_source_cell_housing", () -> MaterialItem::new, Addons.ARSENG);

    public static final ItemDefinition<?> SOURCE_CELL_1M = integrationCell(TIER_1M, "Source", Addons.ARSENG);
    public static final ItemDefinition<?> SOURCE_CELL_4M = integrationCell(TIER_4M, "Source", Addons.ARSENG);
    public static final ItemDefinition<?> SOURCE_CELL_16M = integrationCell(TIER_16M, "Source", Addons.ARSENG);
    public static final ItemDefinition<?> SOURCE_CELL_64M = integrationCell(TIER_64M, "Source", Addons.ARSENG);
    public static final ItemDefinition<?> SOURCE_CELL_256M = integrationCell(TIER_256M, "Source", Addons.ARSENG);

    public static final ItemDefinition<?> PORTABLE_SOURCE_CELL_1M = integrationPortable(TIER_1M, "Source", Addons.ARSENG);
    public static final ItemDefinition<?> PORTABLE_SOURCE_CELL_4M = integrationPortable(TIER_4M, "Source", Addons.ARSENG);
    public static final ItemDefinition<?> PORTABLE_SOURCE_CELL_16M = integrationPortable(TIER_16M, "Source", Addons.ARSENG);
    public static final ItemDefinition<?> PORTABLE_SOURCE_CELL_64M = integrationPortable(TIER_64M, "Source", Addons.ARSENG);
    public static final ItemDefinition<?> PORTABLE_SOURCE_CELL_256M = integrationPortable(TIER_256M, "Source", Addons.ARSENG);

    public static final ItemDefinition<?> MEGA_EXPERIENCE_CELL_HOUSING = integrationItem("MEGA Experience Cell Housing", "mega_experience_cell_housing", () -> MaterialItem::new, Addons.APPEX);

    public static final ItemDefinition<?> EXPERIENCE_CELL_1M = integrationCell(TIER_1M, "Experience", Addons.APPEX);
    public static final ItemDefinition<?> EXPERIENCE_CELL_4M = integrationCell(TIER_4M, "Experience", Addons.APPEX);
    public static final ItemDefinition<?> EXPERIENCE_CELL_16M = integrationCell(TIER_16M, "Experience", Addons.APPEX);
    public static final ItemDefinition<?> EXPERIENCE_CELL_64M = integrationCell(TIER_64M, "Experience", Addons.APPEX);
    public static final ItemDefinition<?> EXPERIENCE_CELL_256M = integrationCell(TIER_256M, "Experience", Addons.APPEX);

    public static final ItemDefinition<?> PORTABLE_EXPERIENCE_CELL_1M = integrationPortable(TIER_1M, "Experience", Addons.APPEX);
    public static final ItemDefinition<?> PORTABLE_EXPERIENCE_CELL_4M = integrationPortable(TIER_4M, "Experience", Addons.APPEX);
    public static final ItemDefinition<?> PORTABLE_EXPERIENCE_CELL_16M = integrationPortable(TIER_16M, "Experience", Addons.APPEX);
    public static final ItemDefinition<?> PORTABLE_EXPERIENCE_CELL_64M = integrationPortable(TIER_64M, "Experience", Addons.APPEX);
    public static final ItemDefinition<?> PORTABLE_EXPERIENCE_CELL_256M = integrationPortable(TIER_256M, "Experience", Addons.APPEX);

    public static final ItemDefinition<?> SOUL_CELL_1M = integrationCell(TIER_1M, "Soul", Addons.APPLIEDSOUL);
    public static final ItemDefinition<?> SOUL_CELL_4M = integrationCell(TIER_4M, "Soul", Addons.APPLIEDSOUL);
    public static final ItemDefinition<?> SOUL_CELL_16M = integrationCell(TIER_16M, "Soul", Addons.APPLIEDSOUL);
    public static final ItemDefinition<?> SOUL_CELL_64M = integrationCell(TIER_64M, "Soul", Addons.APPLIEDSOUL);
    public static final ItemDefinition<?> SOUL_CELL_256M = integrationCell(TIER_256M, "Soul", Addons.APPLIEDSOUL);
    public static final ItemDefinition<?> MEGA_SOUL_CELL_HOUSING = integrationItem("MEGA Soul Cell Housing", "mega_soul_cell_housing", () -> MaterialItem::new, Addons.APPLIEDSOUL);
    public static final ItemDefinition<?> MEGA_EMC_INTERFACE = integrationItem("MEGA Transmutation Interface", "cable_mega_emc_interface", () -> MaterialItem::new, Addons.APPLIEDE);
    // spotless:on

    private static StorageTier tier(int index, ItemDefinition<StorageComponentItem> component) {
        int multiplier = (int) Math.pow(4, index - 1);
        return new StorageTier(index, (multiplier / 1024) + "m", 1024 * multiplier, 0.5 * index, component::asItem);
    }

    private static ItemDefinition<StorageComponentItem> component(int mb) {
        return item(
                mb + "M MEGA Storage Component",
                "cell_component_" + mb + "m",
                p -> new StorageComponentItem(p, mb * 1024));
    }

    private static ItemDefinition<BasicStorageCell> itemCell(StorageTier tier) {
        var cell = item(
                tier.namePrefix().toUpperCase() + " MEGA Item Storage Cell",
                "item_storage_cell_" + tier.namePrefix(),
                p -> new BasicStorageCell(
                        p.stacksTo(1),
                        tier.idleDrain(),
                        tier.bytes() / 1024,
                        tier.bytes() / 128,
                        63,
                        AEKeyType.items()));
        CELLS.add(new CellDefinition(cell, tier, "item", false));
        return cell;
    }

    private static ItemDefinition<BasicStorageCell> fluidCell(StorageTier tier) {
        var cell = item(
                tier.namePrefix().toUpperCase() + " MEGA Fluid Storage Cell",
                "fluid_storage_cell_" + tier.namePrefix(),
                p -> new BasicStorageCell(
                        p.stacksTo(1),
                        tier.idleDrain(),
                        tier.bytes() / 1024,
                        tier.bytes() / 128,
                        18,
                        AEKeyType.fluids()));
        CELLS.add(new CellDefinition(cell, tier, "fluid", false));
        return cell;
    }

    private static ItemDefinition<?> integrationCell(StorageTier tier, String type, Addons addon) {
        var cell = integrationItem(
                tier.namePrefix().toUpperCase() + " MEGA " + type + " Storage Cell",
                type.toLowerCase() + "_storage_cell_" + tier.namePrefix(),
                () -> addon.getHelper().createCell(tier),
                props -> props.stacksTo(1),
                addon);
        CELLS.add(new CellDefinition(cell, tier, type.toLowerCase(), false));
        return cell;
    }

    private static ItemDefinition<MEGAPortableCell> itemPortable(StorageTier tier) {
        var cell = item(
                tier.namePrefix().toUpperCase() + " Portable Item Cell",
                "portable_item_cell_" + tier.namePrefix(),
                p -> new MEGAPortableCell(p, tier, AEKeyType.items(), MEStorageMenu.PORTABLE_ITEM_CELL_TYPE, 0x80caff));
        CELLS.add(new CellDefinition(cell, tier, "item", true));
        return cell;
    }

    private static ItemDefinition<MEGAPortableCell> fluidPortable(StorageTier tier) {
        var cell = item(
                tier.namePrefix().toUpperCase() + " Portable Fluid Cell",
                "portable_fluid_cell_" + tier.namePrefix(),
                p -> new MEGAPortableCell(
                        p, tier, AEKeyType.fluids(), MEStorageMenu.PORTABLE_FLUID_CELL_TYPE, 0x80caff));
        CELLS.add(new CellDefinition(cell, tier, "fluid", true));
        return cell;
    }

    private static ItemDefinition<?> integrationPortable(StorageTier tier, String type, Addons addon) {
        var cell = integrationItem(
                tier.namePrefix().toUpperCase() + " Portable " + type + " Cell",
                "portable_" + type.toLowerCase() + "_cell_" + tier.namePrefix(),
                () -> addon.getHelper().createPortable(tier),
                props -> props.stacksTo(1),
                addon);
        CELLS.add(new CellDefinition(cell, tier, type.toLowerCase(), true));
        return cell;
    }

    private static <T extends IPart> ItemDefinition<PartItem<T>> part(
            String englishName, String id, Class<T> partClass, Function<IPartItem<T>, T> factory) {
        return item(englishName, id, p -> new PartItem<>(p, partClass, factory));
    }

    private static <T extends Item> ItemDefinition<T> item(
            String englishName, String id, Function<Item.Properties, T> factory) {
        var definition = new ItemDefinition<>(englishName, DR.registerItem(id, factory));
        ITEMS.add(definition);
        return definition;
    }

    private static ItemDefinition<?> integrationItem(
            String englishName,
            String id,
            Supplier<Function<Item.Properties, Item>> factory,
            Function<Item.Properties, Item.Properties> propsCustomizer,
            Addons addon) {
        var definition = item(
                englishName,
                id,
                p -> addon.isLoaded()
                        ? factory.get().apply(propsCustomizer.apply(p))
                        : new DummyIntegrationItem(propsCustomizer.apply(p), addon));
        ITEM_ADDONS.put(definition, addon);
        return definition;
    }

    private static ItemDefinition<?> integrationItem(
            String englishName, String id, Supplier<Function<Item.Properties, Item>> factory, Addons addon) {
        return integrationItem(englishName, id, factory, p -> p, addon);
    }

    private static Identifier id(String namespace, String path) {
        return Identifier.fromNamespaceAndPath(namespace, path);
    }

    private static Identifier ours(String path) {
        return MachineUpgrade.ours(path);
    }

    private static Map<Identifier, Identifier> upgrades(Identifier... fromTo) {
        return MachineUpgrade.upgrades(fromTo);
    }

    public record CellDefinition(ItemDefinition<?> item, StorageTier tier, String keyType, boolean portable) {}
}
