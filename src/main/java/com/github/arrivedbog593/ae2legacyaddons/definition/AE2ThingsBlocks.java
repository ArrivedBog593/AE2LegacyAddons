package com.github.arrivedbog593.ae2legacyaddons.definition;

import appeng.api.upgrades.Upgrades;
import appeng.block.AEBaseBlockItem;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.BlockDefinition;
import appeng.core.definitions.ItemDefinition;
import appeng.items.AEBaseItem;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.block.CrystalGrowthChamberBlock;
import com.github.arrivedbog593.ae2legacyaddons.block.MultiInscriberBlock;
import com.github.arrivedbog593.ae2legacyaddons.block.entity.CrystalGrowthChamberBlockEntity;
import com.github.arrivedbog593.ae2legacyaddons.block.entity.MultiInscriberBlockEntity;
import com.github.arrivedbog593.ae2legacyaddons.recipe.UniversalPress;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.annotation.ParametersAreNonnullByDefault;

/**
 * AE2 Things' machines (ProjectET's Fabric AE2 Things, up to 1.20.1; the 1.21.1 one kept only the DISKs): the
 * Advanced Inscriber and the Crystal Growth Chamber, plus their MEGA versions (ours: AE2 MEGA Things had no machines).
 * They need only AE2. ExtendedAE's Extended Inscribers, of the same family, are in {@link MEGABlocks}. With them, the
 * Universal Inscriber Press (ours).
 */
public final class AE2ThingsBlocks {
    public static final DeferredRegister.Blocks DR = DeferredRegister.createBlocks(AE2LegacyAddons.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AE2LegacyAddons.MOD_ID);

    /** Inscribing jobs: the MEGA ones run four at once, as MEGA's assembler. */
    public static final int MEGA_INSCRIBER_JOBS = 4;
    public static final int GROWTH_ROWS = 3;
    /** MEGA's x2. */
    public static final int MEGA_GROWTH_ROWS = 6;
    /** ExtendedAE 1.21.1's Extended Inscriber ran four jobs; the MEGA one, MEGA's 4 times that. */
    public static final int EXTENDED_INSCRIBER_JOBS = 4;
    public static final int MEGA_EXTENDED_INSCRIBER_JOBS = 16;

    private static final List<BlockDefinition<?>> BLOCKS = new ArrayList<>();

    public static final BlockDefinition<MultiInscriberBlock> ADVANCED_INSCRIBER =
            block("Advanced Inscriber", "advanced_inscriber", MultiInscriberBlock::new, inscriberItem(1));
    public static final BlockDefinition<MultiInscriberBlock> MEGA_ADVANCED_INSCRIBER = block(
            "MEGA Advanced Inscriber",
            "mega_advanced_inscriber",
            MultiInscriberBlock::new,
            inscriberItem(MEGA_INSCRIBER_JOBS));
    public static final BlockDefinition<CrystalGrowthChamberBlock> CRYSTAL_GROWTH_CHAMBER = block(
            "Crystal Growth Chamber",
            "crystal_growth_chamber",
            CrystalGrowthChamberBlock::new,
            chamberItem(GROWTH_ROWS));
    public static final BlockDefinition<CrystalGrowthChamberBlock> MEGA_CRYSTAL_GROWTH_CHAMBER = block(
            "MEGA Crystal Growth Chamber",
            "mega_crystal_growth_chamber",
            CrystalGrowthChamberBlock::new,
            chamberItem(MEGA_GROWTH_ROWS));

    /** Ours: stands in for any inscriber press in an inscribing recipe (see {@link UniversalPress}). */
    public static final ItemDefinition<Item> UNIVERSAL_PRESS = new ItemDefinition<>(
            "Universal Inscriber Press",
            ITEMS.registerItem("universal_press", p -> new AEBaseItem(p) {
                @ParametersAreNonnullByDefault
                @SuppressWarnings("deprecation") // No replacement in 26.1; AE2 uses it too
                @Override
                public void appendHoverText(
                        ItemStack stack,
                        TooltipContext context,
                        TooltipDisplay display,
                        Consumer<Component> lines,
                        TooltipFlag flag) {
                    lines.accept(AE2ThingsTexts.UniversalPressHint.text().withStyle(ChatFormatting.GRAY));
                }
            }));

