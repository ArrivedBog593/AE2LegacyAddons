package com.github.arrivedbog593.ae2legacyaddons.integration.botania;

import appeng.api.config.Actionable;
import com.mojang.logging.LogUtils;
import org.slf4j.Logger;
import velrondevs.botania.api.mana.ManaCollector;
import velrondevs.botania.api.mana.ManaPool;
import velrondevs.botania.api.mana.ManaReceiver;
import velrondevs.botania.api.mana.spark.SparkAttachable;
import velrondevs.botania.common.block.block_entity.AvatarBlockEntity;
import velrondevs.botania.common.block.block_entity.BreweryBlockEntity;
import velrondevs.botania.common.block.block_entity.LifeImbuerBlockEntity;
import velrondevs.botania.common.block.block_entity.ManaEnchanterBlockEntity;
import velrondevs.botania.common.block.block_entity.RunicAltarBlockEntity;
import velrondevs.botania.common.block.block_entity.TerrestrialAgglomerationPlateBlockEntity;
import velrondevs.botania.common.block.block_entity.mana.ManaPoolBlockEntity;
import velrondevs.botania.common.block.block_entity.mana.ManaSpreaderBlockEntity;
import velrondevs.botania.common.block.block_entity.mana.ManaSplitterBlockEntity;
import velrondevs.botania.common.block.block_entity.mana.PowerGeneratorBlockEntity;
import velrondevs.botania.common.block.mana.ManaPoolBlock;
import velrondevs.botania.common.block.mana.ManaVoidBlock;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Moves mana into and out of a Botania mana receiver without losing any. Botania's {@link ManaReceiver} only says
 * "receive this much" (negative to take): blocks differ in how much they really take, and in whether taking out is
 * safe. Applied Botanics taught each block through mixins ({@code SafeMana}); this decides by the block's class
 * instead, with the same rules:
 * <ul>
 * <li>Mana Pools: in up to their free space, out up to what they hold. A creative pool gives without end.</li>
 * <li>The Terrestrial Agglomeration Plate: in up to its free space, never out.</li>
 * <li>Spreaders, the Mana Fluxfield, the Life Imbuer, the Runic Altar, the Avatar, the Botanical Brewery and the Mana
 * Enchanter: in what they keep (they clamp it), never out.</li>
 * <li>Splitters and the Mana Void pass on all they get: in everything while not full, never out.</li>
 * <li>Ours ({@link ExactManaReceiver}: interfaces' and pattern providers' mana, the mana P2P tunnel's input):
 * exactly.</li>
 * <li>Anything else: as splitters, never out, and logged once.</li>
 * </ul>
 */
public final class ManaAccess {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Set<Class<?>> LOGGED = ConcurrentHashMap.newKeySet();

    private ManaAccess() {}

    /** Puts up to {@code amount} mana in; returns how much went (or would go) in. */
    public static int insert(ManaReceiver receiver, int amount, Actionable mode) {
        if (amount <= 0) {
            return 0;
        }
        if (receiver instanceof ExactManaReceiver exact) {
            return exact.insert(amount, mode);
        }
        if (receiver instanceof ManaPoolBlockEntity || receiver instanceof TerrestrialAgglomerationPlateBlockEntity) {
            var inserted = Math.min(amount, ((SparkAttachable) receiver).getAvailableSpaceForMana());
            if (inserted > 0 && mode == Actionable.MODULATE) {
                receiver.receiveMana(inserted);
            }
            return inserted;
        }
        if (isClamped(receiver)) {
            if (mode == Actionable.SIMULATE) {
                return Math.min(amount, room(receiver));
            }
            var before = receiver.getCurrentMana();
            receiver.receiveMana(amount);
            return Math.max(0, receiver.getCurrentMana() - before);
        }

        if (!isPassThrough(receiver) && LOGGED.add(receiver.getClass())) {
            LOGGER.warn(
                    "Mana in the ME network: {} is not known to keep exactly what it is given; it gets mana as a"
                            + " Mana Splitter does, and none is taken out of it.",
                    receiver.getClass().getName());
        }
        if (mode == Actionable.SIMULATE) {
            return Math.min(amount, room(receiver));
        }
        if (receiver.isFull()) {
            return 0;
        }
        receiver.receiveMana(amount);
        return amount;
    }

    /** Takes up to {@code amount} mana out; returns how much came (or would come) out. */
    public static int extract(ManaReceiver receiver, int amount, Actionable mode) {
        if (amount <= 0) {
            return 0;
        }
        if (isCreativePool(receiver)) {
            return amount;
        }
        if (receiver instanceof ExactManaReceiver exact) {
            return exact.extract(amount, mode);
        }
        if (receiver instanceof ManaPoolBlockEntity) {
            var extracted = Math.min(amount, receiver.getCurrentMana());
            if (extracted > 0 && mode == Actionable.MODULATE) {
                receiver.receiveMana(-extracted);
            }
            return extracted;
        }
        return 0;
    }

    /**
     * How much mana endless sources show (a creative Mana Pool, the creative mana cell): 10^18, a million million
     * pools. AE2's creative cell shows Integer.MAX_VALUE of each item, but that is only 2,147 pools, less than a MEGA
     * mana cell holds; this leaves AE2 room to add it to other storage without overflowing.
     */
    public static final long ENDLESS = 1_000_000_000_000_000_000L;

    /**
     * How much mana can be taken out of it. Ours: a creative Mana Pool, whose mana never runs out, shows
     * {@link #ENDLESS} (it shows a pool's worth to Botania, so storage buses showed one pool).
     */
    public static long available(ManaReceiver receiver) {
        return isCreativePool(receiver) ? ENDLESS : receiver.getCurrentMana();
    }

    private static boolean isCreativePool(ManaReceiver receiver) {
        return receiver instanceof ManaPoolBlockEntity pool
                && pool.getBlockState().getBlock() instanceof ManaPoolBlock block
                && block.variant == ManaPoolBlock.Variant.CREATIVE;
    }

    /** Whether mana can be taken out of it at all. */
    public static boolean canExtract(ManaReceiver receiver) {
        return receiver instanceof GenericStackManaReceiver || receiver instanceof ManaPoolBlockEntity;
    }

    /** How much mana it holds when full, as best known (Applied Botanics' {@code ManaHelper#getCapacity}). */
    public static int capacity(ManaReceiver receiver) {
        return switch (receiver) {
            case ManaPool pool -> pool.getMaxMana();
            case ManaCollector collector -> collector.getMaxMana();
            case SparkAttachable attachable -> receiver.getCurrentMana() + attachable.getAvailableSpaceForMana();
            default -> receiver.isFull() ? 0 : receiver.getCurrentMana() + 1000;
        };
    }

    // How much more it takes, as best known.
    private static int room(ManaReceiver receiver) {
        return Math.max(0, capacity(receiver) - receiver.getCurrentMana());
    }

    private static boolean isClamped(ManaReceiver receiver) {
        return receiver instanceof ManaSpreaderBlockEntity
                || receiver instanceof PowerGeneratorBlockEntity
                || receiver instanceof LifeImbuerBlockEntity
                || receiver instanceof RunicAltarBlockEntity
                || receiver instanceof AvatarBlockEntity
                || receiver instanceof BreweryBlockEntity
                || receiver instanceof ManaEnchanterBlockEntity;
    }

    private static boolean isPassThrough(ManaReceiver receiver) {
        return receiver instanceof ManaSplitterBlockEntity || receiver instanceof ManaVoidBlock.ManaReceiverImpl;
    }
}
