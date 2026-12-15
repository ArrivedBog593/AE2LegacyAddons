package com.github.arrivedbog593.ae2legacyaddons.integration.soul;

import appeng.api.networking.IGridNode;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.me.helpers.IGridConnectedBlockEntity;
import com.buuz135.industrialforegoingsouls.config.ConfigSoulSurge;
import com.buuz135.industrialforegoingsouls.tag.SoulTags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jspecify.annotations.Nullable;

/**
 * Speeds a block up the way a Soul Surge does, with Industrial Foregoing Souls' own settings: extra ticks for a block
 * entity, extra random ticks (by chance) for a block that only ticks randomly. Blocks tagged as not to be accelerated
 * are left alone. Adapted from Applied Soul's {@code SoulBroadcastLogic} (MIT, Y_Xiao233).
 * <p>
 * Our own addition: AE2's machines (Molecular Assembler, Inscriber, MEGA's assembler...) do their work in ticks the
 * grid gives them, not in their block entity's, so they get as many extra grid ticks instead. Our own soul machines are
 * left out: they spend souls themselves.
 */
public final class SoulAcceleration {
    private SoulAcceleration() {}

    /** How many machine ticks a soul pays for, as in a Soul Surge. */
    public static int ticksPerSoul() {
        return ConfigSoulSurge.SOUL_TIME;
    }

    /** Whether the block can be accelerated at all: not tagged against it, and ticking. */
    @SuppressWarnings("BooleanMethodIsAlwaysInverted") // Its callers act on a block that cannot be
    public static boolean canAccelerate(ServerLevel level, BlockPos pos) {
        var state = level.getBlockState(pos);
        if (isExcluded(state)) {
            return false;
        }
        var blockEntity = level.getBlockEntity(pos);
        return (blockEntity != null
                        && (ticker(level, state, blockEntity) != null || gridTicks(blockEntity) != null))
                || state.isRandomlyTicking();
    }

    /**
     * Whether the block is worth souls this tick: it ticks (its chunk is loaded and ticking), and it does not show
     * itself idle. Many machines show whether they work in their block state, and a machine that is off is not
     * accelerated, nor paid for (our own addition: a Soul Surge spends its souls either way): {@code lit} for furnaces
     * and their like, {@code active} for Mekanism's machines and others. A block with neither is taken as working. An
     * idle machine still gets its own ticks, so it starts up as it would, and is accelerated from the next tick on.
     */
    public static boolean isWorking(ServerLevel level, BlockPos pos) {
        if (!level.shouldTickBlocksAt(pos)) {
            return false;
        }
        var state = level.getBlockState(pos);
        for (var property : state.getProperties()) {
            if (property instanceof BooleanProperty flag
                    && (property == BlockStateProperties.LIT || property.getName().equals("active"))) {
                return state.getValue(flag);
            }
        }
        return true;
    }

    /**
     * Gives the block as many extra ticks as this many Soul Surges around it would.
     *
     * @return whether it was accelerated, and so whether it used up a tick's worth of souls
     */
    public static boolean accelerate(ServerLevel level, BlockPos pos, int surges) {
        if (!level.shouldTickBlocksAt(pos)) {
            return false;
        }
        var state = level.getBlockState(pos);
        if (isExcluded(state)) {
            return false;
        }

        var accelerated = false;
        var blockEntity = level.getBlockEntity(pos);
        if (blockEntity != null) {
            for (var i = 0; i < ConfigSoulSurge.ACCELERATION_TICK * surges; i++) {
                if (blockEntity.isRemoved() || level.getBlockEntity(pos) != blockEntity) {
                    break;
                }
                state = blockEntity.getBlockState();
                var ticker = ticker(level, state, blockEntity);
                if (ticker == null) {
                    break;
                }
                ticker.tick(level, pos, state, blockEntity);
                accelerated = true;
            }

            // An AE2 machine: extra grid ticks, as long as it has work. One that has none asks to sleep or to be ticked
            // less often (buses, interfaces), and is then idle: not accelerated further, nor paid for.
            var gridTicks = gridTicks(blockEntity);
            if (gridTicks != null && gridTicks.node().isActive()) {
                for (var i = 0; i < ConfigSoulSurge.ACCELERATION_TICK * surges && !blockEntity.isRemoved(); i++) {
                    var modulation = gridTicks.tickable().tickingRequest(gridTicks.node(), 1);
                    if (modulation == TickRateModulation.SLEEP || modulation == TickRateModulation.SLOWER) {
                        break;
                    }
                    accelerated = true;
                }
            }
        }

        if (!accelerated
                && state.isRandomlyTicking()
                && level.getRandom().nextDouble() < ConfigSoulSurge.RANDOM_TICK_ACCELERATION_CHANCE) {
            for (var i = 0; i < ConfigSoulSurge.BLOCK_ACCELERATION_TICK * surges; i++) {
                if (level.getBlockState(pos) != state) {
                    break;
                }
                state.randomTick(level, pos, level.getRandom());
                accelerated = true;
            }
        }
        return accelerated;
    }

    private static boolean isExcluded(BlockState state) {
        return state.is(SoulTags.Blocks.CANT_ACCELERATE) || state.is(SoulTags.Blocks.FORGE_CANT_ACCELERATE);
    }

    private record GridTicks(IGridNode node, IGridTickable tickable) {}

    // The grid ticks of an AE2 machine (its main node's ticking service), if it has them.
    private static @Nullable GridTicks gridTicks(BlockEntity blockEntity) {
        if (blockEntity instanceof SoulBroadcastBlockEntity || blockEntity instanceof SoulCollectorBlockEntity
                || !(blockEntity instanceof IGridConnectedBlockEntity connected)) {
            return null;
        }
        var node = connected.getMainNode().getNode();
        if (node == null) {
            return null;
        }
        var tickable = node.getService(IGridTickable.class);
        return tickable != null ? new GridTicks(node, tickable) : null;
    }

    @SuppressWarnings("unchecked") // The ticker the block gives for its own block entity's type
    private static @Nullable BlockEntityTicker<BlockEntity> ticker(
            ServerLevel level, BlockState state, BlockEntity blockEntity) {
        return state.getTicker(level, (BlockEntityType<BlockEntity>) blockEntity.getType());
    }
}