    private AE2ThingsBlocks() {}

    public static void init(IEventBus modEventBus) {
        DR.register(modEventBus);
        ITEMS.register(modEventBus);
        AE2ThingsBlockEntities.DR.register(modEventBus);
        AE2ThingsMenus.DR.register(modEventBus);
        AE2ThingsRecipes.TYPES.register(modEventBus);
        AE2ThingsRecipes.SERIALIZERS.register(modEventBus);
        modEventBus.addListener(AE2ThingsBlockEntities::registerCapabilities);
        modEventBus.addListener(AE2ThingsBlocks::commonSetup);
        NeoForge.EVENT_BUS.addListener(AE2ThingsBlocks::syncRecipes);
    }

    public static List<BlockDefinition<?>> getBlocks() {
        return Collections.unmodifiableList(BLOCKS);
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            Upgrades.add(AEItems.SPEED_CARD, ADVANCED_INSCRIBER, MultiInscriberBlockEntity.Speed.FAST.speedCards());
            Upgrades.add(
                    AEItems.SPEED_CARD, MEGA_ADVANCED_INSCRIBER, MultiInscriberBlockEntity.Speed.FAST.speedCards());
            Upgrades.add(AEItems.SPEED_CARD, CRYSTAL_GROWTH_CHAMBER, CrystalGrowthChamberBlockEntity.SPEED_CARDS);
            Upgrades.add(AEItems.SPEED_CARD, MEGA_CRYSTAL_GROWTH_CHAMBER, CrystalGrowthChamberBlockEntity.SPEED_CARDS);
            Upgrades.add(AEItems.REDSTONE_CARD, CRYSTAL_GROWTH_CHAMBER, 1);
            Upgrades.add(AEItems.REDSTONE_CARD, MEGA_CRYSTAL_GROWTH_CHAMBER, 1);
        });
    }

    // Recipes no longer reach clients by themselves: JEI and the guide need the chamber's.
    private static void syncRecipes(OnDatapackSyncEvent event) {
        event.sendRecipes(AE2ThingsRecipes.CRYSTAL_GROWTH);
    }

    /** An inscriber's item: the number of jobs, for the multi-job ones. */
    public static BiFunction<Block, Item.Properties, BlockItem> inscriberItem(int jobs) {
        return (block, props) -> new AEBaseBlockItem(block, props) {
            @Override
            public void addCheckedInformation(
                    ItemStack stack, TooltipContext context, Consumer<Component> lines, TooltipFlag flag) {
                if (jobs > 1) {
                    lines.accept(AE2ThingsTexts.InscribingJobs.text(jobs));
                }
            }
        };
    }

    private static BiFunction<Block, Item.Properties, BlockItem> chamberItem(int rows) {
        return (block, props) -> new AEBaseBlockItem(block, props) {
            @Override
            public void addCheckedInformation(
                    ItemStack stack, TooltipContext context, Consumer<Component> lines, TooltipFlag flag) {
                lines.accept(AE2ThingsTexts.GrowthRows.text(rows));
            }
        };
    }

    private static <T extends Block> BlockDefinition<T> block(
            String englishName,
            String id,
            Function<BlockBehaviour.Properties, T> blockFactory,
            BiFunction<Block, Item.Properties, BlockItem> itemFactory) {
        var block = DR.registerBlock(id, blockFactory);
        var item = ITEMS.registerItem(id, p -> itemFactory.apply(block.get(), p.useBlockDescriptionPrefix()));
        var definition = new BlockDefinition<>(englishName, block, new ItemDefinition<>(englishName, item));
        BLOCKS.add(definition);
        return definition;
    }
}
