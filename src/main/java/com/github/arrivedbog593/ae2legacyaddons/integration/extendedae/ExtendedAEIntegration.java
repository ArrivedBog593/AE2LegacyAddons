package com.github.arrivedbog593.ae2legacyaddons.integration.extendedae;

import appeng.api.AECapabilities;
import appeng.api.parts.RegisterPartCapabilitiesEvent;
import appeng.api.upgrades.Upgrades;
import appeng.blockentity.AEBaseInvBlockEntity;
import appeng.blockentity.misc.InterfaceBlockEntity;
import appeng.core.definitions.AEItems;
import appeng.core.localization.GuiText;
import appeng.helpers.InterfaceLogic;
import appeng.parts.misc.InterfacePart;
import com.github.arrivedbog593.ae2legacyaddons.block.entity.MultiInscriberBlockEntity;
import com.github.arrivedbog593.ae2legacyaddons.definition.AE2ThingsBlockEntities;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGABlocks;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGAItems;
import com.github.arrivedbog593.ae2legacyaddons.integration.IntegrationHelper;
import com.github.arrivedbog593.ae2legacyaddons.misc.OversizeInventory;
import com.glodblock.github.extendedae.config.EAEConfig;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import java.util.List;

/**
 * MEGA Extended: the MEGA Extended Pattern Provider, the MEGA Extended and MEGA Oversize Interfaces (blocks and parts),
 * the MEGA Extended Molecular Assembler and the MEGA Extended Inscriber. Their size follows the rule "MEGA's multiplier
 * times ExtendedAE's", for each thing either multiplies: AE2's 9 pattern or interface slots become 18 in MEGA (x2) and
 * 36 in ExtendedAE (x4), so 72 here; AE2's assembler runs 1 job, MEGA's 4, ExtendedAE's 8, so 32 here; AE2's inscriber
 * runs 1 job, MEGA's 4, ExtendedAE's 4, so 16 here; an oversize interface's slots hold 16 times as much in ExtendedAE
 * (its config) and MEGA leaves that alone, so 16 times here too. Also ExtendedAE 1.21.1's Extended Inscriber, which its
 * 26.1 port dropped. Only touched with ExtendedAE loaded ({@code Addons.EXTENDEDAE.isLoaded()}).
 */
@SuppressWarnings("UnstableApiUsage") // AE2's part capability API is marked experimental
public final class ExtendedAEIntegration implements IntegrationHelper {
    public static final int PATTERN_SLOTS = 72;
    public static final int INTERFACE_SLOTS = 72;
    public static final int ASSEMBLER_JOBS = 32;

    private static final int SPEED_CARD_SLOTS = 5;

    public static void init(IEventBus modEventBus) {
        ExtendedAEBlockEntities.DR.register(modEventBus);
        ExtendedAEMenus.DR.register(modEventBus);
        modEventBus.addListener(ExtendedAEIntegration::registerCapabilities);
        modEventBus.addListener(ExtendedAEIntegration::registerPartCapabilities);
    }

    /**
     * Makes an interface's slots (config and storage) hold as much as ExtendedAE's Oversize Interface's: its
     * {@code device.oversize_interface_multiplier} (16 by default, or the one set for the key type) times the usual.
     */
    public static void makeOversize(InterfaceLogic logic) {
        for (var inventory : List.of(logic.getConfig(), logic.getStorage())) {
            ((OversizeInventory) inventory).ae2legacyaddons$setSlotMultiplier(EAEConfig::getOversizeMultiplier);
        }
    }

