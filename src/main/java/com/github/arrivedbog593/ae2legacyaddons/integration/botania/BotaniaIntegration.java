package com.github.arrivedbog593.ae2legacyaddons.integration.botania;

import appeng.api.AECapabilities;
import appeng.api.behaviors.ContainerItemStrategy;
import appeng.api.behaviors.GenericSlotCapacities;
import appeng.api.features.P2PTunnelAttunement;
import appeng.api.parts.RegisterPartCapabilitiesEvent;
import appeng.api.stacks.AEKeyTypes;
import appeng.api.storage.StorageCells;
import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.AEItems;
import appeng.core.localization.GuiText;
import appeng.items.materials.MaterialItem;
import appeng.items.parts.PartItem;
import appeng.items.storage.StorageTier;
import appeng.parts.automation.StackWorldBehaviors;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppBotItems;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppBotMenus;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGAItems;
import com.github.arrivedbog593.ae2legacyaddons.integration.IntegrationHelper;
import com.github.arrivedbog593.ae2legacyaddons.item.cell.MEGAPortableCell;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import velrondevs.botania.api.BotaniaCapabilities;
import velrondevs.botania.common.block.block_entity.mana.ManaPoolBlockEntity;
import velrondevs.botania.common.integration.corporea.CorporeaNodeDetectors;
import velrondevs.botania.registry.BotaniaBlocks;
import velrondevs.botania.registry.BotaniaBlockEntities;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Mana in the ME network: our counterpart of Applied Botanics, written against Botania Revived's API. Only touched with
 * Botania loaded ({@code Addons.BOTANIA.isLoaded()}).
 *
 * <ul>
 * <li>Mana is a key type ({@link ManaKeyType}) that import, export and storage buses, interfaces, pattern providers and
 * terminals handle; Botania's mana items fill and empty in terminals.</li>
 * <li>Blocks with an AE2 generic inventory (interfaces, pattern providers) take and give mana as a pool: spreaders
 * shoot into them, sparks attach on top.</li>
 * <li>Items: Applied Botanics' cells, portable cells and mana P2P tunnel ({@link AppBotItems}), MEGA's mana cells;
 * portable mana cells are mana items to Botania.</li>
 * <li>The Fluix Mana Pool ({@link FluixManaPoolBlockEntity}): a Mana Pool holding the network's mana.</li>
 * <li>Corporea sparks on ME storage reach the network's items ({@link MECorporeaNode}).</li>
 * <li>Ours: a pattern provider next to the Terrestrial Agglomeration Plate or the Runic Altar sends it its recipe's
 * items and mana ({@link ManaCraftingTarget}).</li>
 * </ul>
 */
@SuppressWarnings("UnstableApiUsage") // AE2's storage behaviours API is marked experimental
public final class BotaniaIntegration implements IntegrationHelper {
    /**
     * How much mana an interface's or pattern provider's slot holds: a Mana Pool. Applied Botanics had a diluted pool
     * (10,000), but Botania Revived's sparks move mana in batches of 20,000 a second, each capped by what the source
     * holds, so one such slot gave half a pool's rate. Ours: one configured slot is enough.
     */
    private static final long SLOT_CAPACITY = ManaPoolBlockEntity.MAX_MANA;

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(BotaniaIntegration::registerKeyType);
        modEventBus.addListener(EventPriority.LOWEST, BotaniaIntegration::registerCapabilities);
        modEventBus.addListener(BotaniaIntegration::registerPartCapabilities);
        modEventBus.addListener(BotaniaIntegration::commonSetup);
        AppBotBlockEntities.DR.register(modEventBus);
        ManaCraftingTarget.ATTACHMENTS.register(modEventBus);

