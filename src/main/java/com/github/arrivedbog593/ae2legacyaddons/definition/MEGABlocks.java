package com.github.arrivedbog593.ae2legacyaddons.definition;

import appeng.block.AEBaseBlock;
import appeng.block.AEBaseBlockItem;
import appeng.block.crafting.CraftingBlockItem;
import appeng.block.crafting.CraftingMonitorBlock;
import appeng.block.crafting.CraftingUnitBlock;
import appeng.block.networking.EnergyCellBlock;
import appeng.block.networking.EnergyCellBlockItem;
import appeng.core.definitions.BlockDefinition;
import appeng.core.definitions.ItemDefinition;
import appeng.decorative.AEDecorativeBlock;
import com.github.arrivedbog593.ae2legacyaddons.MEGACells;
import com.github.arrivedbog593.ae2legacyaddons.block.MEGACraftingUnitType;
import com.github.arrivedbog593.ae2legacyaddons.block.MEGAInterfaceBlock;
import com.github.arrivedbog593.ae2legacyaddons.block.MEGAMolecularAssemblerBlock;
import com.github.arrivedbog593.ae2legacyaddons.block.MEGAPatternProviderBlock;
import com.github.arrivedbog593.ae2legacyaddons.block.MultiInscriberBlock;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import com.github.arrivedbog593.ae2legacyaddons.integration.DummyIntegrationBlock;
import com.github.arrivedbog593.ae2legacyaddons.integration.advancedae.AdvancedAEIntegration;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;

public final class MEGABlocks {
    public static final DeferredRegister.Blocks DR = DeferredRegister.createBlocks(MEGACells.MODID);

    private static final List<BlockDefinition<?>> BLOCKS = new ArrayList<>();
    // The add-on each integration block belongs to (for the creative tabs).
    private static final Map<BlockDefinition<?>, Addons> BLOCK_ADDONS = new HashMap<>();

    public static List<BlockDefinition<?>> getBlocks() {
        return Collections.unmodifiableList(BLOCKS);
    }

    /** The add-on an integration block belongs to, or null for MEGA's own blocks. */
    @Nullable
    public static Addons getAddon(BlockDefinition<?> block) {
        return BLOCK_ADDONS.get(block);
    }

    public static final BlockDefinition<AEDecorativeBlock> SKY_STEEL_BLOCK = block(
            "Sky Steel Block",
            "sky_steel_block",
            p -> new AEDecorativeBlock(p.strength(5.0f, 12.0f)
                    .requiresCorrectToolForDrops()
                    .mapColor(MapColor.METAL)
                    .sound(SoundType.METAL)),
            (b, p) -> new AEBaseBlockItem(b, p.fireResistant()));
    public static final BlockDefinition<AEDecorativeBlock> SKY_BRONZE_BLOCK = block(
            "Sky Bronze Block",
            "sky_bronze_block",
            p -> new AEDecorativeBlock(p.strength(3.0f, 12.0f)
                    .requiresCorrectToolForDrops()
                    .mapColor(MapColor.METAL)
                    .sound(SoundType.METAL)),
            (b, p) -> new AEBaseBlockItem(b, p.fireResistant()));
    public static final BlockDefinition<?> SKY_OSMIUM_BLOCK = integrationBlock(
            "Sky Osmium Block",
            "sky_osmium_block",
            p -> p.strength(7.5f, 24.0f)
                    .requiresCorrectToolForDrops()
                    .mapColor(MapColor.METAL)
                    .sound(SoundType.METAL),
            AEDecorativeBlock::new,
            (b, p) -> new AEBaseBlockItem(b, p.fireResistant()),
            DummyIntegrationBlock::new,
            Addons.MEKANISM);

    public static final BlockDefinition<EnergyCellBlock> MEGA_ENERGY_CELL = block(
            "Superdense Energy Cell",
            "mega_energy_cell",
            p -> new EnergyCellBlock(AEBaseBlock.metalProps(p), 12800000, 3200, 12800),
            EnergyCellBlockItem::new);