    // Called by MEGACells' upgrade setup, on the main thread. The same cards as MEGA's blocks.
    @Override
    public void initUpgrades() {
        var interfaceGroup = GuiText.Interface.getTranslationKey();
        for (var machine : List.of(MEGABlocks.MEGA_EXTENDED_INTERFACE, MEGAItems.MEGA_EXTENDED_INTERFACE,
                MEGABlocks.MEGA_OVERSIZE_INTERFACE, MEGAItems.MEGA_OVERSIZE_INTERFACE)) {
            Upgrades.add(AEItems.CRAFTING_CARD, machine, 1, interfaceGroup);
            Upgrades.add(AEItems.FUZZY_CARD, machine, 1, interfaceGroup);
        }
        Upgrades.add(AEItems.SPEED_CARD, MEGABlocks.MEGA_EXTENDED_MOLECULAR_ASSEMBLER, SPEED_CARD_SLOTS);
        var inscriberCards = MultiInscriberBlockEntity.Speed.STANDARD.speedCards();
        Upgrades.add(AEItems.SPEED_CARD, MEGABlocks.EXTENDED_INSCRIBER, inscriberCards);
        Upgrades.add(AEItems.SPEED_CARD, MEGABlocks.MEGA_EXTENDED_INSCRIBER, inscriberCards);
        Upgrades.add(
                AEItems.SPEED_CARD,
                MEGABlocks.MEGA_ADVANCED_EXTENDED_INSCRIBER,
                MultiInscriberBlockEntity.Speed.FAST.speedCards());
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        registerInterface(event, ExtendedAEBlockEntities.MEGA_EXTENDED_INTERFACE.get());
        registerInterface(event, ExtendedAEBlockEntities.MEGA_OVERSIZE_INTERFACE.get());

        var providerType = ExtendedAEBlockEntities.MEGA_EXTENDED_PATTERN_PROVIDER.get();
        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST, providerType, (be, _) -> be);
        event.registerBlockEntity(
                AECapabilities.GENERIC_INTERNAL_INV, providerType, (be, _) -> be.getLogic().getReturnInv());

        // As for MEGA's assembler: pattern providers find it through the crafting machine capability, pipes take the
        // outputs through the item one.
        var assemblerType = ExtendedAEBlockEntities.MEGA_EXTENDED_MOLECULAR_ASSEMBLER.get();
        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST, assemblerType, (be, _) -> be);
        event.registerBlockEntity(AECapabilities.CRAFTING_MACHINE, assemblerType, (be, _) -> be);
        event.registerBlockEntity(
                Capabilities.Item.BLOCK, assemblerType, AEBaseInvBlockEntity::getExposedItemHandler);

        for (var inscriber : List.of(
                ExtendedAEBlockEntities.EXTENDED_INSCRIBER.get(),
                ExtendedAEBlockEntities.MEGA_EXTENDED_INSCRIBER.get(),
                ExtendedAEBlockEntities.MEGA_ADVANCED_EXTENDED_INSCRIBER.get())) {
            AE2ThingsBlockEntities.registerMachine(event, inscriber);
            AE2ThingsBlockEntities.registerInscriber(event, inscriber);
        }
    }

    private static <T extends InterfaceBlockEntity> void registerInterface(
            RegisterCapabilitiesEvent event, BlockEntityType<T> type) {
        event.registerBlockEntity(AECapabilities.IN_WORLD_GRID_NODE_HOST, type, (be, _) -> be);
        event.registerBlockEntity(
                AECapabilities.GENERIC_INTERNAL_INV, type, (be, _) -> be.getInterfaceLogic().getStorage());
        event.registerBlockEntity(AECapabilities.ME_STORAGE, type, (be, _) -> be.getInterfaceLogic().getInventory());
    }

    // AE2 looks part capabilities up by the part's exact class: each class needs its own.
    private static void registerPartCapabilities(RegisterPartCapabilitiesEvent event) {
        registerInterfacePart(event, MEGAExtendedInterfacePart.class);
        registerInterfacePart(event, MEGAOversizeInterfacePart.class);
        event.register(
                AECapabilities.GENERIC_INTERNAL_INV,
                (part, _) -> part.getLogic().getReturnInv(),
                MEGAExtendedPatternProviderPart.class);
    }

    private static <P extends InterfacePart> void registerInterfacePart(
            RegisterPartCapabilitiesEvent event, Class<P> partClass) {
        event.register(
                AECapabilities.GENERIC_INTERNAL_INV, (part, _) -> part.getInterfaceLogic().getStorage(), partClass);
        event.register(AECapabilities.ME_STORAGE, (part, _) -> part.getInterfaceLogic().getInventory(), partClass);
    }
}