        StackWorldBehaviors.registerImportStrategy(ManaKeyType.TYPE, ManaImportStrategy::new);
        StackWorldBehaviors.registerExportStrategy(ManaKeyType.TYPE, ManaExportStrategy::new);
        StackWorldBehaviors.registerExternalStorageStrategy(ManaKeyType.TYPE, ManaExternalStorageStrategy::new);
        ContainerItemStrategy.register(ManaKeyType.TYPE, ManaKey.class, new ManaContainerItemStrategy());
        GenericSlotCapacities.register(ManaKeyType.TYPE, SLOT_CAPACITY);
    }

    // Item factories, for the item definitions (which must not refer to Botania classes themselves).

    public static Function<Item.Properties, Item> material() {
        return MaterialItem::new;
    }

    public static Function<Item.Properties, Item> cell(StorageTier tier) {
        return p -> new ManaStorageCellItem(p, tier);
    }

    public static Function<Item.Properties, Item> portableCell(StorageTier tier) {
        return p -> new ManaPortableCellItem(p, tier, AppBotMenus.PORTABLE_MANA_CELL);
    }

    public static Function<Item.Properties, Item> p2pTunnel() {
        return p -> new PartItem<>(p, ManaP2PTunnelPart.class, ManaP2PTunnelPart::new);
    }

    public static Function<Item.Properties, Item> creativeCell() {
        return CreativeManaCellItem::new;
    }

    public static Block fluixManaPool(BlockBehaviour.Properties properties) {
        return new FluixManaPoolBlock(properties);
    }

    // Botania's pools are made of livingrock.
    public static BlockBehaviour.Properties poolProperties() {
        return BlockBehaviour.Properties.ofFullCopy(BotaniaBlocks.livingrock);
    }

    // MEGA's 1M-256M mana cells.

    @Override
    public Function<Item.Properties, Item> createCell(StorageTier tier) {
        return cell(tier);
    }

    // One type costing one byte, as the 1k-256k ones, and only the bytes in its tooltip.
    @Override
    public Function<Item.Properties, Item> createPortable(StorageTier tier) {
        return p -> new MEGAPortableCell(
                p, tier, ManaKeyType.TYPE, 1, AppBotMenus.PORTABLE_MANA_CELL, ManaPortableCellItem.COLOR) {
            @Override
            public int getBytesPerType(ItemStack cellItem) {
                return ManaStorageCellItem.BYTES_PER_TYPE;
            }

            @Override
            public void addCellInformationToTooltip(ItemStack stack, Consumer<Component> lines) {
                ManaCellTooltips.addBytesUsed(stack, lines);
            }
        };
    }

    // Called by MEGACells' upgrade setup, on the main thread. One kind of mana: no inverter or distribution card.
    @Override
    public void initUpgrades() {
        var storageCellGroup = GuiText.StorageCells.getTranslationKey();
        var portableCellGroup = GuiText.PortableCells.getTranslationKey();

        for (var cell : MEGAItems.getTieredCells()) {
            if (cell.keyType().equals("mana")) {
                addCellUpgrades(cell.item(), cell.portable(), cell.portable() ? portableCellGroup : storageCellGroup);
            }
        }
        for (var cell : AppBotItems.getCells()) {
            addCellUpgrades(cell.item(), cell.portable(), cell.portable() ? portableCellGroup : storageCellGroup);
        }
    }

    private static void addCellUpgrades(ItemLike cell, boolean portable, String group) {
        Upgrades.add(AEItems.VOID_CARD, cell, 1, group);
        if (portable) {
            Upgrades.add(AEItems.ENERGY_CARD, cell, 2, group);
            Upgrades.add(MEGAItems.GREATER_ENERGY_CARD, cell, 2, group);
        }
    }

    // Key types have to be known before AE2 loads anything that stores keys.
    private static void registerKeyType(RegisterEvent event) {
        if (event.getRegistryKey().equals(Registries.BLOCK)) {
            AEKeyTypes.register(ManaKeyType.TYPE);
        }
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // Attuned by right-clicking a P2P tunnel with a petal, as in Applied Botanics (the
            // p2p_attunements/mana_p2p_tunnel tag).
            P2PTunnelAttunement.registerAttunementTag(AppBotItems.MANA_P2P_TUNNEL);
            // Corporea sparks on ME storage reach the network.
            CorporeaNodeDetectors.register(MECorporeaNode::find);
            StorageCells.addCellHandler(CreativeManaCellItem.HANDLER);
        });
    }

    private static void registerPartCapabilities(RegisterPartCapabilitiesEvent event) {
        event.register(
                BotaniaCapabilities.MANA_RECEIVER, (part, _) -> part.getExposedApi(), ManaP2PTunnelPart.class);
        event.register(
                BotaniaCapabilities.SPARK_ATTACHABLE, (part, _) -> part.getSparkAttachable(), ManaP2PTunnelPart.class);
    }

    // Lowest priority: after AE2, MEGA and other add-ons have given their blocks a generic inventory.
    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        for (var block : BuiltInRegistries.BLOCK) {
            if (event.isBlockRegistered(AECapabilities.GENERIC_INTERNAL_INV, block)) {
                registerGenericInventoryAdapter(event, block);
            }
        }

        // Ours: a pattern provider sends the plate and the Runic Altar their recipe's items and mana.
        event.registerBlockEntity(
                AECapabilities.ME_STORAGE,
                BotaniaBlockEntities.TERRA_PLATE,
                (plate, _) -> ManaCraftingTarget.plate(plate));
        event.registerBlockEntity(
                AECapabilities.ME_STORAGE,
                BotaniaBlockEntities.RUNE_ALTAR,
                (altar, _) -> ManaCraftingTarget.altar(altar));
        // Ours: and Mana Pools their infusions' items (and mana, if the pattern holds it).
        event.registerBlockEntity(
                AECapabilities.ME_STORAGE, BotaniaBlockEntities.POOL, (pool, _) -> ManaCraftingTarget.pool(pool));

        // The Fluix Mana Pool: an ME network node, and to Botania a pool (Botania gives these only to its own blocks).
        var fluixPool = AppBotBlockEntities.FLUIX_MANA_POOL.get();
        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST, fluixPool, (pool, _) -> pool);
        event.registerBlockEntity(BotaniaCapabilities.MANA_RECEIVER, fluixPool, (pool, _) -> pool);
        event.registerBlockEntity(BotaniaCapabilities.SPARK_ATTACHABLE, fluixPool, (pool, _) -> pool);
        event.registerBlockEntity(BotaniaCapabilities.WANDABLE, fluixPool, (pool, _) -> pool);
        event.registerBlockEntity(AECapabilities.ME_STORAGE, fluixPool, (pool, _) -> ManaCraftingTarget.pool(pool));

        // Portable mana cells, ours and MEGA's, are mana items.
        for (var cell : AppBotItems.getCells()) {
            if (cell.portable()) {
                registerManaItem(event, cell.item());
            }
        }
        for (var cell : MEGAItems.getTieredCells()) {
            if (cell.portable() && cell.keyType().equals("mana")) {
                registerManaItem(event, cell.item());
            }
        }
    }

    private static void registerGenericInventoryAdapter(RegisterCapabilitiesEvent event, Block block) {
        event.registerBlock(
                BotaniaCapabilities.MANA_RECEIVER,
                (level, pos, state, blockEntity, side) -> {
                    var inventory =
                            level.getCapability(AECapabilities.GENERIC_INTERNAL_INV, pos, state, blockEntity, side);
                    return inventory != null ? new GenericStackManaReceiver(inventory, level, pos) : null;
                },
                block);
        // A spark sits on top: it reaches the inventory from that face.
        event.registerBlock(
                BotaniaCapabilities.SPARK_ATTACHABLE,
                (level, pos, state, blockEntity, _) -> {
                    var inventory = level.getCapability(
                            AECapabilities.GENERIC_INTERNAL_INV, pos, state, blockEntity, Direction.UP);
                    return inventory != null ? new GenericStackManaReceiver(inventory, level, pos) : null;
                },
                block);
    }

    private static void registerManaItem(RegisterCapabilitiesEvent event, ItemLike item) {
        event.registerItem(BotaniaCapabilities.MANA_ITEM, (stack, _) -> PortableCellManaItem.of(stack), item);
    }
}
