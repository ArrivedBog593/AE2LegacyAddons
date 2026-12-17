package com.github.arrivedbog593.ae2legacyaddons.integration.botania;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import appeng.hooks.ticking.TickHandler;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.google.common.primitives.Ints;
import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import velrondevs.botania.common.block.block_entity.RunicAltarBlockEntity;
import velrondevs.botania.common.block.block_entity.TerrestrialAgglomerationPlateBlockEntity;
import velrondevs.botania.registry.BotaniaBlocks;

import java.util.function.Supplier;

/**
 * Ours: Botania's Terrestrial Agglomeration Plate and Runic Altar as the target of a pattern provider next to them,
 * so a processing pattern can hold the recipe's mana as well as its items, and AE2 counts the mana when it plans a
 * craft. AE2's pattern providers reach a block through its ME storage first (as do storage buses), so this is that
 * storage: items go in as a player puts them in (onto the plate, into the altar), and mana goes straight in when the
 * block takes it.
 *
 * <p>Botania's blocks take mana only for the recipe of the items they hold, and a pattern provider checks that every
 * input fits before it sends any. Mana that does not fit yet waits in the block (an attachment, saved with it, at most
 * a Mana Pool's worth) and goes in as soon as the recipe is there: on every insert, and for some ticks after. Mana
 * still waiting is lost if the block is broken.
 */
