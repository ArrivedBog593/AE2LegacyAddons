package com.github.arrivedbog593.ae2legacyaddons.integration.botania;

import appeng.api.behaviors.GenericInternalInventory;
import appeng.api.config.Actionable;
import com.google.common.primitives.Ints;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;
import velrondevs.botania.api.mana.ManaPool;
import velrondevs.botania.api.mana.spark.ManaSpark;
import velrondevs.botania.api.mana.spark.SparkAttachable;

import java.util.Optional;

/**
 * The mana in an AE2 generic inventory (an interface's or pattern provider's slots), as Botania sees a pool: spreaders
 * shoot mana into it, sparks on top move mana in and out, and Botania's items fill from it. Adapted from Applied
 * Botanics' {@code ManaGenericStackInvStorage}.
 */
@SuppressWarnings("UnstableApiUsage") // AE2's generic inventory API is marked experimental
public final class GenericStackManaReceiver implements ManaPool, SparkAttachable, ExactManaReceiver {
    private final GenericInternalInventory inventory;
    private final Level level;
    private final BlockPos pos;

    public GenericStackManaReceiver(GenericInternalInventory inventory, Level level, BlockPos pos) {
        this.inventory = inventory;
        this.level = level;
        this.pos = pos;
    }

    @Override
    public int insert(int amount, Actionable mode) {
        var inserted = 0L;
        for (var slot = 0; slot < inventory.size() && inserted < amount; slot++) {
            inserted += inventory.insert(slot, ManaKey.INSTANCE, amount - inserted, mode);
        }
        return (int) inserted;
    }

    @Override
    public int extract(int amount, Actionable mode) {
        var extracted = 0L;
        for (var slot = 0; slot < inventory.size() && extracted < amount; slot++) {
            extracted += inventory.extract(slot, ManaKey.INSTANCE, amount - extracted, mode);
        }
        return (int) extracted;
    }

    @Override
    public Level getManaReceiverLevel() {
        return level;
    }

    @Override
    public BlockPos getManaReceiverPos() {
        return pos;
    }

    @Override
    public int getCurrentMana() {
        return extract(Integer.MAX_VALUE, Actionable.SIMULATE);
    }

    @Override
    public boolean isFull() {
        return insert(1, Actionable.SIMULATE) == 0;
    }

    @Override
    public void receiveMana(int mana) {
        if (mana > 0) {
            insert(mana, Actionable.MODULATE);
        } else if (mana < 0) {
            extract(-mana, Actionable.MODULATE);
        }
    }

    @Override
    public boolean canReceiveManaFromBursts() {
        return !isFull();
    }

    @Override
    public boolean isOutputtingPower() {
        return false;
    }

    // The slots that hold mana or nothing, each as much as a slot takes.
    @Override
    public int getMaxMana() {
        var slots = 0;
        for (var slot = 0; slot < inventory.size(); slot++) {
            var key = inventory.getKey(slot);
            if (key == null || key == ManaKey.INSTANCE) {
                slots++;
            }
        }
        return Ints.saturatedCast(slots * inventory.getMaxAmount(ManaKey.INSTANCE));
    }

    // Not a dyeable pool.
    @Override
    public Optional<DyeColor> getColor() {
        return Optional.empty();
    }

    @Override
    public void setColor(Optional<DyeColor> color) {}

    @Override
    public boolean canAttachSpark(ItemStack stack) {
        return true;
    }

    // The spark sitting on top, as Botania's pools find theirs.
    @Override
    public @Nullable ManaSpark getAttachedSpark() {
        var sparks = level.getEntitiesOfClass(
                Entity.class, new AABB(pos.above()), entity -> entity instanceof ManaSpark);
        return sparks.size() == 1 ? (ManaSpark) sparks.getFirst() : null;
    }

    @Override
    public int getAvailableSpaceForMana() {
        return insert(Integer.MAX_VALUE, Actionable.SIMULATE);
    }

    @Override
    public boolean areIncomingTranfersDone() {
        return !isFull();
    }
}
