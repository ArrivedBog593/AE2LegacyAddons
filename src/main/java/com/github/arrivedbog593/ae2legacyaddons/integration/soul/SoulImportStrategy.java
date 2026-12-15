package com.github.arrivedbog593.ae2legacyaddons.integration.soul;

import appeng.api.behaviors.StackImportStrategy;
import appeng.api.behaviors.StackTransferContext;
import appeng.api.config.Actionable;
import com.buuz135.industrialforegoingsouls.capabilities.ISoulHandler;
import com.buuz135.industrialforegoingsouls.capabilities.SoulCapabilities;
import com.buuz135.soulplied_energistics.applied.SoulAEKeyType;
import com.buuz135.soulplied_energistics.applied.SoulKey;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import org.jspecify.annotations.Nullable;

/**
 * An import bus pulls souls out of what it faces (a soul tank, pipe or Soul Laser Base). Adapted from Applied Soul's
 * {@code SoulStorageImportStrategy} (MIT, Y_Xiao233).
 */
@SuppressWarnings("UnstableApiUsage") // AE2's storage behaviours API is marked experimental
public final class SoulImportStrategy implements StackImportStrategy {
    private final BlockCapabilityCache<ISoulHandler, @Nullable Direction> cache;

    public SoulImportStrategy(ServerLevel level, BlockPos fromPos, Direction fromSide) {
        cache = BlockCapabilityCache.create(SoulCapabilities.BLOCK, level, fromPos, fromSide);
    }

    @Override
    public boolean transfer(StackTransferContext context) {
        if (!context.isKeyTypeEnabled(SoulAEKeyType.TYPE)
                || context.isInFilter(SoulKey.INSTANCE) == context.isInverted()) {
            return false;
        }

        var handler = cache.getCapability();
        if (handler == null) {
            return false;
        }

        var inv = context.getInternalStorage().getInventory();
        var source = context.getActionSource();
        var remaining = context.getOperationsRemaining() * SoulAEKeyType.TYPE.getAmountPerOperation();
        var inserted = 0L;
        for (var tank = 0; tank < handler.getSoulTanks() && inserted < remaining; tank++) {
            var available = Math.min(remaining - inserted, handler.getSoulInTank(tank));
            var accepted = (int) inv.insert(SoulKey.INSTANCE, available, Actionable.SIMULATE, source);
            var drained = handler.drain(accepted, ISoulHandler.Action.EXECUTE);
            if (drained <= 0) {
                continue;
            }

            var stored = inv.insert(SoulKey.INSTANCE, drained, Actionable.MODULATE, source);
            if (stored < drained) {
                // The network took less than it said: give the rest back.
                handler.fill((int) (drained - stored), ISoulHandler.Action.EXECUTE);
            }
            inserted += stored;
        }

        if (inserted > 0) {
            context.reduceOperationsRemaining(Math.max(1, inserted / SoulAEKeyType.TYPE.getAmountPerOperation()));
        }
        return inserted > 0;
    }
}
