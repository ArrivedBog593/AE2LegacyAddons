package com.github.arrivedbog593.ae2legacyaddons.integration.botania;

import appeng.api.config.Actionable;
import appeng.api.networking.GridFlags;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.security.IActionSource;
import appeng.api.storage.StorageHelper;
import appeng.api.util.AECableType;
import appeng.me.helpers.BlockEntityNodeListener;
import appeng.me.helpers.IGridConnectedBlockEntity;
import com.github.arrivedbog593.ae2legacyaddons.definition.AppBotBlocks;
import com.google.common.primitives.Ints;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import velrondevs.botania.common.block.block_entity.mana.ManaPoolBlockEntity;

import java.util.EnumSet;

/**
 * A Mana Pool whose mana is the ME network's: what goes in is stored in the network, what comes out is taken from it.
 * Spreaders, sparks, mana items and mana infusion all work on it as on a pool. It joins the network through any side
 * but the top, and needs a channel. Adapted from Applied Botanics' {@code FluixPoolBlockEntity} (LGPL-3.0, ramidzkh),
 * which put itself in Botania's pool block entity type with a mixin; Botania Revived's pool takes a type of its own.
 *
 * <p>Botania writes a pool's mana and capacity to its save and to the client: those are the network's, as last read
 * (every second, and after each change), so saving never reaches into the network and the client draws the pool as
 * the network fills.
 */
public final class FluixManaPoolBlockEntity extends ManaPoolBlockEntity
        implements IGridConnectedBlockEntity, ExactManaReceiver {
    private static final String TAG_NETWORK_MANA = "ae2legacyaddons:network_mana";
    private static final String TAG_NETWORK_CAPACITY = "ae2legacyaddons:network_capacity";

    private final IManagedGridNode mainNode = GridHelper.createManagedNode(this, BlockEntityNodeListener.INSTANCE)
            .setFlags(GridFlags.REQUIRE_CHANNEL)
            .setVisualRepresentation(AppBotBlocks.FLUIX_MANA_POOL)
            .setInWorldNode(true)
            .setExposedOnSides(EnumSet.complementOf(EnumSet.of(Direction.UP)))
            .setTagName("proxy");
    private final IActionSource actionSource = IActionSource.ofMachine(mainNode::getNode);

    // The network's mana and capacity as last read: saved, sent to the client, and all the client knows.
    private long cachedMana;
    private long cachedCapacity;
    // While Botania writes the pool, its mana and capacity come from the cache.
    private boolean writing;

    public FluixManaPoolBlockEntity(BlockPos pos, BlockState state) {
        super(AppBotBlockEntities.FLUIX_MANA_POOL.get(), pos, state);
    }

    // Botania's pool tick, and the cache refreshed once a second.
    static void serverTick(Level level, BlockPos pos, BlockState state, FluixManaPoolBlockEntity pool) {
        ManaPoolBlockEntity.serverTick(level, pos, state, pool);
        if (level.getGameTime() % 20 == 0) {
            pool.refreshCache();
        }
    }

    // On the client (or before the level is set), only the cache is known.
    private boolean onClient() {
        return level == null || level.isClientSide();
    }

    private boolean isOnline() {
        return mainNode.isActive() && mainNode.getGrid() != null;
    }

    private long networkMana() {
        var grid = mainNode.getGrid();
        return grid == null ? 0 : grid.getStorageService().getInventory()
                .extract(ManaKey.INSTANCE, Long.MAX_VALUE, Actionable.SIMULATE, actionSource);
    }

    private long networkRoom() {
        var grid = mainNode.getGrid();
        return grid == null ? 0 : grid.getStorageService().getInventory()
                .insert(ManaKey.INSTANCE, Long.MAX_VALUE, Actionable.SIMULATE, actionSource);
    }

    // With endless storage on the network (a creative cell takes any amount), mana plus room would overflow.
    private static long saturatedAdd(long a, long b) {
        return a > Long.MAX_VALUE - b ? Long.MAX_VALUE : a + b;
    }

    // Reads the network again, and tells the client when it changed.
    private void refreshCache() {
        var mana = isOnline() ? networkMana() : 0;
        var capacity = isOnline() ? saturatedAdd(mana, networkRoom()) : 0;
        if (mana != cachedMana || capacity != cachedCapacity) {
            cachedMana = mana;
            cachedCapacity = capacity;
            markDispatchable();
        }
    }

    @Override
    public int insert(int amount, Actionable mode) {
        var grid = mainNode.getGrid();
        if (amount <= 0 || grid == null || !mainNode.isActive()) {
            return 0;
        }
        var inserted = StorageHelper.poweredInsert(
                grid.getEnergyService(), grid.getStorageService().getInventory(), ManaKey.INSTANCE, amount,
                actionSource, mode);
        if (inserted > 0 && mode == Actionable.MODULATE) {
            refreshCache();
        }
        return (int) inserted;
    }

    @Override
    public int extract(int amount, Actionable mode) {
        var grid = mainNode.getGrid();
        if (amount <= 0 || grid == null || !mainNode.isActive()) {
            return 0;
        }
        var extracted = StorageHelper.poweredExtraction(
                grid.getEnergyService(), grid.getStorageService().getInventory(), ManaKey.INSTANCE, amount,
                actionSource, mode);
        if (extracted > 0 && mode == Actionable.MODULATE) {
            refreshCache();
        }
        return (int) extracted;
    }

    @Override
    public void receiveMana(int mana) {
        if (onClient()) {
            return;
        }
        if (mana > 0) {
            insert(mana, Actionable.MODULATE);
        } else if (mana < 0) {
            extract(-mana, Actionable.MODULATE);
        }
    }

    @Override
    public boolean isFull() {
        if (onClient() || writing) {
            return cachedMana >= cachedCapacity;
        }
        return insert(1, Actionable.SIMULATE) == 0;
    }

    @Override
    public int getCurrentMana() {
        if (onClient() || writing) {
            return Ints.saturatedCast(cachedMana);
        }
        return isOnline() ? Ints.saturatedCast(networkMana()) : 0;
    }

    @Override
    public int getMaxMana() {
        if (onClient() || writing) {
            return Ints.saturatedCast(cachedCapacity);
        }
        return isOnline() ? Ints.saturatedCast(saturatedAdd(networkMana(), networkRoom())) : 0;
    }

    @Override
    public void writePacketNBT(CompoundTag tag, HolderLookup.Provider registries) {
        writing = true;
        try {
            super.writePacketNBT(tag, registries);
        } finally {
            writing = false;
        }
        tag.putLong(TAG_NETWORK_MANA, cachedMana);
        tag.putLong(TAG_NETWORK_CAPACITY, cachedCapacity);
    }

    @Override
    public void readPacketNBT(CompoundTag tag, HolderLookup.Provider registries) {
        super.readPacketNBT(tag, registries);
        cachedMana = tag.getLongOr(TAG_NETWORK_MANA, 0);
        cachedCapacity = tag.getLongOr(TAG_NETWORK_CAPACITY, 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        mainNode.serialize(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        mainNode.deserialize(input);
    }

    @Override
    public IManagedGridNode getMainNode() {
        return mainNode;
    }

    @Override
    public AECableType getCableConnectionType(Direction dir) {
        return AECableType.SMART;
    }

    @Override
    public void setOwner(Player owner) {
        mainNode.setOwningPlayer(owner);
    }

    @Override
    public void saveChanges() {
        setChanged();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        mainNode.destroy();
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        mainNode.destroy();
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        GridHelper.onFirstTick(this, pool -> pool.mainNode.create(pool.getLevel(), pool.getBlockPos()));
    }
}
