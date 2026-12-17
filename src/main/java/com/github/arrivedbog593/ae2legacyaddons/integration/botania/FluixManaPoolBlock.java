package com.github.arrivedbog593.ae2legacyaddons.integration.botania;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import velrondevs.botania.common.block.block_entity.mana.ManaPoolBlockEntity;
import velrondevs.botania.common.block.mana.ManaPoolBlock;

/**
 * The Fluix Mana Pool: a Mana Pool, shaped and drawn as Botania's, on the ME network ({@link FluixManaPoolBlockEntity}).
 * Adapted from Applied Botanics' {@code FluixPool} (LGPL-3.0, ramidzkh).
 */
public final class FluixManaPoolBlock extends ManaPoolBlock {
    public FluixManaPoolBlock(Properties properties) {
        super(Variant.DEFAULT, properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FluixManaPoolBlockEntity(pos, state);
    }

    // Botania's pool ticker only ticks its own pool type.
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (type != AppBotBlockEntities.FLUIX_MANA_POOL.get()) {
            return null;
        }
        return level.isClientSide()
                ? (BlockEntityTicker<T>) (BlockEntityTicker<FluixManaPoolBlockEntity>) ManaPoolBlockEntity::clientTick
                : (BlockEntityTicker<T>) (BlockEntityTicker<FluixManaPoolBlockEntity>) FluixManaPoolBlockEntity::serverTick;
    }

    @Override
    public void setPlacedBy(
            Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (placer instanceof Player player && level.getBlockEntity(pos) instanceof FluixManaPoolBlockEntity pool) {
            pool.setOwner(player);
        }
    }
}
