package com.github.arrivedbog593.ae2legacyaddons.integration.soul;

import appeng.api.behaviors.StackExportStrategy;
import appeng.api.behaviors.StackTransferContext;
import appeng.api.config.Actionable;
import appeng.api.stacks.AEKey;
import appeng.api.storage.StorageHelper;
import com.buuz135.industrialforegoingsouls.capabilities.ISoulHandler;
import com.buuz135.industrialforegoingsouls.capabilities.SoulCapabilities;
import com.buuz135.soulplied_energistics.applied.SoulKey;
import com.google.common.primitives.Ints;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import org.jspecify.annotations.Nullable;

/**
 * An export bus (or a pattern provider) pushes souls into what it faces. Adapted from Applied Soul's
 * {@code SoulStorageExportStrategy} (MIT, Y_Xiao233).
 */
@SuppressWarnings("UnstableApiUsage") // AE2's storage behaviours API is marked experimental
public final class SoulExportStrategy implements StackExportStrategy {
    private final BlockCapabilityCache<ISoulHandler, @Nullable Direction> cache;

    public SoulExportStrategy(ServerLevel level, BlockPos fromPos, Direction fromSide) {
        cache = BlockCapabilityCache.create(SoulCapabilities.BLOCK, level, fromPos, fromSide);
    }

    @Override
    public long transfer(StackTransferContext context, AEKey what, long amount) {
        var handler = cache.getCapability();
        if (!(what instanceof SoulKey) || handler == null) {
            return 0;
        }

        var fits = handler.fill(Ints.saturatedCast(amount), ISoulHandler.Action.SIMULATE);
        var extracted = StorageHelper.poweredExtraction(
                context.getEnergySource(),
                context.getInternalStorage().getInventory(),
                SoulKey.INSTANCE,
                fits,
                context.getActionSource(),
                Actionable.MODULATE);
        if (extracted > 0) {
            var filled = handler.fill((int) extracted, ISoulHandler.Action.EXECUTE);
            if (filled < extracted) {
                // The target took less than it said: back into the network.
                context.getInternalStorage()
                        .getInventory()
                        .insert(SoulKey.INSTANCE, extracted - filled, Actionable.MODULATE, context.getActionSource());
            }
            return filled;
        }
        return 0;
    }

    @Override
    public long push(AEKey what, long amount, Actionable mode) {
        var handler = cache.getCapability();
        if (!(what instanceof SoulKey) || handler == null) {
            return 0;
        }
        return handler.fill(
                Ints.saturatedCast(amount),
                mode.isSimulate() ? ISoulHandler.Action.SIMULATE : ISoulHandler.Action.EXECUTE);
    }
}
