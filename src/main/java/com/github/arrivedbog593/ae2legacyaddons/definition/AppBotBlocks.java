package com.github.arrivedbog593.ae2legacyaddons.definition;

import appeng.core.definitions.BlockDefinition;
import appeng.core.definitions.ItemDefinition;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.integration.Addons;
import com.github.arrivedbog593.ae2legacyaddons.integration.DummyIntegrationBlock;
import com.github.arrivedbog593.ae2legacyaddons.integration.botania.BotaniaIntegration;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

/**
 * Applied Botanics' block, brought back as part of this mod: the Fluix Mana Pool. Without Botania it is an inert
 * placeholder ({@link DummyIntegrationBlock}), with no block entity, so that it survives in worlds until Botania is
 * back. Its item goes into {@link AppBotItems#DR}.
 *
 * <p>The lambdas calling BotaniaIntegration must stay lambdas (see {@link AppBotItems}).
 */
@SuppressWarnings("Convert2MethodRef")
public final class AppBotBlocks {
    public static final DeferredRegister.Blocks DR = DeferredRegister.createBlocks(AE2LegacyAddons.MOD_ID);

    public static final BlockDefinition<?> FLUIX_MANA_POOL = fluixManaPool();

    private AppBotBlocks() {}

    public static List<BlockDefinition<?>> getBlocks() {
        return List.of(FLUIX_MANA_POOL);
    }

    // Botania's pools are made of livingrock: the properties are copied from it, with Botania loaded.
    private static BlockDefinition<?> fluixManaPool() {
        var englishName = "Fluix Mana Pool";
        var id = "fluix_mana_pool";
        var loaded = Addons.BOTANIA.isLoaded();
        DeferredBlock<Block> block = loaded
                ? DR.registerBlock(
                        id, p -> BotaniaIntegration.fluixManaPool(p), () -> BotaniaIntegration.poolProperties())
                : DR.registerBlock(id, p -> new DummyIntegrationBlock(p));
        var item = AppBotItems.DR.registerItem(
                id,
                p -> loaded
                        ? new BlockItem(block.get(), p.useBlockDescriptionPrefix())
                        : new DummyIntegrationBlock.Item(block.get(), p.useBlockDescriptionPrefix(), Addons.BOTANIA));
        return new BlockDefinition<>(englishName, block, new ItemDefinition<>(englishName, item));
    }
}
