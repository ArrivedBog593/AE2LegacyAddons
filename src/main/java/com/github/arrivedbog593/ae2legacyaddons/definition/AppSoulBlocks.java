package com.github.arrivedbog593.ae2legacyaddons.definition;

import appeng.block.AEBaseBlockItem;
import appeng.core.definitions.BlockDefinition;
import appeng.core.definitions.ItemDefinition;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import com.github.arrivedbog593.ae2legacyaddons.integration.DummyIntegrationBlock;
import com.github.arrivedbog593.ae2legacyaddons.integration.soul.SoulIntegration;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Applied Soul's blocks, brought back as part of this mod: the Soul Collector and the Soul Broadcast. Without the soul
 * mods (see {@link Addons#APPLIEDSOUL}) they are inert placeholders ({@link DummyIntegrationBlock}), with no block
 * entity, so that they survive in worlds until those mods are back. Their items go into {@link AppSoulItems#DR}.
 *
 * <p>The lambdas calling SoulIntegration must stay lambdas (see {@link AppSoulItems}).
 */
@SuppressWarnings("Convert2MethodRef")
public final class AppSoulBlocks {
    public static final DeferredRegister.Blocks DR = DeferredRegister.createBlocks(AE2LegacyAddons.MOD_ID);

    private static final List<BlockDefinition<?>> BLOCKS = new ArrayList<>();

    public static final BlockDefinition<?> SOUL_COLLECTOR =
            block("Soul Collector", "soul_collector", () -> SoulIntegration.collectorBlock());
    public static final BlockDefinition<?> SOUL_BROADCAST =
            block("Soul Broadcast", "soul_broadcast", () -> SoulIntegration.broadcastBlock());

    private AppSoulBlocks() {}

    public static List<BlockDefinition<?>> getBlocks() {
        return Collections.unmodifiableList(BLOCKS);
    }

    /** The block registered with this id. */
    public static BlockDefinition<?> get(String id) {
        return BLOCKS.stream()
                .filter(block -> block.id().getPath().equals(id))
                .findFirst()
                .orElseThrow();
    }

    // The factory is only asked for with the soul mods loaded: until then no class that refers to them is touched.
    private static BlockDefinition<?> block(
            String englishName, String id, Supplier<Function<BlockBehaviour.Properties, Block>> factory) {
        var loaded = Addons.APPLIEDSOUL.isLoaded();
        var block = DR.registerBlock(
                id, p -> loaded ? factory.get().apply(p) : new DummyIntegrationBlock(p));
        var item = AppSoulItems.DR.<BlockItem>registerItem(
                id,
                p -> loaded
                        ? new AEBaseBlockItem(block.get(), p.useBlockDescriptionPrefix())
                        : new DummyIntegrationBlock.Item(
                                block.get(), p.useBlockDescriptionPrefix(), Addons.APPLIEDSOUL));
        var definition = new BlockDefinition<>(englishName, block, new ItemDefinition<>(englishName, item));
        BLOCKS.add(definition);
        return definition;
    }
}
