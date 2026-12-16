package com.github.arrivedbog593.ae2legacyaddons.mixin;

import appeng.api.behaviors.GenericSlotCapacities;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import appeng.helpers.externalstorage.GenericStackInv;
import com.github.arrivedbog593.ae2legacyaddons.misc.OversizeInventory;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.ToIntFunction;

/**
 * Lets an AE2 generic inventory hold more per slot (see {@link OversizeInventory}): the registered capacity of each key
 * type and the stack size of items, both times the multiplier, as ExtendedAE's Oversize Interface does with an
 * inventory class of its own. Inventories with no multiplier are left as AE2 makes them.
 */
@Mixin(GenericStackInv.class)
public abstract class GenericStackInvMixin implements OversizeInventory {
    @Unique
    private @Nullable ToIntFunction<AEKeyType> ae2legacyaddons$multiplier;

    @Shadow
    public abstract long getCapacity(AEKeyType space);

    @Shadow
    public abstract void setCapacity(AEKeyType space, long capacity);

    @Shadow
    public abstract void useRegisteredCapacities();

    @Override
    public void ae2legacyaddons$setSlotMultiplier(ToIntFunction<AEKeyType> multiplier) {
        ae2legacyaddons$multiplier = multiplier;
        useRegisteredCapacities();
    }

    @SuppressWarnings("UnstableApiUsage") // AE2's slot capacities API is marked experimental
    @Inject(method = "useRegisteredCapacities", at = @At("TAIL"))
    private void ae2legacyaddons$multiplyCapacities(CallbackInfo ci) {
        var multiplier = ae2legacyaddons$multiplier;
        if (multiplier == null) {
            return;
        }
        for (var entry : GenericSlotCapacities.getMap().entrySet()) {
            setCapacity(entry.getKey(), ae2legacyaddons$times(entry.getValue(), multiplier.applyAsInt(entry.getKey())));
        }
    }

    // AE2 caps items at their stack size; here at that times the multiplier (still no more than the capacity).
    @Inject(method = "getMaxAmount", at = @At("HEAD"), cancellable = true)
    private void ae2legacyaddons$multiplyStackSize(AEKey key, CallbackInfoReturnable<Long> cir) {
        var multiplier = ae2legacyaddons$multiplier;
        if (multiplier != null && key instanceof AEItemKey item) {
            var type = key.getType();
            cir.setReturnValue(Math.min(
                    ae2legacyaddons$times(item.getMaxStackSize(), multiplier.applyAsInt(type)), getCapacity(type)));
        }
    }

    @Unique
    private static long ae2legacyaddons$times(long amount, int multiplier) {
        try {
            return Math.multiplyExact(amount, Math.max(1, multiplier));
        } catch (ArithmeticException e) {
            return Long.MAX_VALUE;
        }
    }
}
