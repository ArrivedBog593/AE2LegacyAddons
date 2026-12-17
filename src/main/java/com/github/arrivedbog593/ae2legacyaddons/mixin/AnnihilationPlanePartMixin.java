package com.github.arrivedbog593.ae2legacyaddons.mixin;

import appeng.api.behaviors.PickupStrategy;
import appeng.api.config.Actionable;
import appeng.api.networking.IGridNode;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.stacks.AEKey;
import appeng.parts.automation.AnnihilationPlanePart;
import appeng.parts.automation.ItemPickupStrategy;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Ours: an annihilation plane also picks up the items lying still in the block it faces, and only there. AE2's plane
 * takes only the items that touch its face (falling or pushed into it), so items resting on a block in front of it,
 * such as Botania's Terrestrial Agglomeration Plate's terrasteel, were never taken. As AE2's own pickup, it takes only
 * what its network stores: on a subnetwork whose only storage is a partitioned storage bus, only those items.
 *
 * <p>While it faces nothing to break, AE2's plane sleeps until a block next to it changes, which an item landing does
 * not do: with this it keeps looking, slowing down to AE2's slowest plane rate while it finds nothing.
 */
@Mixin(AnnihilationPlanePart.class)
@SuppressWarnings("UnstableApiUsage") // AE2's pickup strategies are marked experimental
public abstract class AnnihilationPlanePartMixin {
    @Shadow
    protected abstract List<PickupStrategy> getPickupStrategies();

    @Shadow
    private long insertIntoGrid(AEKey what, long amount, Actionable mode) {
        throw new AssertionError();
    }

    @Inject(method = "tickingRequest", at = @At("RETURN"), cancellable = true)
    private void ae2legacyaddons$pickUpRestingItems(
            IGridNode node, int ticksSinceLastCall, CallbackInfoReturnable<TickRateModulation> cir) {
        var self = (AnnihilationPlanePart) (Object) this;
        var grid = node.getGrid();
        var side = self.getSide();
        if (cir.getReturnValue() == TickRateModulation.URGENT || !self.isActive() || grid == null || side == null) {
            return;
        }

        PickupStrategy itemPickup = null;
        for (var strategy : getPickupStrategies()) {
            if (strategy instanceof ItemPickupStrategy) {
                itemPickup = strategy;
            }
        }
        if (itemPickup == null) {
            return; // A fluid plane.
        }

        var front = self.getHost().getBlockEntity().getBlockPos().relative(side);
        var pickedUp = false;
        for (var item : self.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(front))) {
            // Each item on its own: one the network refuses must not stop the next.
            itemPickup.reset();
            if (item.isAlive()
                    && itemPickup.pickUpEntity(grid.getEnergyService(), this::insertIntoGrid, item)) {
                pickedUp = true;
            }
        }
        itemPickup.reset();

        cir.setReturnValue(pickedUp ? TickRateModulation.URGENT : TickRateModulation.SLOWER);
    }
}
