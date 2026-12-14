package com.github.arrivedbog593.ae2legacyaddons.integration.mekanism;

import appeng.api.AECapabilities;
import appeng.api.behaviors.ContainerItemStrategy;
import appeng.api.behaviors.GenericSlotCapacities;
import appeng.api.features.HotkeyAction;
import appeng.api.features.P2PTunnelAttunement;
import appeng.api.networking.GridHelper;
import appeng.api.parts.RegisterPartCapabilitiesEvent;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import appeng.api.stacks.AEKeyTypes;
import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.AEItems;
import appeng.core.localization.GuiText;
import appeng.hotkeys.HotkeyActions;
import appeng.items.materials.MaterialItem;
import appeng.items.parts.PartItem;
import appeng.items.storage.StorageTier;
import appeng.items.tools.powered.AbstractPortableCell;
import appeng.parts.automation.StackWorldBehaviors;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppMekItems;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppMekMenus;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGAItems;
import com.github.arrivedbog593.ae2legacyaddons.integration.IntegrationHelper;
import com.github.arrivedbog593.ae2legacyaddons.item.cell.MEGAPortableCell;
import mekanism.api.MekanismAPI;
import mekanism.api.inventory.qio.IQIOComponent;
import mekanism.api.security.ISecurityObject;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.function.Function;

/**
 * Chemicals in the ME network: our counterpart of Applied Mekanistics, written against Modern Mekanism's API (the
 * 1.21.1 chemical API). Only touched with a supported Mekanism loaded ({@code Addons.MEKANISM.isLoaded()}): every
 * class in this package but {@link MekanismApiCheck} and {@link ChemicalHooks} refers to Mekanism.
 *
 * <ul>
 * <li>Chemicals are a key type ({@link ChemicalKeyType}) that import, export and storage buses, interfaces, pattern
 * providers and terminals handle.</li>
 * <li>Blocks with an AE2 generic inventory (interfaces, pattern providers) expose it to Mekanism as a chemical
 * handler.</li>
 * <li>Items: Applied Mekanistics' cells, portable cells and P2P tunnel ({@link AppMekItems}), MEGA's chemical and
 * radioactive cells, chemical Hard Drives.</li>
 * <li>A storage bus on the front of a QIO Dashboard reaches its QIO frequency.</li>
 * </ul>
 */
@SuppressWarnings("UnstableApiUsage") // AE2's storage behaviours API is marked experimental
public final class MekanismIntegration implements IntegrationHelper {
    private static final Identifier QIO_DASHBOARD =
            Identifier.fromNamespaceAndPath(MekanismAPI.MEKANISM_MODID, "qio_dashboard");

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(MekanismIntegration::registerKeyType);
        modEventBus.addListener(EventPriority.LOWEST, MekanismIntegration::registerCapabilities);
        modEventBus.addListener(MekanismIntegration::registerPartCapabilities);
        modEventBus.addListener(MekanismIntegration::commonSetup);

