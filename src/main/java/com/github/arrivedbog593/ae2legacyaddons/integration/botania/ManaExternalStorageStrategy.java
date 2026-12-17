package com.github.arrivedbog593.ae2legacyaddons.integration.botania;

import appeng.api.behaviors.ExternalStorageStrategy;
import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import appeng.core.localization.GuiText;
import com.google.common.primitives.Ints;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import org.jspecify.annotations.Nullable;
import velrondevs.botania.api.BotaniaCapabilities;
import velrondevs.botania.api.mana.ManaReceiver;

/**
 * Lets a storage bus use the mana of the block it faces (a Mana Pool, typically). Adapted from Applied Botanics'
 * {@code ManaExternalStorageStrategy}.
 */
@SuppressWarnings("UnstableApiUsage") // AE2's storage behaviours API is marked experimental
public final class ManaExternalStorageStrategy implements ExternalStorageStrategy {
    private final BlockCapabilityCache<ManaReceiver, @Nullable Direction> cache;

    public ManaExternalStorageStrategy(ServerLevel level, BlockPos fromPos, Direction fromSide) {
        cache = BlockCapabilityCache.create(BotaniaCapabilities.MANA_RECEIVER, level, fromPos, fromSide);
    }

    @Override
    public @Nullable MEStorage createWrapper(boolean extractableOnly, Runnable injectOrExtractCallback) {
        var receiver = cache.getCapability();
        if (receiver == null || extractableOnly && !ManaAccess.canExtract(receiver)) {
            return null;
        }
        return new Storage(receiver, injectOrExtractCallback);
    }

    private record Storage(ManaReceiver receiver, Runnable changed) implements MEStorage {
        @Override
        public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
            if (!(what instanceof ManaKey)) {
                return 0;
            }
            var inserted = ManaAccess.insert(receiver, Ints.saturatedCast(amount), mode);
            if (inserted > 0 && mode == Actionable.MODULATE) {
                changed.run();
            }
            return inserted;
        }

        @Override
        public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
            if (!(what instanceof ManaKey)) {
                return 0;
            }
            var extracted = ManaAccess.extract(receiver, Ints.saturatedCast(amount), mode);
            if (extracted > 0 && mode == Actionable.MODULATE) {
                changed.run();
            }
            return extracted;
        }

        @Override
        public void getAvailableStacks(KeyCounter out) {
            var mana = ManaAccess.available(receiver);
            if (mana > 0) {
                out.add(ManaKey.INSTANCE, mana);
            }
        }

        @Override
        public Component getDescription() {
            return GuiText.ExternalStorage.text(ManaKeyType.TYPE.getDescription());
        }
    }
}
