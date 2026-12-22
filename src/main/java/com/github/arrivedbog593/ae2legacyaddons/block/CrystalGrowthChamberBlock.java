package com.github.arrivedbog593.ae2legacyaddons.block;

import appeng.block.AEBaseBlock;
import appeng.block.AEBaseEntityBlock;
import com.github.arrivedbog593.ae2legacyaddons.block.entity.CrystalGrowthChamberBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * The Crystal Growth Chamber blocks ({@link CrystalGrowthChamberBlockEntity}): their sides light up while a row grows,
 * as in AE2 Things.
 */
public class CrystalGrowthChamberBlock extends AEBaseEntityBlock<CrystalGrowthChamberBlockEntity> {
    public static final BooleanProperty WORKING = BooleanProperty.create("working");

    public CrystalGrowthChamberBlock(Properties properties) {
        super(AEBaseBlock.metalProps(properties));
        registerDefaultState(defaultBlockState().setValue(WORKING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(WORKING);
    }

    @Override
    protected BlockState updateBlockStateFromBlockEntity(BlockState currentState, CrystalGrowthChamberBlockEntity be) {
        return currentState.setValue(WORKING, be.isWorking());
    }

    @ParametersAreNonnullByDefault
    @Override
    protected void neighborChanged(
            BlockState state,
            Level level,
            BlockPos pos,
            Block neighborBlock,
            @Nullable Orientation orientation,
            boolean movedByPiston) {
        var be = getBlockEntity(level, pos);
        if (be != null) {
            be.onNeighborChanged();
        }
    }

    @ParametersAreNonnullByDefault
    @Override
    protected @NonNull InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        var be = getBlockEntity(level, pos);
        if (be == null) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide()) {
            be.openMenu(player);
        }
        return InteractionResult.SUCCESS;
    }
}