public abstract sealed class ManaCraftingTarget implements MEStorage {
    static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, AE2LegacyAddons.MOD_ID);

    /** Mana a pattern provider sent that the block did not take yet. */
    private static final Supplier<AttachmentType<Integer>> WAITING_MANA = ATTACHMENTS.register(
            "waiting_mana", () -> AttachmentType.builder(() -> 0).serialize(Codec.INT.fieldOf("mana")).build());

    /** The most mana that waits: a Mana Pool's, more than any of Botania's plate or altar recipes needs. */
    private static final int MAX_WAITING = 1_000_000;

    // How many ticks a block keeps being offered its waiting mana after an insert.
    private static final int RETRY_TICKS = 100;

    protected final BlockEntity blockEntity;

    private ManaCraftingTarget(BlockEntity blockEntity) {
        this.blockEntity = blockEntity;
    }

    public static MEStorage plate(TerrestrialAgglomerationPlateBlockEntity plate) {
        return new Plate(plate);
    }

    public static MEStorage altar(RunicAltarBlockEntity altar) {
        return new Altar(altar);
    }

    /** How many of these items the block would take now. */
    protected abstract long acceptsItems(AEItemKey item, long amount);

    /** Puts these items in; returns how many went in. */
    protected abstract long insertItems(AEItemKey item, long amount);

    /** The items the block holds for its recipe, so that a provider in blocking mode waits for them to be used. */
    protected abstract void listItems(KeyCounter out);

    /** How much mana the block takes now, for the recipe it holds. */
    protected abstract int manaRoom();

    /** Gives the block this mana (no more than {@link #manaRoom}). */
    protected abstract void giveMana(int mana);

    @Override
    public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (amount <= 0 || blockEntity.isRemoved() || blockEntity.getLevel() == null) {
            return 0;
        }
        if (what instanceof AEItemKey item) {
            if (mode == Actionable.SIMULATE) {
                return acceptsItems(item, amount);
            }
            var inserted = insertItems(item, amount);
            if (inserted > 0) {
                deliverWaitingMana();
            }
            return inserted;
        }
        if (what instanceof ManaKey) {
            var mana = Ints.saturatedCast(amount);
            var direct = Math.clamp(manaRoom() - waitingMana(), 0, mana);
            var toWait = Math.min(mana - direct, MAX_WAITING - waitingMana());
            if (mode == Actionable.MODULATE) {
                if (direct > 0) {
                    giveMana(direct);
                }
                if (toWait > 0) {
                    setWaitingMana(waitingMana() + toWait);
                    deliverWaitingMana();
                }
            }
            return direct + toWait;
        }
        return 0;
    }

    @Override
    public void getAvailableStacks(KeyCounter out) {
        listItems(out);
        var waiting = waitingMana();
        if (waiting > 0) {
            out.add(ManaKey.INSTANCE, waiting);
        }
    }

    @Override
    public Component getDescription() {
        return blockEntity.getBlockState().getBlock().getName();
    }

    private int waitingMana() {
        return blockEntity.getData(WAITING_MANA);
    }

    private void setWaitingMana(int mana) {
        if (mana > 0) {
            blockEntity.setData(WAITING_MANA, mana);
        } else {
            blockEntity.removeData(WAITING_MANA);
        }
        blockEntity.setChanged();
    }

    // Gives what waits as the block takes it, now and for a while (the altar sees its recipe on its next tick).
    private void deliverWaitingMana() {
        deliverWaitingMana(RETRY_TICKS);
    }

    private void deliverWaitingMana(int ticksLeft) {
        var waiting = waitingMana();
        if (waiting <= 0 || blockEntity.isRemoved()) {
            return;
        }
        var given = Math.min(waiting, manaRoom());
        if (given > 0) {
            giveMana(given);
            setWaitingMana(waiting - given);
        }
        var level = blockEntity.getLevel();
        if (waiting > given && ticksLeft > 0 && level != null && !level.isClientSide()) {
            TickHandler.instance().addCallable(level, () -> deliverWaitingMana(ticksLeft - 1));
        }
    }

    // Items go on the plate as a player puts them there: one item each, at rest on top.
    private static final class Plate extends ManaCraftingTarget {
        private final TerrestrialAgglomerationPlateBlockEntity plate;

        Plate(TerrestrialAgglomerationPlateBlockEntity plate) {
            super(plate);
            this.plate = plate;
        }

        @Override
        protected long acceptsItems(AEItemKey item, long amount) {
            return amount;
        }

        @Override
        protected long insertItems(AEItemKey item, long amount) {
            var level = plate.getLevel();
            if (level == null) {
                return 0;
            }
            var center = Vec3.atCenterOf(plate.getBlockPos());
            for (var i = 0; i < amount; i++) {
                var entity = new ItemEntity(level, center.x, center.y, center.z, item.toStack());
                entity.setPickUpDelay(40);
                entity.setDeltaMovement(Vec3.ZERO);
                level.addFreshEntity(entity);
            }
            return amount;
        }

        @Override
        protected void listItems(KeyCounter out) {
            var level = plate.getLevel();
            if (level == null) {
                return;
            }
            for (var entity : level.getEntitiesOfClass(ItemEntity.class, new AABB(plate.getBlockPos()))) {
                var key = AEItemKey.of(entity.getItem());
                if (key != null) {
                    out.add(key, entity.getItem().getCount());
                }
            }
        }

        @Override
        protected int manaRoom() {
            return plate.getAvailableSpaceForMana();
        }

        @Override
        protected void giveMana(int mana) {
            plate.receiveMana(mana);
        }
    }

    // Items go into the altar one by one, as a player puts them; livingrock rests on top, where the wand takes it.
    private static final class Altar extends ManaCraftingTarget {
        private final RunicAltarBlockEntity altar;

        Altar(RunicAltarBlockEntity altar) {
            super(altar);
            this.altar = altar;
        }

        @Override
        protected long acceptsItems(AEItemKey item, long amount) {
            if (item.toStack().is(BotaniaBlocks.livingrock.asItem())) {
                return amount;
            }
            var inventory = altar.getItemHandler();
            var free = 0;
            for (var slot = 0; slot < altar.inventorySize(); slot++) {
                if (inventory.getItem(slot).isEmpty()) {
                    free++;
                }
            }
            return Math.min(amount, free);
        }

        @Override
        protected long insertItems(AEItemKey item, long amount) {
            var inserted = 0;
            for (var i = 0; i < amount; i++) {
                if (!altar.addItem(null, item.toStack(), null)) {
                    break;
                }
                inserted++;
            }
            return inserted;
        }

        @Override
        protected void listItems(KeyCounter out) {
            var inventory = altar.getItemHandler();
            for (var slot = 0; slot < altar.inventorySize(); slot++) {
                var key = AEItemKey.of(inventory.getItem(slot));
                if (key != null) {
                    out.add(key, inventory.getItem(slot).getCount());
                }
            }
        }

        @Override
        protected int manaRoom() {
            return Math.max(0, altar.getTargetMana() - altar.getCurrentMana());
        }

        @Override
        protected void giveMana(int mana) {
            altar.receiveMana(mana);
        }
    }
}