    public static final BlockDefinition<CraftingUnitBlock> MEGA_CRAFTING_UNIT = block(
            "MEGA Crafting Unit",
            "mega_crafting_unit",
            p -> new CraftingUnitBlock(p, MEGACraftingUnitType.UNIT),
            AEBaseBlockItem::new);
    public static final BlockDefinition<CraftingUnitBlock> CRAFTING_ACCELERATOR = block(
            "MEGA Crafting Co-Processing Unit",
            "mega_crafting_accelerator",
            p -> new CraftingUnitBlock(p, MEGACraftingUnitType.ACCELERATOR),
            (block, props) -> new CraftingBlockItem(block, props) {
                @Override
                public void addCheckedInformation(
                        ItemStack stack, TooltipContext context, Consumer<Component> lines, TooltipFlag flag) {
                    lines.accept(MEGATranslations.AcceleratorThreads.text());
                }
            });
    public static final BlockDefinition<CraftingUnitBlock> CRAFTING_STORAGE_1M = block(
            "1M MEGA Crafting Storage",
            "1m_crafting_storage",
            p -> new CraftingUnitBlock(p, MEGACraftingUnitType.STORAGE_1M),
            CraftingBlockItem::new);
    public static final BlockDefinition<CraftingUnitBlock> CRAFTING_STORAGE_4M = block(
            "4M MEGA Crafting Storage",
            "4m_crafting_storage",
            p -> new CraftingUnitBlock(p, MEGACraftingUnitType.STORAGE_4M),
            CraftingBlockItem::new);
    public static final BlockDefinition<CraftingUnitBlock> CRAFTING_STORAGE_16M = block(
            "16M MEGA Crafting Storage",
            "16m_crafting_storage",
            p -> new CraftingUnitBlock(p, MEGACraftingUnitType.STORAGE_16M),
            CraftingBlockItem::new);
    public static final BlockDefinition<CraftingUnitBlock> CRAFTING_STORAGE_64M = block(
            "64M MEGA Crafting Storage",
            "64m_crafting_storage",
            p -> new CraftingUnitBlock(p, MEGACraftingUnitType.STORAGE_64M),
            CraftingBlockItem::new);
    public static final BlockDefinition<CraftingUnitBlock> CRAFTING_STORAGE_256M = block(
            "256M MEGA Crafting Storage",
            "256m_crafting_storage",
            p -> new CraftingUnitBlock(p, MEGACraftingUnitType.STORAGE_256M),
            CraftingBlockItem::new);
    public static final BlockDefinition<CraftingMonitorBlock> CRAFTING_MONITOR = block(
            "MEGA Crafting Monitor",
            "mega_crafting_monitor",
            p -> new CraftingMonitorBlock(p, MEGACraftingUnitType.MONITOR),
            CraftingBlockItem::new);

    public static final BlockDefinition<MEGAInterfaceBlock> MEGA_INTERFACE =
            block("MEGA Interface", "mega_interface", MEGAInterfaceBlock::new, AEBaseBlockItem::new);
    public static final BlockDefinition<MEGAPatternProviderBlock> MEGA_PATTERN_PROVIDER = block(
            "MEGA Pattern Provider",
            "mega_pattern_provider",
            MEGAPatternProviderBlock::new,
            AEBaseBlockItem::new);
    public static final BlockDefinition<MEGAMolecularAssemblerBlock> MEGA_MOLECULAR_ASSEMBLER = block(
            "MEGA Molecular Assembler",
            "mega_molecular_assembler",
            MEGAMolecularAssemblerBlock::new,
            AEBaseBlockItem::new);

    // MEGA Extended (with ExtendedAE): MEGA's blocks, with ExtendedAE's multiplier on top.
    public static final BlockDefinition<?> MEGA_EXTENDED_INTERFACE = integrationBlock(
            "MEGA Extended Interface",
            "mega_extended_interface",
            AEBaseBlock::metalProps,
            MEGAInterfaceBlock::new,
            AEBaseBlockItem::new,
            DummyIntegrationBlock::new,
            Addons.EXTENDEDAE);
    public static final BlockDefinition<?> MEGA_OVERSIZE_INTERFACE = integrationBlock(
            "MEGA Oversize Interface",
            "mega_oversize_interface",
            AEBaseBlock::metalProps,
            MEGAInterfaceBlock::new,
            AEBaseBlockItem::new,
            DummyIntegrationBlock::new,
            Addons.EXTENDEDAE);
    public static final BlockDefinition<?> MEGA_EXTENDED_PATTERN_PROVIDER = integrationBlock(
            "MEGA Extended Pattern Provider",
            "mega_extended_pattern_provider",
            AEBaseBlock::metalProps,
            MEGAPatternProviderBlock::new,
            AEBaseBlockItem::new,
            DummyIntegrationBlock.PatternProvider::new,
            Addons.EXTENDEDAE);
    public static final BlockDefinition<?> MEGA_EXTENDED_MOLECULAR_ASSEMBLER = integrationBlock(
            "MEGA Extended Molecular Assembler",
            "mega_extended_molecular_assembler",
            AEBaseBlock::metalProps,
            MEGAMolecularAssemblerBlock::new,
            AEBaseBlockItem::new,
            DummyIntegrationBlock.MolecularAssembler::new,
            Addons.EXTENDEDAE);