        StackWorldBehaviors.registerImportStrategy(ChemicalKeyType.TYPE, ChemicalImportStrategy::new);
        StackWorldBehaviors.registerExportStrategy(ChemicalKeyType.TYPE, ChemicalExportStrategy::new);
        StackWorldBehaviors.registerExternalStorageStrategy(
                ChemicalKeyType.TYPE, ChemicalExternalStorageStrategy::new);
        ContainerItemStrategy.register(ChemicalKeyType.TYPE, ChemicalKey.class, new ChemicalContainerItemStrategy());
        // A chemical slot of an interface or pattern provider holds as much as a fluid one.
        GenericSlotCapacities.register(
                ChemicalKeyType.TYPE, GenericSlotCapacities.getMap().get(AEKeyType.fluids()));
    }

    public static AEKeyType keyType() {
        return ChemicalKeyType.TYPE;
    }

    /** Whether the key is a radioactive chemical: one that must never be voided, nor go into ordinary cells. */
    public static boolean isRadioactive(AEKey key) {
        return key instanceof ChemicalKey && ChemicalStorageCellItem.isRefused(key);
    }

    // Item factories, for the item definitions (which must not refer to Mekanism classes themselves).

    public static Function<Item.Properties, Item> material() {
        return MaterialItem::new;
    }

    public static Function<Item.Properties, Item> cell(StorageTier tier) {
        return p -> new ChemicalStorageCellItem(p, tier);
    }

    public static Function<Item.Properties, Item> portableCell(StorageTier tier) {
        return p -> new ChemicalPortableCellItem(p, tier, AppMekMenus.PORTABLE_CHEMICAL_CELL);
    }

    public static Function<Item.Properties, Item> p2pTunnel() {
        return p -> new PartItem<>(p, ChemicalP2PTunnelPart.class, ChemicalP2PTunnelPart::new);
    }

    public static Function<Item.Properties, Item> radioactiveCell() {
        return RadioactiveCellItem::new;
    }

    public static Function<Item.Properties, Item> hardDrive(StorageTier tier) {
        return p -> new ChemicalHardDriveItem(p, tier);
    }

    // MEGA's 1M-256M chemical cells.

    @Override
    public Function<Item.Properties, Item> createCell(StorageTier tier) {
        return cell(tier);
    }

    @Override
    public Function<Item.Properties, Item> createPortable(StorageTier tier) {
        return p -> new MEGAPortableCell(p, tier, ChemicalKeyType.TYPE, AppMekMenus.PORTABLE_CHEMICAL_CELL, 0x80caff) {
            @Override
            public boolean isBlackListed(ItemStack cellItem, AEKey requestedAddition) {
                return ChemicalStorageCellItem.isRefused(requestedAddition);
            }
        };
    }

    // Called by MEGACells' upgrade setup, on the main thread.
    @Override
    public void initUpgrades() {
        var storageCellGroup = GuiText.StorageCells.getTranslationKey();
        var portableCellGroup = GuiText.PortableCells.getTranslationKey();

        for (var cell : MEGAItems.getTieredCells()) {
            if (cell.keyType().equals("chemical")) {
                addCellUpgrades(cell.item(), cell.portable(), cell.portable() ? portableCellGroup : storageCellGroup);
            }
        }
        for (var cell : AppMekItems.getCells()) {
            addCellUpgrades(cell.item(), cell.portable(), cell.portable() ? portableCellGroup : storageCellGroup);
        }
    }

    private static void addCellUpgrades(ItemLike cell, boolean portable, String group) {
        Upgrades.add(AEItems.INVERTER_CARD, cell, 1, group);
        Upgrades.add(AEItems.EQUAL_DISTRIBUTION_CARD, cell, 1, group);
        Upgrades.add(AEItems.VOID_CARD, cell, 1, group);
        if (portable) {
            Upgrades.add(AEItems.ENERGY_CARD, cell, 2, group);
            Upgrades.add(MEGAItems.GREATER_ENERGY_CARD, cell, 2, group);
        }
    }

    // Key types have to be known before AE2 loads anything that stores keys.
    private static void registerKeyType(RegisterEvent event) {
        if (event.getRegistryKey().equals(Registries.BLOCK)) {
            AEKeyTypes.register(ChemicalKeyType.TYPE);
        }
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            P2PTunnelAttunement.registerAttunementTag(AppMekItems.CHEMICAL_P2P_TUNNEL);

            // Like MEGA's portable chemical cells: opened with the portable fluid cell's key.
            for (var cell : AppMekItems.getCells()) {
                if (cell.item().asItem() instanceof AbstractPortableCell portable) {
                    HotkeyActions.register(portable, portable::openFromInventory, HotkeyAction.PORTABLE_FLUID_CELL);
                }
            }
        });
    }

    private static void registerPartCapabilities(RegisterPartCapabilitiesEvent event) {
        event.register(
                ChemicalCapabilities.BLOCK, (part, _) -> part.getExposedApi(), ChemicalP2PTunnelPart.class);
    }

    // Lowest priority: after AE2, MEGA and other add-ons have given their blocks a generic inventory.
    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (var block : BuiltInRegistries.BLOCK) {
            if (event.isBlockRegistered(AECapabilities.GENERIC_INTERNAL_INV, block)) {
                registerGenericInventoryAdapter(event, block);
            }
        }

        BuiltInRegistries.BLOCK.getOptional(QIO_DASHBOARD).ifPresent(dashboard -> registerQioStorage(event, dashboard));
    }

    private static void registerGenericInventoryAdapter(RegisterCapabilitiesEvent event, Block block) {
        event.registerBlock(
                ChemicalCapabilities.BLOCK,
                (level, pos, state, blockEntity, side) -> {
                    var inventory =
                            level.getCapability(AECapabilities.GENERIC_INTERNAL_INV, pos, state, blockEntity, side);
                    return inventory != null ? new GenericStackChemicalHandler(inventory) : null;
                },
                block);
    }

    // A storage bus asks for the dashboard's ME storage from the side it faces.
    private static void registerQioStorage(RegisterCapabilitiesEvent event, Block dashboard) {
        event.registerBlock(
                AECapabilities.ME_STORAGE,
                (level, pos, _, blockEntity, side) -> {
                    if (side == null || !(blockEntity instanceof IQIOComponent)
                            || !(blockEntity instanceof ISecurityObject)) {
                        return null;
                    }

                    // The node of whatever asks from that side, to know who placed it.
                    var host = GridHelper.getNodeHost(level, pos.relative(side));
                    if (host == null) {
                        return null;
                    }
                    var node = host.getGridNode(side.getOpposite());
                    if (node == null) {
                        node = host.getGridNode(null);
                    }
                    if (node == null) {
                        return null;
                    }

                    var adapter = qioAdapter(blockEntity, side, node.getOwningPlayerProfileId());
                    return adapter.getFrequency() != null ? adapter : null;
                },
                dashboard);
    }

    @SuppressWarnings({"unchecked", "rawtypes"}) // Checked above: the dashboard is all three
    private static QioStorageAdapter<?> qioAdapter(BlockEntity dashboard, Direction side, @Nullable UUID owner) {
        return new QioStorageAdapter(dashboard, side, owner);
    }
}
