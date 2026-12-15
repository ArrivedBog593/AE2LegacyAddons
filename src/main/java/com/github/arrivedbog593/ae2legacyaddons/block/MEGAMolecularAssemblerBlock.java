package com.github.arrivedbog593.ae2legacyaddons.block;

import appeng.block.AEBaseBlock;
import appeng.block.AEBaseEntityBlock;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuLocators;
import com.github.arrivedbog593.ae2legacyaddons.block.entity.MEGAMolecularAssemblerBlockEntity;
import com.github.arrivedbog593.ae2legacyaddons.definition.MEGAMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.NonNull;

import javax.annotation.ParametersAreNonnullByDefault;

/** Like AE2's {@code MolecularAssemblerBlock}: its lights turn on while it has power. */
public class MEGAMolecularAssemblerBlock extends AEBaseEntityBlock<MEGAMolecularAssemblerBlockEntity> {
    public static final BooleanProperty POWERED = BooleanProperty.create("powered");

    public MEGAMolecularAssemblerBlock(Properties properties) {
        super(AEBaseBlock.metalProps(properties).noOcclusion());
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED);
    }

    @Override
    protected BlockState updateBlockStateFromBlockEntity(
            BlockState currentState, MEGAMolecularAssemblerBlockEntity be) {
        return currentState.setValue(POWERED, be.isPowered());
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
            MenuOpener.open(MEGAMenus.MEGA_MOLECULAR_ASSEMBLER.get(), player, MenuLocators.forBlockEntity(be));
        }
        return InteractionResult.SUCCESS;
    }
}
