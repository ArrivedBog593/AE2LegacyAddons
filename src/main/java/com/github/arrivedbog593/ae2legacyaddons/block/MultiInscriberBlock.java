package com.github.arrivedbog593.ae2legacyaddons.block;

import appeng.api.orientation.IOrientationStrategy;
import appeng.api.orientation.OrientationStrategies;
import appeng.block.AEBaseBlock;
import appeng.block.AEBaseEntityBlock;
import com.github.arrivedbog593.ae2legacyaddons.block.entity.MultiInscriberBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.NonNull;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * The block of every inscriber in the {@link MultiInscriberBlockEntity} family: AE2's inscriber model (see-through,
 * turned like AE2's, the top and bottom presses on its top and bottom sides) in each machine's colours.
 */
public class MultiInscriberBlock extends AEBaseEntityBlock<MultiInscriberBlockEntity> {
    public MultiInscriberBlock(Properties properties) {
        super(AEBaseBlock.metalProps(properties).noOcclusion().lightLevel(_ -> 2));
    }

    @Override
    public IOrientationStrategy getOrientationStrategy() {
        return OrientationStrategies.full();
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
