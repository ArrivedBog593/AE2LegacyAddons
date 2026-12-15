package com.github.arrivedbog593.ae2legacyaddons.mixin;

import com.buuz135.industrialforegoingsouls.block.tile.SoulSurgeBlockEntity;
import com.github.arrivedbog593.ae2legacyaddons.integration.soul.SoulClaims;
import com.hrznstudio.titanium.block.RotatableBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A Soul Surge leaves alone a machine that a Soul Broadcast or a Soul Card of ours already accelerates (see
 * {@link SoulClaims}), so acceleration never goes beyond what Soul Surges alone could reach; it spends no souls on it
 * either. Industrial Foregoing Souls is optional: without it this mixin is skipped. As Applied Soul's
 * {@code SoulSurgeBlockEntityMixin} (MIT, Y_Xiao233).
 */
@Pseudo
@Mixin(SoulSurgeBlockEntity.class)
public abstract class SoulSurgeBlockEntityMixin {
    @Inject(
            method = "serverTick(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;"
                    + "Lnet/minecraft/world/level/block/state/BlockState;"
                    + "Lcom/buuz135/industrialforegoingsouls/block/tile/SoulSurgeBlockEntity;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void skipClaimedMachine(
            Level level, BlockPos pos, BlockState state, SoulSurgeBlockEntity self, CallbackInfo ci) {
        if (level instanceof ServerLevel serverLevel
                && state.hasProperty(RotatableBlock.FACING_ALL)
                && SoulClaims.isClaimed(
                        serverLevel, pos.relative(state.getValue(RotatableBlock.FACING_ALL).getOpposite()))) {
            ci.cancel();
        }
    }
}
