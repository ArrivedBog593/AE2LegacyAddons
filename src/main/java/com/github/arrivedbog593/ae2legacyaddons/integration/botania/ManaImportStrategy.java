package com.github.arrivedbog593.ae2legacyaddons.integration.botania;

import appeng.api.behaviors.StackImportStrategy;
import appeng.api.behaviors.StackTransferContext;
import appeng.api.config.Actionable;
import com.google.common.primitives.Ints;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import org.jspecify.annotations.Nullable;
import velrondevs.botania.api.BotaniaCapabilities;
import velrondevs.botania.api.mana.ManaReceiver;

/**
 * An import bus pulls mana out of what it faces (a Mana Pool). Adapted from Applied Botanics'
 * {@code ManaStorageImportStrategy}.
 */
@SuppressWarnings("UnstableApiUsage") // AE2's storage behaviours API is marked experimental
public final class ManaImportStrategy implements StackImportStrategy {
    private final BlockCapabilityCache<ManaReceiver, @Nullable Direction> cache;

    public ManaImportStrategy(ServerLevel level, BlockPos fromPos, Direction fromSide) {
        cache = BlockCapabilityCache.create(BotaniaCapabilities.MANA_RECEIVER, level, fromPos, fromSide);
    }

    @Override
    public boolean transfer(StackTransferContext context) {
        if (!context.isKeyTypeEnabled(ManaKeyType.TYPE)
                || context.isInFilter(ManaKey.INSTANCE) == context.isInverted()) {
            return false;
        }
        var receiver = cache.getCapability();
        if (receiver == null) {
            return false;
        }

        var perOperation = ManaKeyType.TYPE.getAmountPerOperation();
        var maxTransfer = context.getOperationsRemaining() * (long) perOperation;
        var inv = context.getInternalStorage().getInventory();
        var source = context.getActionSource();
        // As much as the network takes, then as much of that as the block gives.
        var fits = inv.insert(ManaKey.INSTANCE, maxTransfer, Actionable.SIMULATE, source);
        var extracted = ManaAccess.extract(receiver, Ints.saturatedCast(fits), Actionable.MODULATE);
        if (extracted <= 0) {
            return false;
        }
        var inserted = inv.insert(ManaKey.INSTANCE, extracted, Actionable.MODULATE, source);
        if (inserted < extracted) {
            // The network took less than it said: give the rest back.
            ManaAccess.insert(receiver, (int) (extracted - inserted), Actionable.MODULATE);
        }
        context.reduceOperationsRemaining(Math.max(1, (inserted + perOperation - 1) / perOperation));
        return inserted > 0;
    }
}
