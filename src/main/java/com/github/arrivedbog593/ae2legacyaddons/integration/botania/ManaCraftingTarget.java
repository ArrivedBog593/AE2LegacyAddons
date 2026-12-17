package com.github.arrivedbog593.ae2legacyaddons.integration.botania;

import appeng.api.AECapabilities;
import appeng.api.config.Actionable;
import appeng.api.networking.IGridNode;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.networking.security.IActionHost;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import appeng.hooks.ticking.TickHandler;
import appeng.me.InWorldGridNode;
import appeng.parts.AEBasePart;
import com.github.arrivedbog593.ae2legacyaddons.AE2LegacyAddons;
import com.google.common.primitives.Ints;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jspecify.annotations.Nullable;
import velrondevs.botania.common.block.block_entity.RunicAltarBlockEntity;
import velrondevs.botania.common.block.block_entity.TerrestrialAgglomerationPlateBlockEntity;
import velrondevs.botania.common.block.block_entity.mana.ManaPoolBlockEntity;
import velrondevs.botania.registry.BotaniaBlocks;
import velrondevs.botania.registry.BotaniaItems;
import velrondevs.botania.xplat.XplatAbstractions;

import java.util.function.Supplier;

/**
 * Ours: Botania's Terrestrial Agglomeration Plate, Runic Altar and Mana Pools (the Fluix Mana Pool too) as the target
 * of a pattern provider next to them, so a processing pattern can hold the recipe's mana as well as its items, and AE2
 * counts the mana when it plans a craft. AE2's pattern providers reach a block through its ME storage first (as do
 * storage buses), so this is that storage: items go in as a player puts them in (onto the plate, into the altar, into
 * the pool), and mana goes straight in when the block takes it.
 *
 * <p>Botania's blocks take mana only for the recipe of the items they hold, and a pattern provider checks that every
 * input fits before it sends any. Mana that does not fit yet waits in the block (an attachment, saved with it) and goes
 * in as soon as the recipe is there: on every insert, and for some ticks after. Mana still waiting is lost if the block
 * is broken.
 */
