package com.github.arrivedbog593.ae2legacyaddons.integration.botania;

import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppBotBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/**
 * Applied Botanics' block entity: the Fluix Mana Pool's. Registered only with Botania loaded (see
 * {@link BotaniaIntegration#init}): without it the block is a placeholder, with no block entity.
 */
public final class AppBotBlockEntities {
    static final DeferredRegister<BlockEntityType<?>> DR =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AE2LegacyAddons.MOD_ID);

    public static final Supplier<BlockEntityType<FluixManaPoolBlockEntity>> FLUIX_MANA_POOL = DR.register(
            "fluix_mana_pool",
            () -> new BlockEntityType<>(FluixManaPoolBlockEntity::new, AppBotBlocks.FLUIX_MANA_POOL.block()));

    private AppBotBlockEntities() {}
}
