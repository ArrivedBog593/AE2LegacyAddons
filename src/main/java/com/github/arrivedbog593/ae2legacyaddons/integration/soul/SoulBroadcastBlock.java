package com.github.arrivedbog593.ae2legacyaddons.integration.soul;

import appeng.block.AEBaseBlock;
import appeng.block.AEBaseEntityBlock;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuLocators;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** The Soul Broadcast block: see {@link SoulBroadcastBlockEntity}. Right-click opens its Range Card slots. */
public class SoulBroadcastBlock extends AEBaseEntityBlock<SoulBroadcastBlockEntity> {
    public SoulBroadcastBlock(Properties properties) {
        super(AEBaseBlock.metalProps(properties));
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        var be = getBlockEntity(level, pos);
        if (be == null) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            MenuOpener.open(SoulMenus.SOUL_BROADCAST.get(), player, MenuLocators.forBlockEntity(be));
        }
        return InteractionResult.SUCCESS;
    }
}