public abstract sealed class ManaCraftingTarget implements MEStorage {
    static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, AE2LegacyAddons.MOD_ID);

    /** Mana a pattern provider sent that the block did not take yet. */
    private static final Supplier<AttachmentType<Integer>> WAITING_MANA = ATTACHMENTS.register(
            "waiting_mana", () -> AttachmentType.builder(() -> 0).serialize(Codec.INT.fieldOf("mana")).build());

    /**
     * The most mana that waits: no real limit. With a cap, a provider sending many crafts at once (without blocking
     * mode or a crafting lock) filled it, and then the block took no mana, so the provider sent no more items to use
     * it.
     */
    private static final int MAX_WAITING = Integer.MAX_VALUE;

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

    public static MEStorage pool(ManaPoolBlockEntity pool) {
        return new Pool(pool);
    }

    /** Whether the block makes one recipe at a time, so a provider sends the next set only once the last is used. */
    protected boolean oneCraftAtATime() {
        return true;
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

    /** After a provider sent something: the altar starts its craft by itself. */
    protected void afterInsert() {}

    @Override
    public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (amount <= 0 || blockEntity.isRemoved() || blockEntity.getLevel() == null) {
            return 0;
        }
        if (what instanceof AEItemKey item) {
            // Ours: one craft at a time, as if the provider were in blocking mode: Botania makes one recipe at a time,
            // and a second set sent before the first is used mixes with it.
            if (mode == Actionable.SIMULATE) {
                return oneCraftAtATime() && holdsItems() ? 0 : acceptsItems(item, amount);
            }
            var inserted = insertItems(item, amount);
            if (inserted > 0) {
                deliverWaitingMana();
                afterInsert();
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
                afterInsert();
            }
            return direct + toWait;
        }
        return 0;
    }

    private boolean holdsItems() {
        var items = new KeyCounter();
        listItems(items);
        return !items.isEmpty();
    }

    // Only the items: mana waiting with no items to use it (a cancelled craft's) must not keep a provider in blocking
    // mode from sending the next ones, which will use it.
    @Override
    public void getAvailableStacks(KeyCounter out) {
        listItems(out);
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

    // Items go on the plate as a player puts them there: one item each, at rest on top. Ours: the plate crafts on its
    // own tick, so after a provider sent it something it is watched for a while, and its result goes back to the
    // provider.
    private static final class Plate extends ManaCraftingTarget {
        // How long a plate is watched after an insert: its mana is usually there at once, but may come later.
        private static final int WATCH_TICKS = 600;

        private final TerrestrialAgglomerationPlateBlockEntity plate;
        private @Nullable AEItemKey expected;
        private int watchLeft;
        private boolean watching;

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

        @Override
        protected void afterInsert() {
            watchLeft = WATCH_TICKS;
            var level = plate.getLevel();
            if (!watching && level != null && !level.isClientSide()) {
                watching = true;
                TickHandler.instance().addCallable(level, this::watch);
            }
        }

        // At the end of each tick: remembers what the recipe on the plate makes, and sends it back once it appears
        // (Botania puts it at rest on the plate in its tick, so it is new by then).
        private void watch() {
            var level = plate.getLevel();
            if (plate.isRemoved() || level == null) {
                watching = false;
                return;
            }
            var output = AEItemKey.of(plate.getCurrentRecipeOutput());
            if (output != null) {
                expected = output;
            }
            if (expected != null) {
                var pos = plate.getBlockPos();
                var key = expected;
                var results = level.getEntitiesOfClass(
                        ItemEntity.class,
                        new AABB(pos),
                        entity -> entity.isAlive() && entity.tickCount == 0 && key.matches(entity.getItem()));
                for (var entity : results) {
                    returnToNeighbours(level, pos, entity, Vec3.atCenterOf(pos));
                }
            }
            if (--watchLeft > 0) {
                TickHandler.instance().addCallable(level, this::watch);
            } else {
                watching = false;
                expected = null;
            }
        }
    }

    // Items go into the altar one by one, as a player puts them; livingrock rests on top, where the wand takes it.
    // Ours: once the altar holds its recipe, its livingrock and its mana, it crafts as if struck with a wand (as
    // Botania's dispenser does, with no player), so a pattern provider needs no dispenser and comparator next to it.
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

        @Override
        protected void afterInsert() {
            craftWhenReady(RETRY_TICKS);
        }

        // The altar sees its recipe on its next tick, and its mana may still be on the way: tries for a while.
        private void craftWhenReady(int ticksLeft) {
            var level = altar.getLevel();
            if (altar.isRemoved() || level == null || level.isClientSide()) {
                return;
            }
            var target = altar.getTargetMana();
            if (target > 0 && altar.getCurrentMana() >= target
                    && altar.onUsedByWand(null, new ItemStack(BotaniaItems.twigWand), Direction.UP)) {
                returnResult(level);
                return;
            }
            if (ticksLeft > 0) {
                TickHandler.instance().addCallable(level, () -> craftWhenReady(ticksLeft - 1));
            }
        }

        // The altar throws its result out above it, in a random direction: it goes back to the provider instead, and
        // what does not fit rests on the altar.
        private void returnResult(Level level) {
            var pos = altar.getBlockPos();
            var results = level.getEntitiesOfClass(
                    ItemEntity.class,
                    new AABB(pos.above()).inflate(0.5),
                    entity -> entity.isAlive()
                            && entity.tickCount == 0
                            && XplatAbstractions.INSTANCE.itemFlagsComponent(entity).runicAltarSpawned);
            for (var entity : results) {
                returnToNeighbours(level, pos, entity, Vec3.upFromBottomCenterOf(pos, 1));
            }
        }
    }

    // Items go into the pool as a player throws them in, at rest; Botania infuses them one a tick with the pool's mana,
    // so a provider may send many sets at once. Their results go back to the provider (ManaPoolBlockEntityMixin).
    // Only a pattern provider next to the pool sends it items and waiting mana: to anything else (a storage bus facing
    // the pool) it is the pool's mana, as it was before.
    private static final class Pool extends ManaCraftingTarget {
        private final ManaPoolBlockEntity pool;

        Pool(ManaPoolBlockEntity pool) {
            super(pool);
            this.pool = pool;
        }

        @Override
        protected boolean oneCraftAtATime() {
            return false;
        }

        @Override
        public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
            if (fromProviderNextTo(source)) {
                return super.insert(what, amount, mode, source);
            }
            return what instanceof ManaKey ? ManaAccess.insert(pool, Ints.saturatedCast(amount), mode) : 0;
        }

        @Override
        public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
            return what instanceof ManaKey ? ManaAccess.extract(pool, Ints.saturatedCast(amount), mode) : 0;
        }

        // The pool's mana, for storage buses. Not its items: a provider in blocking mode would wait for every
        // infusion to end, and a pool needs no such wait.
        @Override
        public void getAvailableStacks(KeyCounter out) {
            var mana = ManaAccess.available(pool);
            if (mana > 0) {
                out.add(ManaKey.INSTANCE, mana);
            }
        }

        // A pattern provider pushes with itself as the source; an item it returns to the network, which may pass a
        // storage bus on this pool, does too, so it must also be next to the pool.
        private boolean fromProviderNextTo(IActionSource source) {
            var node = source.machine().map(IActionHost::getActionableNode).orElse(null);
            if (node == null || node.getService(ICraftingProvider.class) == null) {
                return false;
            }
            var at = positionOf(node);
            return at != null && at.distManhattan(pool.getBlockPos()) == 1;
        }

        // A provider part's node is not in the world itself (it is the cable's): its block is the part's host.
        private static @Nullable BlockPos positionOf(IGridNode node) {
            return switch (node.getOwner()) {
                case BlockEntity blockEntity -> blockEntity.getBlockPos();
                case AEBasePart part -> part.getBlockEntity().getBlockPos();
                default -> node instanceof InWorldGridNode inWorld ? inWorld.getLocation() : null;
            };
        }

        // Only what the pool infuses, with the catalyst below it: anything else would lie in the pool for good.
        @Override
        protected long acceptsItems(AEItemKey item, long amount) {
            var level = pool.getLevel();
            if (level == null) {
                return 0;
            }
            var catalyst = level.getBlockState(pool.getBlockPos().below());
            return pool.getMatchingRecipe(item.toStack(), catalyst) != null ? amount : 0;
        }

        // Never despawning (an infusion may wait long for mana) and so never merging with a player's items.
        @Override
        protected long insertItems(AEItemKey item, long amount) {
            var level = pool.getLevel();
            if (level == null) {
                return 0;
            }
            var at = Vec3.upFromBottomCenterOf(pool.getBlockPos(), 0.25);
            var maxStack = item.toStack().getMaxStackSize();
            for (var left = amount; left > 0; left -= maxStack) {
                var entity = new ItemEntity(level, at.x, at.y, at.z, item.toStack((int) Math.min(left, maxStack)));
                entity.setDeltaMovement(Vec3.ZERO);
                entity.setPickUpDelay(40);
                entity.setUnlimitedLifetime();
                entity.addTag(FROM_PROVIDER);
                level.addFreshEntity(entity);
            }
            return amount;
        }

        @Override
        protected void listItems(KeyCounter out) {
            var level = pool.getLevel();
            if (level == null) {
                return;
            }
            for (var entity : level.getEntitiesOfClass(
                    ItemEntity.class, new AABB(pool.getBlockPos()), e -> e.entityTags().contains(FROM_PROVIDER))) {
                var key = AEItemKey.of(entity.getItem());
                if (key != null) {
                    out.add(key, entity.getItem().getCount());
                }
            }
        }

        // A creative pool never fills or empties: it takes any mana, and keeps none of it.
        @Override
        protected int manaRoom() {
            return ManaAccess.isCreativePool(pool)
                    ? Integer.MAX_VALUE
                    : ManaAccess.insert(pool, Integer.MAX_VALUE, Actionable.SIMULATE);
        }

        @Override
        protected void giveMana(int mana) {
            if (!ManaAccess.isCreativePool(pool)) {
                ManaAccess.insert(pool, mana, Actionable.MODULATE);
            }
        }
    }

    /** The tag of items a pattern provider put into a Mana Pool, whose infusions go back to it. */
    private static final String FROM_PROVIDER = AE2LegacyAddons.MOD_ID + ".from_provider";

    /**
     * Ours: a pool infused an item; if a pattern provider put it there, the result goes back to it. Returns whether it
     * all went back; what does not fit stays in {@code result}, for Botania to drop in the pool. {@code pool} is the
     * Mana Pool (an Object, as the mixin calling this sees itself).
     */
    public static boolean returnInfusionResult(Object pool, ItemEntity input, ItemEntity result) {
        var key = AEItemKey.of(result.getItem());
        if (!(pool instanceof ManaPoolBlockEntity poolEntity)
                || !(poolEntity.getLevel() instanceof Level level)
                || level.isClientSide()
                || key == null
                || !input.entityTags().contains(FROM_PROVIDER)) {
            return false;
        }
        var left = insertIntoNeighbours(level, poolEntity.getBlockPos(), key, result.getItem().getCount());
        if (left <= 0) {
            return true;
        }
        result.setItem(result.getItem().copyWithCount((int) left));
        return false;
    }

    /**
     * Ours: a craft's result goes back into the pattern provider (or interface) next to the block, through its return
     * inventory, as an AE2 machine returns its result, so the craft completes with no annihilation plane. What does
     * not fit stays as an item, at rest at {@code rest}.
     */
    private static void returnToNeighbours(Level level, BlockPos pos, ItemEntity entity, Vec3 rest) {
        var stack = entity.getItem();
        var key = AEItemKey.of(stack);
        if (key == null) {
            return;
        }
        var left = insertIntoNeighbours(level, pos, key, stack.getCount());
        if (left <= 0) {
            entity.discard();
        } else {
            entity.setItem(stack.copyWithCount((int) left));
            entity.setPos(rest);
            entity.setDeltaMovement(Vec3.ZERO);
        }
    }

    // Into the return inventories of the providers (or interfaces) around the block; returns how many did not fit.
    @SuppressWarnings("UnstableApiUsage") // AE2's generic inventory API is marked experimental
    private static long insertIntoNeighbours(Level level, BlockPos pos, AEItemKey key, long amount) {
        var left = amount;
        for (var side : Direction.values()) {
            var inventory =
                    level.getCapability(AECapabilities.GENERIC_INTERNAL_INV, pos.relative(side), side.getOpposite());
            for (var slot = 0; inventory != null && slot < inventory.size() && left > 0; slot++) {
                left -= inventory.insert(slot, key, left, Actionable.MODULATE);
            }
        }
        return left;
    }
}