    // ExtendedAE 1.21.1's Extended Inscriber, which its 26.1 port dropped, and our MEGA one: inscribers of the same
    // family as AE2 Things' Advanced Inscriber (see AE2ThingsBlocks), at AE2's speed; and ours, the MEGA Advanced
    // Inscriber extended, at the Advanced one's.
    public static final BlockDefinition<?> EXTENDED_INSCRIBER = integrationBlock(
            "Extended Inscriber",
            "extended_inscriber",
            AEBaseBlock::metalProps,
            MultiInscriberBlock::new,
            AE2ThingsBlocks.inscriberItem(AE2ThingsBlocks.EXTENDED_INSCRIBER_JOBS),
            DummyIntegrationBlock.Inscriber::new,
            Addons.EXTENDEDAE);
    public static final BlockDefinition<?> MEGA_EXTENDED_INSCRIBER = integrationBlock(
            "MEGA Extended Inscriber",
            "mega_extended_inscriber",
            AEBaseBlock::metalProps,
            MultiInscriberBlock::new,
            AE2ThingsBlocks.inscriberItem(AE2ThingsBlocks.MEGA_EXTENDED_INSCRIBER_JOBS),
            DummyIntegrationBlock.Inscriber::new,
            Addons.EXTENDEDAE);
    public static final BlockDefinition<?> MEGA_ADVANCED_EXTENDED_INSCRIBER = integrationBlock(
            "MEGA Advanced Extended Inscriber",
            "mega_advanced_extended_inscriber",
            AEBaseBlock::metalProps,
            MultiInscriberBlock::new,
            AE2ThingsBlocks.inscriberItem(AE2ThingsBlocks.MEGA_EXTENDED_INSCRIBER_JOBS),
            DummyIntegrationBlock.Inscriber::new,
            Addons.EXTENDEDAE);

    // MEGA Advanced (with AdvancedAE): AdvancedAE's pattern provider block. Lambdas: a method reference would load
    // AdvancedAEIntegration, and with it AdvancedAE's classes, without AdvancedAE.
    @SuppressWarnings("Convert2MethodRef")
    public static final BlockDefinition<?> MEGA_ADVANCED_PATTERN_PROVIDER = integrationBlock(
            "MEGA Advanced Pattern Provider",
            "mega_advanced_pattern_provider",
            AEBaseBlock::metalProps,
            p -> AdvancedAEIntegration.providerBlock(p),
            AEBaseBlockItem::new,
            DummyIntegrationBlock.PatternProvider::new,
            Addons.ADVANCEDAE);
    @SuppressWarnings("Convert2MethodRef")
    public static final BlockDefinition<?> MEGA_EXTENDED_ADVANCED_PATTERN_PROVIDER = integrationBlock(
            "MEGA Extended Advanced Pattern Provider",
            "mega_extended_advanced_pattern_provider",
            AEBaseBlock::metalProps,
            p -> AdvancedAEIntegration.providerBlock(p),
            AEBaseBlockItem::new,
            DummyIntegrationBlock.PatternProvider::new,
            Addons.ADVANCEDAE);

    public static final BlockDefinition<?> MEGA_EMC_INTERFACE = integration(
            block(
                    "MEGA Transmutation Interface",
                    "mega_emc_interface",
                    p -> new DummyIntegrationBlock(AEBaseBlock.metalProps(p)),
                    (b, p) -> new DummyIntegrationBlock.Item(b, p, Addons.APPLIEDE)),
            Addons.APPLIEDE);

    private static <T extends Block> BlockDefinition<T> block(
            String englishName,
            String id,
            Function<BlockBehaviour.Properties, T> blockSupplier,
            BiFunction<Block, Item.Properties, BlockItem> itemFactory) {
        var block = DR.registerBlock(id, blockSupplier);
        var item = MEGAItems.DR.registerItem(id, p -> itemFactory.apply(block.get(), p.useBlockDescriptionPrefix()));

        var definition = new BlockDefinition<>(englishName, block, new ItemDefinition<>(englishName, item));
        BLOCKS.add(definition);
        return definition;
    }

    // props: the block's properties, kept by its placeholder too (the real block may add its own).
    // placeholder: takes the block's place without the add-on, with the same block states.
    private static BlockDefinition<?> integrationBlock(
            String englishName,
            String id,
            Function<BlockBehaviour.Properties, BlockBehaviour.Properties> props,
            Function<BlockBehaviour.Properties, Block> blockFactory,
            BiFunction<Block, Item.Properties, BlockItem> itemFactory,
            Function<BlockBehaviour.Properties, DummyIntegrationBlock> placeholder,
            Addons addon) {
        if (addon.isLoaded()) {
            return integration(block(englishName, id, p -> blockFactory.apply(props.apply(p)), itemFactory), addon);
        }

        return integration(
                block(
                        englishName,
                        id,
                        p -> placeholder.apply(props.apply(p)),
                        (b, p) -> new DummyIntegrationBlock.Item(b, p, addon)),
                addon);
    }

    private static <T extends BlockDefinition<?>> T integration(T definition, Addons addon) {
        BLOCK_ADDONS.put(definition, addon);
        return definition;
    }
}
